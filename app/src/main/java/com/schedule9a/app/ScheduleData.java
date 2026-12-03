package com.schedule9a.app;

import java.util.Calendar;

public class ScheduleData {

    public static class Bell {
        public final String start;
        public final String end;
        public final int startMin;
        public final int endMin;

        public Bell(String start, String end) {
            this.start = start;
            this.end = end;
            this.startMin = parseMin(start);
            this.endMin = parseMin(end);
        }

        private static int parseMin(String s) {
            String[] p = s.split(":");
            return Integer.parseInt(p[0]) * 60 + Integer.parseInt(p[1]);
        }
    }

    public static class Lesson {
        public final int num;
        public final String name;
        public final String room;

        public Lesson(int num, String name, String room) {
            this.num = num;
            this.name = name;
            this.room = room;
        }
    }

    public static final Bell[] BELLS = new Bell[] {
        new Bell("08:30", "09:10"), // 1
        new Bell("09:25", "10:05"), // 2
        new Bell("10:20", "11:00"), // 3
        new Bell("11:15", "11:55"), // 4
        new Bell("12:05", "12:45"), // 5
        new Bell("13:00", "13:40"), // 6
        new Bell("13:50", "14:30"), // 7
        new Bell("14:35", "15:15")  // 8
    };

    public static Lesson[] getLessonsForDay(int calendarDay) {
        switch (calendarDay) {
            case Calendar.MONDAY:
                return new Lesson[] {
                    new Lesson(1, "Разговоры о важном", ""),
                    new Lesson(2, "Алгебра", "11"),
                    new Lesson(3, "География", "26"),
                    new Lesson(4, "Рус. язык", "5"),
                    new Lesson(5, "История", "25"),
                    new Lesson(6, "ФК", ""),
                    new Lesson(7, "ФК", ""),
                    new Lesson(8, "Физика", "40")
                };
            case Calendar.TUESDAY:
                return new Lesson[] {
                    new Lesson(1, "Геометрия", "11"),
                    new Lesson(2, "Литература", "5"),
                    new Lesson(3, "Литература", "5"),
                    new Lesson(4, "ОБЗР", "12"),
                    new Lesson(5, "Химия", "15"),
                    new Lesson(6, "Подг. к ГИА (м)", "11")
                };
            case Calendar.WEDNESDAY:
                return new Lesson[] {
                    new Lesson(1, "Биология", "15"),
                    new Lesson(2, "Физика", "40"),
                    new Lesson(3, "История", "25"),
                    new Lesson(4, "Алгебра", "11"),
                    new Lesson(5, "Рус. язык", "5"),
                    new Lesson(6, "ВиСТ", "11"),
                    new Lesson(7, "Обществознание", "25"),
                    new Lesson(8, "ФК", "")
                };
            case Calendar.THURSDAY:
                return new Lesson[] {
                    new Lesson(1, "Профориентация", ""),
                    new Lesson(2, "География", "26"),
                    new Lesson(3, "Литература", "5"),
                    new Lesson(4, "Труд", "маст"),
                    new Lesson(5, "Англ. язык", "10/16"),
                    new Lesson(6, "Англ. язык", "10/16"),
                    new Lesson(7, "Геометрия", "11"),
                    new Lesson(8, "Химия", "15")
                };
            case Calendar.FRIDAY:
                return new Lesson[] {
                    new Lesson(1, "Англ / Информ", "10/21"),
                    new Lesson(2, "Информ / Англ", "21/16"),
                    new Lesson(3, "Рус. язык", "5"),
                    new Lesson(4, "Алгебра", "11"),
                    new Lesson(5, "Физика", "40"),
                    new Lesson(6, "Биология", "15"),
                    new Lesson(7, "Сев.ведение", "25"),
                    new Lesson(8, "Подг. к ГИА (р)", "5")
                };
            default:
                return getLessonsForDay(Calendar.MONDAY);
        }
    }

    public static String getDayName(int calendarDay) {
        switch (calendarDay) {
            case Calendar.SUNDAY: return "Воскресенье";
            case Calendar.MONDAY: return "Понедельник";
            case Calendar.TUESDAY: return "Вторник";
            case Calendar.WEDNESDAY: return "Среда";
            case Calendar.THURSDAY: return "Четверг";
            case Calendar.FRIDAY: return "Пятница";
            case Calendar.SATURDAY: return "Суббота";
            default: return "";
        }
    }

    public static String getMonthShort(int month) {
        String[] m = {"янв", "фев", "мар", "апр", "мая", "июн", "июл", "авг", "сен", "окт", "ноя", "дек"};
        return (month >= 0 && month < 12) ? m[month] : "";
    }

    public static String formatMinutes(int mins) {
        if (mins >= 60) {
            int h = mins / 60;
            int m = mins % 60;
            return m > 0 ? (h + "ч " + m + "м") : (h + " ч");
        }
        return mins + " мин";
    }
}
