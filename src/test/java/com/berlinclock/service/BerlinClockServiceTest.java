package com.berlinclock.service;


import com.berlinclock.dto.BerlinTimeResponse;
import com.berlinclock.dto.DigitalTimeResponse;
import com.berlinclock.exception.InvalidBerlinTimeException;
import org.junit.jupiter.api.Test;

import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class BerlinClockServiceTest {

    private final BerlinClockService berlinClockService = new BerlinClockService();

    @Test
    void returnsYellowLampForEvenSeconds() {
        BerlinTimeResponse berlinTime = berlinClockService.convertToBerlinTime(LocalTime.of(0, 0, 0));
        assertEquals("Y", berlinTime.berlinTime().substring(0, 1));
    }

    @Test
    void returnsOffLampForOddSeconds() {
        BerlinTimeResponse berlinTime = berlinClockService.convertToBerlinTime(LocalTime.of(0, 0, 1));
        assertEquals("O", berlinTime.berlinTime().substring(0, 1));
    }

    @Test
    void returnsFiveHoursRow() {
        BerlinTimeResponse berlinTime = berlinClockService.convertToBerlinTime(LocalTime.of(10, 0, 0));
        assertEquals("RROO", berlinTime.berlinTime().substring(1, 5));
    }

    @Test
    void returnsSingleHoursRow() {
        BerlinTimeResponse berlinTime = berlinClockService.convertToBerlinTime(LocalTime.of(13, 0, 0));
        assertEquals("RRRO", berlinTime.berlinTime().substring(5, 9));
    }

    @Test
    void returnsSingleMinuteRow() {
        BerlinTimeResponse berlinTime = berlinClockService.convertToBerlinTime(LocalTime.of(0, 54, 0));
        assertEquals("YYYY", berlinTime.berlinTime().substring(20, 24));
    }

    @Test
    void returnsFiveMinuteRow() {
        BerlinTimeResponse berlinTimeResponse = berlinClockService.convertToBerlinTime(LocalTime.of(10, 48, 0));
        assertEquals("YYRYYRYYROO", berlinTimeResponse.berlinTime().substring(9,20));
    }

    @Test
    void convertsToBerlinTime() {
        BerlinTimeResponse berlinTime = berlinClockService.convertToBerlinTime(LocalTime.of(13, 17, 1));
        assertEquals("ORROORRROYYROOOOOOOOYYOO", berlinTime.berlinTime());
    }

    @Test
    void returnAllOff() {
        DigitalTimeResponse result = berlinClockService.convertToDigitalTime("YOOOOOOOOOOOOOOOOOOOOOOO");
        assertEquals(0, result.time().getHour());
        assertEquals(0, result.time().getMinute());
        assertEquals(0, result.time().getSecond() % 2); // even, per our Y->0 convention
    }

    @Test
    void returnEndOfDay() {
        DigitalTimeResponse result = berlinClockService.convertToDigitalTime("ORRRRRRROYYRYYRYYRYYYYYY");
        assertEquals(23, result.time().getHour());
        assertEquals(59, result.time().getMinute());
        assertEquals(1, result.time().getSecond() % 2); // odd, per our O->1 convention
    }

    @Test
    void returnSixteenFifty() {
        DigitalTimeResponse result = berlinClockService.convertToDigitalTime("YRRROROOOYYRYYRYYRYOOOOO");
        assertEquals(16, result.time().getHour());
        assertEquals(50, result.time().getMinute());
        assertEquals(0, result.time().getSecond() % 2);
    }

    @Test
    void returnElevenThirtySeven() {
        DigitalTimeResponse result = berlinClockService.convertToDigitalTime("ORROOROOOYYRYYRYOOOOYYOO");
        assertEquals(11, result.time().getHour());
        assertEquals(37, result.time().getMinute());
        assertEquals(1, result.time().getSecond() % 2);
    }

    @Test
    void throwsExceptionForInvalidLength() {
        assertThrows(InvalidBerlinTimeException.class,
                () -> berlinClockService.convertToDigitalTime("YOOO"));
    }

    @Test
    void throwsExceptionForInvalidCharacter() {
        assertThrows(InvalidBerlinTimeException.class,
                () -> berlinClockService.convertToDigitalTime("ZOOOOOOOOOOOOOOOOOOOOOOO"));
    }
}
