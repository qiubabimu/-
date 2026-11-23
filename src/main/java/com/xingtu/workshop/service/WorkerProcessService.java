package com.xingtu.workshop.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.xingtu.workshop.common.BusinessException;
import com.xingtu.workshop.entity.ProcessDict;
import com.xingtu.workshop.entity.Worker;
import com.xingtu.workshop.entity.WorkerProcess;
import com.xingtu.workshop.mapper.ProcessDictMapper;
import com.xingtu.workshop.mapper.WorkerMapper;
import com.xingtu.workshop.mapper.WorkerProcessMapper;
import com.xingtu.workshop.security.SecurityUtils;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class WorkerProcessService {

    private final WorkerProcessMapper workerProcessMapper;
    private final WorkerMapper workerMapper;
    private final ProcessDictMapper processDictMapper;

    public List<ProcessAuthVO> listByWorker(Integer workerId) {
        SecurityUtils.requireAdmin();
        Worker worker = workerMapper.selectById(workerId);
        if (worker == null) {
            throw new BusinessException("工人不存在");
        }
        List<WorkerProcess> links = workerProcessMapper.selectList(new LambdaQueryWrapper<WorkerProcess>()
                .eq(WorkerProcess::getWorkerId, workerId)
                .eq(WorkerProcess::getStatus, 1));
        List<ProcessAuthVO> result = new ArrayList<>();
        for (WorkerProcess link : links) {
            ProcessDict process = processDictMapper.selectById(link.getProcessId());
            if (process == null) {
                continue;
            }
            ProcessAuthVO vo = new ProcessAuthVO();
            vo.setProcessId(process.getId());
            vo.setProcessCode(process.getProcessCode());
            vo.setProcessName(process.getProcessName());
            vo.setUnitPrice(process.getUnitPrice());
            result.add(vo);
        }
        return result;
    }

    /** 工人查看自己可报工序（报工第3步用） */
    public List<ProcessAuthVO> myProcesses() {
        Integer workerId = SecurityUtils.currentWorkerId();
        if (SecurityUtils.isAdmin()) {
            return processDictMapper.selectList(new LambdaQueryWrapper<ProcessDict>().eq(ProcessDict::getStatus, 1))
                    .stream().map(p -> {
                        ProcessAuthVO vo = new ProcessAuthVO();
                        vo.setProcessId(p.getId());
                        vo.setProcessCode(p.getProcessCode());
                        vo.setProcessName(p.getProcessName());
                        vo.setUnitPrice(p.getUnitPrice());
                        return vo;
                    }).toList();
        }
        List<WorkerProcess> links = workerProcessMapper.selectList(new LambdaQueryWrapper<WorkerProcess>()
                .eq(WorkerProcess::getWorkerId, workerId)
                .eq(WorkerProcess::getStatus, 1));
        List<ProcessAuthVO> result = new ArrayList<>();
        for (WorkerProcess link : links) {
            ProcessDict process = processDictMapper.selectById(link.getProcessId());
            if (process == null || process.getStatus() == null || process.getStatus() != 1) {
                continue;
            }
            ProcessAuthVO vo = new ProcessAuthVO();
            vo.setProcessId(process.getId());
            vo.setProcessCode(process.getProcessCode());
            vo.setProcessName(process.getProcessName());
            vo.setUnitPrice(process.getUnitPrice());
            result.add(vo);
        }
        return result;
    }

    @Transactional
    public void config(Integer workerId, List<Integer> processIds) {
        SecurityUtils.requireAdmin();
        Worker worker = workerMapper.selectById(workerId);
        if (worker == null) {
            throw new BusinessException("工人不存在");
        }
        workerProcessMapper.delete(new LambdaQueryWrapper<WorkerProcess>().eq(WorkerProcess::getWorkerId, workerId));
        if (processIds == null || processIds.isEmpty()) {
            return;
        }
        Set<Integer> unique = new HashSet<>(processIds);
        for (Integer processId : unique) {
            ProcessDict process = processDictMapper.selectById(processId);
            if (process == null) {
                throw new BusinessException("工序不存在: " + processId);
            }
            WorkerProcess wp = new WorkerProcess();
            wp.setWorkerId(workerId);
            wp.setProcessId(processId);
            wp.setStatus(1);
            workerProcessMapper.insert(wp);
        }
    }

    @Data
    public static class ProcessAuthVO {
        private Integer processId;
        private String processCode;
        private String processName;
        private java.math.BigDecimal unitPrice;
    }
}
