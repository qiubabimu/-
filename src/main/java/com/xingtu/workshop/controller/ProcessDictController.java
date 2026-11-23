package com.xingtu.workshop.controller;

import com.xingtu.workshop.common.Result;
import com.xingtu.workshop.dto.ProcessDictRequest;
import com.xingtu.workshop.entity.ProcessDict;
import com.xingtu.workshop.service.ProcessDictService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "工序管理")
@RestController
@RequestMapping("/api/processes")
@RequiredArgsConstructor
public class ProcessDictController {

    private final ProcessDictService processDictService;

    @Operation(summary = "工序字典列表")
    @GetMapping
    public Result<List<ProcessDict>> list(@RequestParam(required = false) Integer status) {
        return Result.ok(processDictService.list(status));
    }

    @Operation(summary = "新增工序")
    @PostMapping
    public Result<ProcessDict> create(@Valid @RequestBody ProcessDictRequest req) {
        return Result.ok(processDictService.create(req));
    }

    @Operation(summary = "修改工序/工价")
    @PutMapping("/{id}")
    public Result<ProcessDict> update(@PathVariable Integer id, @Valid @RequestBody ProcessDictRequest req) {
        return Result.ok(processDictService.update(id, req));
    }

    @Operation(summary = "删除工序")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Integer id) {
        processDictService.delete(id);
        return Result.ok();
    }
}
