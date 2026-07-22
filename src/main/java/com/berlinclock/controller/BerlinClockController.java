package com.berlinclock.controller;

import com.berlinclock.dto.BerlinTimeResponse;
import com.berlinclock.dto.DigitalTimeResponse;
import com.berlinclock.service.BerlinClockService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.io.DataInput;
import java.time.LocalTime;

@RestController
@RequestMapping("api/time")
public class BerlinClockController {

    private final BerlinClockService berlinClockService;

    public BerlinClockController (BerlinClockService berlinClockService) {
        this.berlinClockService = berlinClockService;
    }

    @GetMapping("/berlin-time")
    public ResponseEntity<BerlinTimeResponse> convertToBerlinTime(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime time ) {
        return ResponseEntity.ok().body(berlinClockService.convertToBerlinTime(time));
    }

    @GetMapping("/digital-time")
    public ResponseEntity<DigitalTimeResponse> convertToDigitalTime(@RequestParam String berlinTime){
        return ResponseEntity.ok().body(berlinClockService.convertToDigitalTime(berlinTime));
    }
}
