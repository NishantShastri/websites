package com.samstracks.controller;

import java.time.LocalDate;
import java.util.List;
import org.springframework.web.bind.annotation.*;
import com.samstracks.dto.*;
import com.samstracks.service.AttendanceService;

@RestController
@RequestMapping("/api/attendance")
public class AttendanceController {
    private final AttendanceService service;
    public AttendanceController(AttendanceService service) { this.service = service; }

    @PostMapping
    public void save(@RequestBody List<Mark> marks) { service.save(marks); }

    @GetMapping
    public List<Mark> byDate(@RequestParam("date") LocalDate date) { return service.byDate(date); }

    @GetMapping("/summary")
    public List<Summary> summary() { return service.summary(); }

    @GetMapping("/student/{id}")
    public List<Mark> history(@PathVariable("id") Long id) { return service.history(id); }
}
