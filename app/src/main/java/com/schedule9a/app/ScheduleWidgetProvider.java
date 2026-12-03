package com.schedule9a.app;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.view.View;
import android.widget.RemoteViews;

import java.util.Calendar;
import java.util.TimeZone;

public class ScheduleWidgetProvider extends AppWidgetProvider {

    public static final String ACTION_REFRESH = "com.schedule9a.app.ACTION_REFRESH_WIDGET";

    private static final int[] LESSON_IDS = new int[] {
        R.id.lesson_1, R.id.lesson_2, R.id.lesson_3, R.id.lesson_4,
        R.id.lesson_5, R.id.lesson_6, R.id.lesson_7, R.id.lesson_8
    };

    @Override
    public void onUpdate(Context context, AppWidgetManager appWidgetManager, int[] appWidgetIds) {
        for (int appWidgetId : appWidgetIds) {
            updateWidget(context, appWidgetManager, appWidgetId);
        }
        scheduleNextTick(context);
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        super.onReceive(context, intent);
        String action = intent.getAction();
        if (ACTION_REFRESH.equals(action)
                || Intent.ACTION_TIME_CHANGED.equals(action)
                || Intent.ACTION_TIMEZONE_CHANGED.equals(action)
                || Intent.ACTION_DATE_CHANGED.equals(action)) {
            updateAllWidgets(context);
            scheduleNextTick(context);
        }
    }

    @Override
    public void onDisabled(Context context) {
        super.onDisabled(context);
        cancelTick(context);
    }

    public static void updateAllWidgets(Context context) {
        AppWidgetManager manager = AppWidgetManager.getInstance(context);
        int[] ids = manager.getAppWidgetIds(new ComponentName(context, ScheduleWidgetProvider.class));
        for (int id : ids) {
            updateWidget(context, manager, id);
        }
    }

    private static void scheduleNextTick(Context context) {
        AlarmManager am = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (am == null) return;
        PendingIntent pi = getRefreshPendingIntent(context);
        long now = System.currentTimeMillis();
        long nextMinute = ((now / 60000L) + 1L) * 60000L + 1000L;
        am.set(AlarmManager.RTC, nextMinute, pi);
    }

    private static void cancelTick(Context context) {
        AlarmManager am = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (am != null) {
            am.cancel(getRefreshPendingIntent(context));
        }
    }

    private static PendingIntent getRefreshPendingIntent(Context context) {
        Intent intent = new Intent(context, ScheduleWidgetProvider.class);
        intent.setAction(ACTION_REFRESH);
        return PendingIntent.getBroadcast(
            context, 1001, intent,
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );
    }

    private static void updateWidget(Context context, AppWidgetManager manager, int widgetId) {
        RemoteViews views = new RemoteViews(context.getPackageName(), R.layout.widget_schedule);

        // Тап по левой части — открыть приложение
        Intent openIntent = new Intent(context, MainActivity.class);
        PendingIntent openPi = PendingIntent.getActivity(
            context, 1002, openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );
        views.setOnClickPendingIntent(R.id.left_col, openPi);

        // Тап по правой части — обновить таймеры вручную
        views.setOnClickPendingIntent(R.id.right_col, getRefreshPendingIntent(context));

        // Московское время (UTC+3)
        Calendar msk = Calendar.getInstance(TimeZone.getTimeZone("Europe/Moscow"));
        int dayOfWeek = msk.get(Calendar.DAY_OF_WEEK);
        int nowMin = msk.get(Calendar.HOUR_OF_DAY) * 60 + msk.get(Calendar.MINUTE);
        boolean isWeekend = (dayOfWeek == Calendar.SATURDAY || dayOfWeek == Calendar.SUNDAY);

        int displayDay = isWeekend ? Calendar.MONDAY : dayOfWeek;
        ScheduleData.Lesson[] lessons = ScheduleData.getLessonsForDay(displayDay);

        views.setTextViewText(R.id.tv_title, isWeekend ? "Расписание · 9-А (Пн)" : "Расписание · 9-А");
        String dateText = ScheduleData.getDayName(dayOfWeek) + ", " + msk.get(Calendar.DAY_OF_MONTH)
                + " " + ScheduleData.getMonthShort(msk.get(Calendar.MONTH));
        views.setTextViewText(R.id.tv_date, dateText);

        // Ищем текущий и следующий урок
        ScheduleData.Lesson currentLesson = null;
        ScheduleData.Bell currentBell = null;
        ScheduleData.Lesson nextLesson = null;
        ScheduleData.Bell nextBell = null;

        if (!isWeekend) {
            for (int i = 0; i < lessons.length; i++) {
                ScheduleData.Lesson l = lessons[i];
                ScheduleData.Bell b = ScheduleData.BELLS[l.num - 1];
                if (nowMin >= b.startMin && nowMin < b.endMin) {
                    currentLesson = l;
                    currentBell = b;
                    if (i + 1 < lessons.length) {
                        nextLesson = lessons[i + 1];
                        nextBell = ScheduleData.BELLS[nextLesson.num - 1];
                    }
                    break;
                } else if (nowMin < b.startMin) {
                    nextLesson = l;
                    nextBell = b;
                    break;
                }
            }
        }

        // Заполняем все 8 строк
        for (int i = 0; i < LESSON_IDS.length; i++) {
            if (i < lessons.length) {
                ScheduleData.Lesson l = lessons[i];
                ScheduleData.Bell b = ScheduleData.BELLS[l.num - 1];
                views.setViewVisibility(LESSON_IDS[i], View.VISIBLE);

                String roomStr = l.room.isEmpty() ? "" : (" (" + l.room + ")");
                String line = b.start + "–" + b.end + "  " + l.name + roomStr;
                views.setTextViewText(LESSON_IDS[i], line);

                boolean isCurrent = (currentLesson != null && currentLesson.num == l.num);
                boolean isPast = (!isWeekend && nowMin >= b.endMin);

                if (isCurrent) {
                    views.setTextColor(LESSON_IDS[i], Color.parseColor("#34C759"));
                } else if (isPast) {
                    views.setTextColor(LESSON_IDS[i], Color.parseColor("#636366"));
                } else {
                    views.setTextColor(LESSON_IDS[i], Color.parseColor("#FFFFFF"));
                }
            } else {
                views.setViewVisibility(LESSON_IDS[i], View.GONE);
            }
        }

        // Итог дня внизу слева
        if (lessons.length > 0) {
            String startDay = ScheduleData.BELLS[lessons[0].num - 1].start;
            String endDay = ScheduleData.BELLS[lessons[lessons.length - 1].num - 1].end;
            views.setTextViewText(R.id.tv_day_footer, "Уроки: " + startDay + "–" + endDay + " (" + lessons.length + " шт.)");
        }

        // Правая колонка: статусы и таймеры
        if (isWeekend) {
            views.setTextViewText(R.id.tv_status_top, "Выходной");
            views.setTextColor(R.id.tv_status_top, Color.parseColor("#34C759"));
            views.setTextViewText(R.id.tv_status_big, "Свободен!");
            views.setTextViewText(R.id.tv_status_mid, "В Пн к 08:30 МСК");
            views.setTextViewText(R.id.tv_status_sub, "Нажми, чтобы обновить");
        } else if (currentLesson != null && currentBell != null) {
            int minToEnd = Math.max(1, currentBell.endMin - nowMin);
            views.setTextViewText(R.id.tv_status_top, currentLesson.name);
            views.setTextColor(R.id.tv_status_top, Color.parseColor("#FFFFFF"));
            views.setTextViewText(R.id.tv_status_big, minToEnd + " мин");
            views.setTextViewText(R.id.tv_status_mid, "Конец в " + currentBell.end + " МСК");

            if (nextBell != null) {
                int minToNext = Math.max(1, nextBell.startMin - nowMin);
                views.setTextViewText(R.id.tv_status_sub, "Конец: " + minToEnd + "м · След.: " + minToNext + "м");
            } else {
                views.setTextViewText(R.id.tv_status_sub, "До конца: " + minToEnd + "м (посл.)");
            }
        } else if (nextLesson != null && nextBell != null) {
            int minToNext = Math.max(1, nextBell.startMin - nowMin);
            views.setTextViewText(R.id.tv_status_top, "До след. урока");
            views.setTextColor(R.id.tv_status_top, Color.parseColor("#34C759"));
            views.setTextViewText(R.id.tv_status_big, ScheduleData.formatMinutes(minToNext));
            views.setTextViewText(R.id.tv_status_mid, nextLesson.name);
            views.setTextViewText(R.id.tv_status_sub, nextBell.start + "–" + nextBell.end + " МСК");
        } else {
            String endDay = ScheduleData.BELLS[lessons[lessons.length - 1].num - 1].end;
            views.setTextViewText(R.id.tv_status_top, "Уроки окончены");
            views.setTextColor(R.id.tv_status_top, Color.parseColor("#34C759"));
            views.setTextViewText(R.id.tv_status_big, "Свободен!");
            views.setTextViewText(R.id.tv_status_mid, "До " + endDay + " МСК");
            views.setTextViewText(R.id.tv_status_sub, "Отдыхай!");
        }

        manager.updateAppWidget(widgetId, views);
    }
}
