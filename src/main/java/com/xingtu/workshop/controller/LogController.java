package com.xingtu.workshop.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xingtu.workshop.common.PageResult;
import com.xingtu.workshop.common.Result;
import com.xingtu.workshop.entity.LoginLog;
import com.xingtu.workshop.entity.OperationLog;
import com.xingtu.workshop.entity.Worker;
import com.xingtu.workshop.mapper.LoginLogMapper;
import com.xingtu.workshop.mapper.OperationLogMapper;
import com.xingtu.workshop.mapper.WorkerMapper;
import com.xingtu.workshop.security.SecurityUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "系统日志")
@RestController
@RequestMapping("/api/logs")
@RequiredArgsConstructor
public class LogController {

    private final LoginLogMapper loginLogMapper;
    private final OperationLogMapper operationLogMapper;
    private final WorkerMapper workerMapper;

    @Operation(summary = "登录日志")
    @GetMapping("/login")
    public Result<PageResult<LoginLogVO>> loginLogs(@RequestParam(defaultValue = "1") long page,
                                                    @RequestParam(defaultValue = "10") long size) {
        SecurityUtils.requireAdmin();
        Page<LoginLog> result = loginLogMapper.selectPage(new Page<>(page, size),
                new LambdaQueryWrapper<LoginLog>().orderByDesc(LoginLog::getId));
        List<LoginLogVO> vos = result.getRecords().stream().map(log -> {
            LoginLogVO vo = new LoginLogVO();
            vo.setId(log.getId());
            vo.setWorkerId(log.getWorkerId());
            vo.setLoginTime(log.getLoginTime());
            vo.setIp(log.getIp());
            vo.setUserAgent(log.getUserAgent());
            Worker w = workerMapper.selectById(log.getWorkerId());
            if (w != null) {
                vo.setWorkNo(w.getWorkNo());
                vo.setWorkerName(w.getName());
            }
            return vo;
        }).toList();
        return Result.ok(PageResult.of(result.getTotal(), page, size, vos));
    }

    @Operation(summary = "操作日志")
    @GetMapping("/operation")
    public Result<PageResult<OperationLog>> operationLogs(@RequestParam(defaultValue = "1") long page,
                                                          @RequestParam(defaultValue = "10") long size) {
        SecurityUtils.requireAdmin();
        Page<OperationLog> result = operationLogMapper.selectPage(new Page<>(page, size),
                new LambdaQueryWrapper<OperationLog>().orderByDesc(OperationLog::getId));
        return Result.ok(PageResult.of(result.getTotal(), page, size, result.getRecords()));
    }

    @Data
    public static class LoginLogVO {
        private Integer id;
        private Integer workerId;
        private String workNo;
        private String workerName;
        private java.time.LocalDateTime loginTime;
        private String ip;
        private String userAgent;
    }
}
