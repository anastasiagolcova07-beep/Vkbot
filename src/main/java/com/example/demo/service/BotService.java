package com.example.demo.service;

import com.example.demo.api.LetiApi;
import com.example.demo.model.DaySchedule;
import com.example.demo.model.Lesson;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.Map;

@Service
public class BotService {

    private final LetiApi api;
    private final ZoneId zone = ZoneId.of("Europe/Moscow");

    public BotService(LetiApi api) {
        this.api = api;
    }

        public int currentWeek() {
        LocalDate now = LocalDate.now(zone);
        int year;
        if (now.getMonthValue() >= 9) {
            year = now.getYear();
        }
        else {
            year = now.getYear() - 1;
        }

        LocalDate start = LocalDate.of(year, 9, 1);
        long weeks = ChronoUnit.WEEKS.between(start, now);

        if (weeks % 2 == 0) {
            return 1;
        }
        else {
            return 2;
        }
    }


        public String getDay(String group, int day, int week) {
        Map<Integer, DaySchedule> map = api.getWeek(group, week);
        DaySchedule schedule = map.get(day);

        String weekName;
        if (week == 1) {
            weekName = "нечётная";
        }
        else {
            weekName = "чётная";
        }

        return "Группа " + group + " (" + weekName + " неделя)\n" + schedule.format();
    }

    public String getAll(String group, int week) {
        Map<Integer, DaySchedule> map = api.getWeek(group, week);

        String weekName;
        if (week == 1) {
            weekName = "нечётная";
        }
        else {
            weekName = "чётная";
        }

        StringBuilder res = new StringBuilder("📚 Группа " + group + " (" + weekName + " неделя):\n\n");

        for (int i = 0; i < 6; i++) {
            res.append(map.get(i).format()).append("\n\n");
        }
        return res.toString().trim();
    }


    public String getTomorrow(String group) {
        LocalDate today = LocalDate.now(zone);
        int dayIndex = today.getDayOfWeek().getValue() - 1;
        int week = currentWeek();

        int nextDay = (dayIndex + 1) % 7;
        if (dayIndex == 6) {
            if (week == 1) {
                week = 2;
            } 
            else {
                week = 1;
            }
        }
        return getDay(group, nextDay, week);
    }

    public String getNear(String group) {
        LocalDate today = LocalDate.now(zone);
        LocalTime now = LocalTime.now(zone);
        int dayIndex = today.getDayOfWeek().getValue() - 1;
        int week = currentWeek();

        Map<Integer, DaySchedule> map = api.getWeek(group, week);
        DaySchedule todaySchedule = map.get(dayIndex);

        for (Lesson lesson : todaySchedule.getLessons()) {
            LocalTime start = LocalTime.parse(lesson.getStart());
            if (start.isAfter(now)) {
                return "Ближайшая пара сегодня (группа " + group + "):\n" + lesson.format();
            }
        }
        return "На сегодня для группы " + group + " пар больше нет";
    }
}

