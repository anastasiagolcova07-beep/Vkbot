package com.example.demo.model;

import java.util.Collections;
import java.util.List;

public class DaySchedule {

    private final String day;
    private final List<Lesson> lessons;

    public DaySchedule(String day, List<Lesson> lessons) {
        this.day = day;
        this.lessons = lessons != null ? lessons : Collections.emptyList();
    }

    public List<Lesson> getLessons() {
        return Collections.unmodifiableList(lessons);
    }

    public String format() {
        if (lessons.isEmpty()) {
            return day + ": пар нет :)";
        }
        StringBuilder text = new StringBuilder();
        text.append("📅 ").append(day).append(":\n");
        for (int i = 0; i < lessons.size(); i++) {
            text.append(i + 1).append(". ").append(lessons.get(i).format()).append("\n");
        }
        return text.toString().trim();
    }
}
