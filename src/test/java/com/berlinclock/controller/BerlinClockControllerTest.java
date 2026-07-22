package com.berlinclock.controller;

import com.berlinclock.dto.BerlinTimeResponse;
import com.berlinclock.dto.DigitalTimeResponse;
import com.berlinclock.exception.InvalidBerlinTimeException;
import com.berlinclock.service.BerlinClockService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalTime;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(BerlinClockController.class)
class BerlinClockControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private BerlinClockService berlinClockService;

    @Test
    void returnsBadRequestWhenTimeParameterIsMissing() throws Exception {
        mockMvc.perform(get("/api/time/berlin-time"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void returnsBadRequestForInvalidTimeFormat() throws Exception {
        mockMvc.perform(get("/api/time/berlin-time").param("time", "invalid-time"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void convertsValidBerlinTimeToDigitalTime() throws Exception {
        when(berlinClockService.convertToDigitalTime("YOOOOOOOOOOOOOOOOOOOOOOO"))
                .thenReturn(new DigitalTimeResponse(LocalTime.of(0, 0, 0)));

        mockMvc.perform(get("/api/time/digital-time")
                        .param("berlinTime", "YOOOOOOOOOOOOOOOOOOOOOOO"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.time").value("00:00:00"));
    }

    @Test
    void returnsBadRequestForInvalidBerlinTimeLength() throws Exception {
        when(berlinClockService.convertToDigitalTime("YOOO"))
                .thenThrow(new InvalidBerlinTimeException("Berlin time must be exactly 24 characters"));

        mockMvc.perform(get("/api/time/digital-time").param("berlinTime", "YOOO"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Berlin time must be exactly 24 characters"));
    }

    @Test
    void returnsBadRequestForInvalidBerlinTimeCharacters() throws Exception {
        String invalidInput = "Z".repeat(24);
        when(berlinClockService.convertToDigitalTime(invalidInput))
                .thenThrow(new InvalidBerlinTimeException("Berlin time must only contain O, Y, or R characters"));

        mockMvc.perform(get("/api/time/digital-time").param("berlinTime", invalidInput))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Berlin time must only contain O, Y, or R characters"));
    }

    @Test
    void returnsBadRequestWhenBerlinTimeParameterIsMissing() throws Exception {
        mockMvc.perform(get("/api/time/digital-time"))
                .andExpect(status().isBadRequest());
    }


}
