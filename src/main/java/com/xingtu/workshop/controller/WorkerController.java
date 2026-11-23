package com.xingtu.workshop.controller;

import com.xingtu.workshop.common.PageResult;
import com.xingtu.workshop.common.Result;
import com.xingtu.workshop.dto.WorkerProcessConfigRequest;
import com.xingtu.workshop.dto.WorkerRequest;
import com.xingtu.workshop.entity.Worker;
import com.xingtu.workshop.service.WorkerProcessService;
import com.xingtu.workshop.service.WorkerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "工人管理")
@RestController
@RequestMapping("/api/workers")
@RequiredArgsConstructor
public class WorkerController {

    private final WorkerService workerService;
    private final WorkerProcessService workerProcessService;

    @Operation(summary = "当前用户信息")
    @GetMapping("/me")
    public Result<Worker> me() {
        return Result.ok(workerService.profile());
    }

    @Operation(summary = "我的可报工序")
    @GetMapping("/me/processes")
    public Result<List<WorkerProcessService.ProcessAuthVO>> myProcesses() {
        return Result.ok(workerProcessService.myProcesses());
    }

    @Operation(summary = "工人分页列表")
    @GetMapping
    public Result<PageResult<Worker>> page(@RequestParam(defaultValue = "1") long page,
                                           @RequestParam(defaultValue = "10") long size,
                                           @RequestParam(required = false) String keyword) {
        return Result.ok(workerService.page(page, size, keyword));
    }

    @Operation(summary = "新增工人")
    @PostMapping
    public Result<Worker> create(@Valid @RequestBody WorkerRequest req) {
        return Result.ok(workerService.create(req));
    }

    @Operation(summary = "修改工人")
    @PutMapping("/{id}")
    public Result<Worker> update(@PathVariable Integer id, @Valid @RequestBody WorkerRequest req) {
        return Result.ok(workerService.update(id, req));
    }

    @Operation(summary = "重置密码")
    @PostMapping("/{id}/resetPassword")
    public Result<Void> resetPassword(@PathVariable Integer id) {
        workerService.resetPassword(id);
        return Result.ok();
    }

    @Operation(summary = "删除工人")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Integer id) {
        workerService.delete(id);
        return Result.ok();
    }

    @Operation(summary = "查询工人可报工序")
    @GetMapping("/{id}/processes")
    public Result<List<WorkerProcessService.ProcessAuthVO>> processes(@PathVariable Integer id) {
        return Result.ok(workerProcessService.listByWorker(id));
    }

    @Operation(summary = "配置工人可报工序")
    @PutMapping("/{id}/processes")
    public Result<Void> configProcesses(@PathVariable Integer id, @RequestBody WorkerProcessConfigRequest req) {
        workerProcessService.config(id, req.getProcessIds());
        return Result.ok();
    }
}
