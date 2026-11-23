package com.xingtu.workshop.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.xingtu.workshop.common.BusinessException;
import com.xingtu.workshop.dto.ProcessDictRequest;
import com.xingtu.workshop.entity.PartProcess;
import com.xingtu.workshop.entity.ProcessDict;
import com.xingtu.workshop.entity.WorkRecord;
import com.xingtu.workshop.entity.WorkerProcess;
import com.xingtu.workshop.mapper.PartProcessMapper;
import com.xingtu.workshop.mapper.ProcessDictMapper;
import com.xingtu.workshop.mapper.WorkRecordMapper;
import com.xingtu.workshop.mapper.WorkerProcessMapper;
import com.xingtu.workshop.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ProcessDictService {

    private final ProcessDictMapper processDictMapper;
    private final PartProcessMapper partProcessMapper;
    private final WorkerProcessMapper workerProcessMapper;
    private final WorkRecordMapper workRecordMapper;

    public List<ProcessDict> list(Integer status) {
        SecurityUtils.requireAdmin();
        LambdaQueryWrapper<ProcessDict> qw = new LambdaQueryWrapper<>();
        if (status != null) {
            qw.eq(ProcessDict::getStatus, status);
        }
        qw.orderByDesc(ProcessDict::getId);
        return processDictMapper.selectList(qw);
    }

    public ProcessDict create(ProcessDictRequest req) {
        SecurityUtils.requireAdmin();
        Long count = processDictMapper.selectCount(new LambdaQueryWrapper<ProcessDict>()
                .eq(ProcessDict::getProcessCode, req.getProcessCode()));
        if (count > 0) {
            throw new BusinessException("工序编号已存在");
        }
        ProcessDict process = new ProcessDict();
        process.setProcessCode(req.getProcessCode());
        process.setProcessName(req.getProcessName());
        process.setUnitPrice(scalePrice(req.getUnitPrice()));
        process.setStatus(req.getStatus() == null ? 1 : req.getStatus());
        processDictMapper.insert(process);
        return process;
    }

    public ProcessDict update(Integer id, ProcessDictRequest req) {
        SecurityUtils.requireAdmin();
        ProcessDict process = processDictMapper.selectById(id);
        if (process == null) {
            throw new BusinessException("工序不存在");
        }
        if (StringUtils.hasText(req.getProcessCode()) && !process.getProcessCode().equals(req.getProcessCode())) {
            Long count = processDictMapper.selectCount(new LambdaQueryWrapper<ProcessDict>()
                    .eq(ProcessDict::getProcessCode, req.getProcessCode()));
            if (count > 0) {
                throw new BusinessException("工序编号已存在");
            }
            process.setProcessCode(req.getProcessCode());
        }
        if (StringUtils.hasText(req.getProcessName())) {
            process.setProcessName(req.getProcessName());
        }
        if (req.getUnitPrice() != null) {
            process.setUnitPrice(scalePrice(req.getUnitPrice()));
        }
        if (req.getStatus() != null) {
            process.setStatus(req.getStatus());
        }
        processDictMapper.updateById(process);
        return process;
    }

    /** 有关联则停用，否则物理删除 */
    public void delete(Integer id) {
        SecurityUtils.requireAdmin();
        ProcessDict process = processDictMapper.selectById(id);
        if (process == null) {
            throw new BusinessException("工序不存在");
        }
        Long partLink = partProcessMapper.selectCount(new LambdaQueryWrapper<PartProcess>().eq(PartProcess::getProcessId, id));
        Long workerLink = workerProcessMapper.selectCount(new LambdaQueryWrapper<WorkerProcess>().eq(WorkerProcess::getProcessId, id));
        Long records = workRecordMapper.selectCount(new LambdaQueryWrapper<WorkRecord>().eq(WorkRecord::getProcessId, id));
        if ((partLink != null && partLink > 0) || (workerLink != null && workerLink > 0) || (records != null && records > 0)) {
            process.setStatus(0);
            processDictMapper.updateById(process);
            return;
        }
        processDictMapper.deleteById(id);
    }

    private BigDecimal scalePrice(BigDecimal price) {
        if (price == null) {
            return BigDecimal.ZERO.setScale(4, RoundingMode.HALF_UP);
        }
        if (price.compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessException("工价不能为负");
        }
        return price.setScale(4, RoundingMode.HALF_UP);
    }
}
