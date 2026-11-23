package com.xingtu.workshop.controller;

import com.xingtu.workshop.common.Result;
import com.xingtu.workshop.service.StatisticsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Tag(name = "统计报表")
@RestController
@RequestMapping("/api/statistics")
@RequiredArgsConstructor
public class StatisticsController {

    private final StatisticsService statisticsService;

    @Operation(summary = "个人汇总")
    @GetMapping("/worker")
    public Result<Map<String, Object>> worker(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end) {
        return Result.ok(statisticsService.workerSummary(start, end));
    }

    @Operation(summary = "个人按日明细")
    @GetMapping("/worker/daily")
    public Result<List<Map<String, Object>>> workerDaily(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end) {
        return Result.ok(statisticsService.workerDaily(start, end));
    }

    @Operation(summary = "个人按工序分组")
    @GetMapping("/worker/byProcess")
    public Result<List<Map<String, Object>>> workerByProcess(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end) {
        return Result.ok(statisticsService.workerByProcess(start, end));
    }

    @Operation(summary = "全局汇总")
    @GetMapping("/all")
    public Result<Map<String, Object>> all(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end) {
        return Result.ok(statisticsService.allSummary(start, end));
    }

    @Operation(summary = "批次进度报表")
    @GetMapping("/batch/{id}")
    public Result<Object> batch(@PathVariable Integer id) {
        return Result.ok(statisticsService.batchReport(id));
    }

    @Operation(summary = "导出Excel")
    @GetMapping("/export")
    public void export(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end,
            HttpServletResponse response) throws IOException {
        statisticsService.export(start, end, response);
    }
}
