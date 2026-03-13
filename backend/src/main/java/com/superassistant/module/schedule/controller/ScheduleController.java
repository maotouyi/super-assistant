package com.superassistant.module.schedule.controller;

import com.superassistant.common.ApiResponse;
import com.superassistant.module.schedule.dto.ScheduleSaveRequest;
import com.superassistant.module.schedule.dto.ScheduleStatusUpdateRequest;
import com.superassistant.module.schedule.entity.Schedule;
import com.superassistant.module.schedule.service.ScheduleService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/schedules")
@Validated
public class ScheduleController {

    private final ScheduleService scheduleService;

    public ScheduleController(ScheduleService scheduleService) {
        this.scheduleService = scheduleService;
    }

    @GetMapping
    public ApiResponse<List<Schedule>> list(
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate) {
        return ApiResponse.ok(scheduleService.listSchedules(startDate, endDate));
    }

    @PostMapping
    public ApiResponse<Object> create(@Valid @RequestBody ScheduleSaveRequest request) {
        scheduleService.createSchedule(request);
        return ApiResponse.ok("创建成功", null);
    }

    @PutMapping("/{id}")
    public ApiResponse<Object> update(@PathVariable Integer id, @Valid @RequestBody ScheduleSaveRequest request) {
        scheduleService.updateSchedule(id, request);
        return ApiResponse.ok("更新成功", null);
    }

    @PutMapping("/{id}/status")
    public ApiResponse<Object> updateStatus(@PathVariable Integer id, @Valid @RequestBody ScheduleStatusUpdateRequest request) {
        scheduleService.updateStatus(id, request.getStatus());
        return ApiResponse.ok("状态更新成功", null);
    }
}
