package com.xingtu.workshop.controller;

import com.xingtu.workshop.common.PageResult;
import com.xingtu.workshop.common.Result;
import com.xingtu.workshop.dto.WorkSubmitRequest;
import com.xingtu.workshop.service.WorkRecordService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.Map;

@Tag(name = "报工管理")
@RestController
@RequestMapping("/api/records")
@RequiredArgsConstructor
public class WorkRecordController {

    private final WorkRecordService workRecordService;

    @Operation(summary = "提交报工")
    @PostMapping("/submit")
    public Result<Map<String, Object>> submit(@Valid @RequestBody WorkSubmitRequest req) {
        return Result.ok(workRecordService.submit(req));
    }

    @Operation(summary = "个人报工记录")
    @GetMapping("/my")
    public Result<PageResult<WorkRecordService.WorkRecordVO>> my(
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "10") long size,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end) {
        return Result.ok(workRecordService.myRecords(page, size, start, end));
    }

    @Operation(summary = "全部报工记录")
    @GetMapping("/all")
    public Result<PageResult<WorkRecordService.WorkRecordVO>> all(
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "10") long size,
            @RequestParam(required = false) Integer workerId,
            @RequestParam(required = false) Integer partId,
            @RequestParam(required = false) Integer processId,
            @RequestParam(required = false) Integer batchId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end) {
        return Result.ok(workRecordService.allRecords(page, size, workerId, partId, processId, batchId, start, end));
    }

    @Operation(summary = "删除报工记录")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Integer id) {
        workRecordService.delete(id);
        return Result.ok();
    }
}
