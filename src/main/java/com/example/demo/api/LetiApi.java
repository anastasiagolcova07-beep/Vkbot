package com.example.demo.api;

import com.example.demo.model.DaySchedule;
import com.example.demo.model.Lesson;
import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Класс для загрузки расписания с сервера ЛЭТИ.
 */
@Component
public class LetiApi {

    private final String apiUrl = "https://etu.ru";
    private final String[] days = {
            "Понедельник", "Вторник", "Среда", "Четверг", "Пятница", "Суббота", "Воскресенье"
    };

    private final HttpClient client;
    private final ObjectMapper mapper;

    public LetiApi() {
        this.client = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
        this.mapper = new ObjectMapper();
    }

    /**
     * Загружает расписание группы на выбранную неделю (1 — нечётная, 2 — чётная).
     */
    public Map<Integer, DaySchedule> getWeek(String group, int week) {
        try {
            String code = URLEncoder.encode(group.trim(), StandardCharsets.UTF_8);
            HttpRequest req = HttpRequest.newBuilder()
                    .uri(URI.create(apiUrl + code))
                    .timeout(Duration.ofSeconds(10))
                    .GET()
                    .build();

            HttpResponse<String> res = client.send(req, HttpResponse.BodyHandlers.ofString());

            if (res.statusCode() != 200) {
                throw new RuntimeException("Сервер ЛЭТИ не отвечает (код " + res.statusCode() + ").");
            }

            JsonNode root = mapper.readTree(res.body());
            JsonNode data = root.path(group.trim());

            if (data.isMissingNode() || !data.has("days")) {
                throw new IllegalArgumentException("Группа «" + group + "» не найдена.");
            }

            return parseDays(data.path("days"), week);

        } catch (IllegalArgumentException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException("Ошибка при загрузке расписания ЛЭТИ.", e);
        }
    }

    private Map<Integer, DaySchedule> parseDays(JsonNode daysNode, int week) {
        Map<Integer, DaySchedule> map = new HashMap<>();
        String targetWeek = String.valueOf(week);

        for (int i = 0; i < days.length; i++) {
            JsonNode day = daysNode.path(String.valueOf(i));
            List<Lesson> list = new ArrayList<>();

            JsonNode items = day.path("lessons");
            if (items.isArray()) {
                for (JsonNode item : items) {
                    String lessonWeek = item.path("week").asString("");
                    if (lessonWeek.isEmpty() || lessonWeek.equals(targetWeek)) {
                        list.add(parseLesson(item));
                    }
                }
            }
            map.put(i, new DaySchedule(days[i], list));
        }
        return map;
    }

    private Lesson parseLesson(JsonNode item) {
        String name = item.path("name").asString("Без названия");
        String type = item.path("subjectType").asString("Занятие");
        String start = item.path("start_time").asString("00:00");
        String end = item.path("end_time").asString("00:00");
        String teacher = item.path("teacher").asString("");
        String room = item.path("room").asString("");

        return new Lesson(name, type, start, end, teacher, room);
    }
}
