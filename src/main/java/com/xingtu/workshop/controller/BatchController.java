package com.xingtu.workshop.controller;

import com.xingtu.workshop.common.PageResult;
import com.xingtu.workshop.common.Result;
import com.xingtu.workshop.dto.BatchCreateRequest;
import com.xingtu.workshop.entity.Batch;
import com.xingtu.workshop.service.BatchService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Tag(name = "批次管理")
@RestController
@RequestMapping("/api/batches")
@RequiredArgsConstructor
public class BatchController {

    private final BatchService batchService;

    @Operation(summary = "创建批次")
    @PostMapping
    public Result<Batch> create(@Valid @RequestBody BatchCreateRequest req) {
        return Result.ok(batchService.create(req));
    }

    @Operation(summary = "批次列表")
    @GetMapping
    public Result<PageResult<BatchService.BatchVO>> page(@RequestParam(defaultValue = "1") long page,
                                                         @RequestParam(defaultValue = "10") long size,
                                                         @RequestParam(required = false) Integer partId,
                                                         @RequestParam(required = false) Integer status,
                                                         @RequestParam(required = false) String keyword) {
        return Result.ok(batchService.page(page, size, partId, status, keyword));
    }

    @Operation(summary = "可报工批次")
    @GetMapping("/available")
    public Result<List<BatchService.BatchVO>> available(@RequestParam(required = false) Integer partId) {
        return Result.ok(batchService.available(partId));
    }

    @Operation(summary = "批次详情")
    @GetMapping("/{id}")
    public Result<BatchService.BatchDetailVO> detail(@PathVariable Integer id) {
        return Result.ok(batchService.detail(id));
    }

    @Operation(summary = "批次工序进度")
    @GetMapping("/{id}/progress")
    public Result<List<BatchService.ProcessProgressVO>> progress(@PathVariable Integer id) {
        return Result.ok(batchService.progress(id));
    }

    @Operation(summary = "更新批次状态")
    @PutMapping("/{id}/status")
    public Result<Batch> updateStatus(@PathVariable Integer id, @RequestBody Map<String, Integer> body) {
        return Result.ok(batchService.updateStatus(id, body.get("status")));
    }

    @Operation(summary = "删除批次")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Integer id) {
        batchService.delete(id);
        return Result.ok();
    }
}
