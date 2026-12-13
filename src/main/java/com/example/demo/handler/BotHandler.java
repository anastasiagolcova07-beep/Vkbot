package com.example.demo.handler;

import com.example.demo.service.BotService;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
public class BotHandler {
    private final BotService service;
    private final Map<String, Integer> dayMap = new HashMap<>();

    public BotHandler(BotService service) {
        this.service = service;

        dayMap.put("monday", 0);
        dayMap.put("понедельник", 0);
        dayMap.put("пн", 0);

        dayMap.put("tuesday", 1);
        dayMap.put("вторник", 1);
        dayMap.put("вт", 1);

        dayMap.put("wednesday", 2);
        dayMap.put("среда", 2);
        dayMap.put("ср", 2);

        dayMap.put("thursday", 3);
        dayMap.put("четверг", 3);
        dayMap.put("чт", 3);

        dayMap.put("friday", 4);
        dayMap.put("пятница", 4);
        dayMap.put("пт", 4);

        dayMap.put("saturday", 5);
        dayMap.put("суббота", 5);
        dayMap.put("сб", 5);

        dayMap.put("sunday", 6);
        dayMap.put("воскресенье", 6);
        dayMap.put("вс", 6);
    }

    public String handle(String text) {
        if (text == null || text.isBlank()) {
            return helpText();
        }

        String clean = text.trim().toLowerCase();
        String[] parts = clean.split("\\s+");
        String cmd = parts[0];

        if (cmd.equals("/start") || cmd.equals("начать") || cmd.equals("help") || cmd.equals("помощь")) {
            return helpText();
        }

        try {
            if (cmd.equals("near_lesson") || cmd.equals("ближайшая") || cmd.equals("пара")) {
                if (parts.length != 2) {
                    throw new IllegalArgumentException("Неверный формат. Напишите так: ближайшая 5351 (или near_lesson 5351)");
                }
                return service.getNear(parts[1]);
            }

            if (cmd.equals("tomorrow") || cmd.equals("завтра")) {
                if (parts.length != 2) {
                    throw new IllegalArgumentException("Неверный формат. Напишите так: завтра 5351 (или tomorrow 5351)");
                }
                return service.getTomorrow(parts[1]);
            }

            if (cmd.equals("all") || cmd.equals("неделя") || cmd.equals("все")) {
                if (parts.length != 3) {
                    throw new IllegalArgumentException("Неверный формат. Напишите так: неделя 1 5351 (или all 1 5351)");
                }
                int week = parseWeek(parts[1]);
                return service.getAll(parts[2], week);
            }

            if (dayMap.containsKey(cmd)) {
                if (parts.length != 3) {
                    throw new IllegalArgumentException("Неверный формат. Напишите так: понедельник 1 5351 (или monday 1 5351)");
                }
                int day = dayMap.get(cmd);
                int week = parseWeek(parts[1]);
                return service.getDay(parts[2], day, week);
            }

            return "Неизвестная команда.\n\n" + helpText();

        } catch (IllegalArgumentException e) {
            return e.getMessage();
        } catch (Exception e) {
            return "Не удалось получить расписание. Попробуйте повторить запрос позже.";
        }
    }

    private int parseWeek(String rawWeek) {
        if (rawWeek.equals("1") || rawWeek.equals("нечетная") || rawWeek.equals("нечётная")) {
            return 1;
        }
        if (rawWeek.equals("2") || rawWeek.equals("четная") || rawWeek.equals("чётная")) {
            return 2;
        }
        throw new IllegalArgumentException("Неделя должна быть 1 (нечётная) или 2 (чётная)");
    }

    private String helpText() {
        return "Привет! Я бот расписания ЛЭТИ. Понимаю команды на русском и английском:\n\n"
                + "• ближайшая 5351 (near_lesson 5351) — ближайшая пара сегодня\n"
                + "• завтра 5351 (tomorrow 5351) — расписание на завтра\n"
                + "• понедельник 1 5351 (monday 1 5351) — пары в указанный день и неделю (1 — нечётная, 2 — чётная)\n"
                + "• неделя 1 5351 (all 1 5351) — расписание на всю неделю";
    }
}
