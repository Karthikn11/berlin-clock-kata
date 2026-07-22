package com.berlinclock.service;

import com.berlinclock.dto.BerlinTimeResponse;
import com.berlinclock.dto.DigitalTimeResponse;
import com.berlinclock.exception.InvalidBerlinTimeException;
import org.springframework.stereotype.Service;

import java.time.LocalTime;
import java.util.Arrays;

@Service
public class BerlinClockService {


    public BerlinTimeResponse convertToBerlinTime(LocalTime time) {
        String berlinTime = secondsConverter(time.getSecond())
                + fiveHoursRow(time.getHour())
                + singleHoursRow(time.getHour())
                + fiveMinutesConverter(time.getMinute())
                + singleMinuteConverter(time.getMinute());
        return new BerlinTimeResponse(berlinTime);
    }

    public DigitalTimeResponse convertToDigitalTime(String berlinTime) {

        validate(berlinTime);

        int seconds = parseSeconds(berlinTime.substring(0, 1));
        int hours = parseFiveHours(berlinTime.substring(1, 5)) + parseSingleHours(berlinTime.substring(5, 9));
        int minutes = parseFiveMinutes(berlinTime.substring(9, 20)) + parseSingleMinutes(berlinTime.substring(20, 24));

        return new DigitalTimeResponse(LocalTime.of(hours, minutes, seconds));
    }

    private void validate(String berlinTime) {
        if (berlinTime == null || berlinTime.length() != 24) {
            throw new InvalidBerlinTimeException("Berlin time must be exactly 24 characters");
        }
        if (!berlinTime.matches("[OYR]{24}")) {
            throw new InvalidBerlinTimeException("Berlin time must only contain O, Y, or R characters");
        }
    }

    private String singleMinuteConverter(int minutes) {
        int lit = minutes % 5;
        switch (String.valueOf(lit)) {
            case "0": return "OOOO";
            case "1": return "YOOO";
            case "2": return "YYOO";
            case "3": return "YYYO";
            case "4": return "YYYY";
            default: return "OOOO";
        }
    }

    private String fiveMinutesConverter(int mins) {
        int numOfLight = mins / 5;
        StringBuilder minsLight = new StringBuilder();
        for (int i = 1; i <= 11; i++) {
            if (i > numOfLight) {
                minsLight.append("O");
            } else if (i % 3 == 0) {
                minsLight.append("R");
            } else {
                minsLight.append("Y");
            }
        }
        return minsLight.toString();
    }

    private String singleHoursRow(int hours) {
        int lit = hours % 5;
        StringBuilder row = new StringBuilder();
        for (int i = 1; i <= 4; i++) {
            row.append(i <= lit ? "R" : "O");
        }
        return row.toString();
    }

    private String fiveHoursRow(int hours) {
        int lit = hours / 5;
        StringBuilder row = new StringBuilder();
        for (int i = 1; i <= 4; i++) {
            row.append(i <= lit ? "R" : "O");
        }
        return row.toString();
    }

    private String secondsConverter(int sec) {
        return sec % 2 == 0 ? "Y":"O";
    }

    private int parseSeconds(String lamp) {
        return lamp.equals("Y") ? 0 : 1;
    }

    private int parseFiveHours(String row) {
        return countLit(row) * 5;
    }

    private int parseSingleHours(String row) {
        return countLit(row);
    }

    private int parseFiveMinutes(String row) {
        return countLit(row) * 5;
    }

    private int parseSingleMinutes(String row) {
        return countLit(row);
    }

    private int countLit(String row) {
        int count = 0;
        for (char c : row.toCharArray()) {
            if (c != 'O') {
                count++;
            }
        }
        return count;
    }

}
