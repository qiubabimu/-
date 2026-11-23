package com.xingtu.workshop.controller;

import com.xingtu.workshop.common.Result;
import com.xingtu.workshop.dto.PartProcessBindRequest;
import com.xingtu.workshop.dto.PartRequest;
import com.xingtu.workshop.entity.Part;
import com.xingtu.workshop.entity.PartProcess;
import com.xingtu.workshop.service.PartService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Tag(name = "零件管理")
@RestController
@RequestMapping("/api/parts")
@RequiredArgsConstructor
public class PartController {

    private final PartService partService;

    @Operation(summary = "零件列表")
    @GetMapping
    public Result<List<Part>> list(@RequestParam(required = false) Integer status) {
        return Result.ok(partService.list(status));
    }

    @Operation(summary = "新增零件")
    @PostMapping
    public Result<Part> create(@Valid @RequestBody PartRequest req) {
        return Result.ok(partService.create(req));
    }

    @Operation(summary = "修改零件")
    @PutMapping("/{id}")
    public Result<Part> update(@PathVariable Integer id, @Valid @RequestBody PartRequest req) {
        return Result.ok(partService.update(id, req));
    }

    @Operation(summary = "删除零件")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Integer id) {
        partService.delete(id);
        return Result.ok();
    }

    @Operation(summary = "查询零件工序")
    @GetMapping("/{id}/processes")
    public Result<List<PartService.PartProcessVO>> processes(@PathVariable Integer id) {
        return Result.ok(partService.listProcesses(id));
    }

    @Operation(summary = "绑定工序")
    @PostMapping("/{id}/processes")
    public Result<PartProcess> bind(@PathVariable Integer id, @Valid @RequestBody PartProcessBindRequest req) {
        return Result.ok(partService.bindProcess(id, req));
    }

    @Operation(summary = "调整工序顺序")
    @PutMapping("/{id}/processes/{pid}")
    public Result<Void> sort(@PathVariable Integer id, @PathVariable Integer pid, @RequestBody Map<String, Integer> body) {
        partService.updateSort(id, pid, body.get("sortOrder"));
        return Result.ok();
    }

    @Operation(summary = "解绑工序")
    @DeleteMapping("/{id}/processes/{pid}")
    public Result<Void> unbind(@PathVariable Integer id, @PathVariable Integer pid) {
        partService.unbind(id, pid);
        return Result.ok();
    }
}
