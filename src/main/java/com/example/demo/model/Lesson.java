package com.example.demo.model;

public class Lesson {

    private final String name;
    private final String type;
    private final String start;
    private final String end;
    private final String teacher;
    private final String room;

    public Lesson(String name, String type, String start,
                  String end, String teacher, String room) {
        this.name = name;
        this.type = type;
        this.start = start;
        this.end = end;
        this.teacher = teacher;
        this.room = room;
    }

    public String getStart() {
        return start;
    }

    public String getEnd() {
        return end;
    }

    public String format() {
        String roomText = (room == null || room.isBlank()) ? "дист." : "ауд. " + room;
        String teacherText = (teacher == null || teacher.isBlank()) ? "" : " (" + teacher + ")";
        return String.format("%s–%s | %s [%s], %s%s",
                start, end, name, type, roomText, teacherText);
    }
}
