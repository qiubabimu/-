package com.xingtu.workshop.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xingtu.workshop.common.BusinessException;
import com.xingtu.workshop.common.PageResult;
import com.xingtu.workshop.dto.WorkSubmitRequest;
import com.xingtu.workshop.entity.*;
import com.xingtu.workshop.mapper.*;
import com.xingtu.workshop.security.LoginUser;
import com.xingtu.workshop.security.SecurityUtils;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class WorkRecordService {

    private final WorkRecordMapper workRecordMapper;
    private final BatchMapper batchMapper;
    private final PartMapper partMapper;
    private final ProcessDictMapper processDictMapper;
    private final PartProcessMapper partProcessMapper;
    private final WorkerProcessMapper workerProcessMapper;
    private final WorkerMapper workerMapper;
    private final BatchService batchService;

    @Transactional
    public Map<String, Object> submit(WorkSubmitRequest req) {
        LoginUser user = SecurityUtils.currentUser();
        Batch batch = batchMapper.selectById(req.getBatchId());
        if (batch == null) {
            throw new BusinessException("批次不存在");
        }
        if (batch.getStatus() == null || batch.getStatus() != 1) {
            throw new BusinessException("批次不在生产中，无法报工");
        }

        Long bindCount = partProcessMapper.selectCount(new LambdaQueryWrapper<PartProcess>()
                .eq(PartProcess::getPartId, batch.getPartId())
                .eq(PartProcess::getProcessId, req.getProcessId())
                .eq(PartProcess::getStatus, 1));
        if (bindCount == 0) {
            throw new BusinessException("该零件未配置此工序");
        }

        if (!user.isAdmin()) {
            Long auth = workerProcessMapper.selectCount(new LambdaQueryWrapper<WorkerProcess>()
                    .eq(WorkerProcess::getWorkerId, user.getWorkerId())
                    .eq(WorkerProcess::getProcessId, req.getProcessId())
                    .eq(WorkerProcess::getStatus, 1));
            if (auth == 0) {
                throw new BusinessException("您没有该工序的报工权限");
            }
        }

        int good = req.getGoodCount() == null ? 0 : req.getGoodCount();
        int bad = req.getBadCount() == null ? 0 : req.getBadCount();
        if (good + bad <= 0) {
            throw new BusinessException("成品数与报废数不能同时为0");
        }

        Integer already = workRecordMapper.sumGoodByBatchAndProcess(batch.getId(), req.getProcessId());
        int done = already == null ? 0 : already;
        if (done + good > batch.getTotalQuantity()) {
            throw new BusinessException("报工后成品数将超过批次总数（已报" + done + "，批次总数" + batch.getTotalQuantity() + "）");
        }

        ProcessDict process = processDictMapper.selectById(req.getProcessId());
        if (process == null || process.getStatus() == null || process.getStatus() != 1) {
            throw new BusinessException("工序不存在或已停用");
        }
        Part part = partMapper.selectById(batch.getPartId());
        if (part == null) {
            throw new BusinessException("零件不存在");
        }

        BigDecimal unitPrice = process.getUnitPrice().setScale(4, RoundingMode.HALF_UP);
        BigDecimal totalPrice = unitPrice.multiply(BigDecimal.valueOf(good)).setScale(4, RoundingMode.HALF_UP);
        LocalDate workDate = req.getWorkDate() == null ? LocalDate.now() : req.getWorkDate();

        WorkRecord record = new WorkRecord();
        record.setWorkerId(user.getWorkerId());
        record.setBatchId(batch.getId());
        record.setPartId(part.getId());
        record.setProcessId(process.getId());
        record.setGoodCount(good);
        record.setBadCount(bad);
        record.setTotalPrice(totalPrice);
        record.setUnitPriceSnapshot(unitPrice);
        record.setProcessNameSnapshot(process.getProcessName());
        record.setPartNameSnapshot(part.getPartName());
        record.setBatchNoSnapshot(batch.getBatchNo());
        record.setWorkDate(workDate);
        record.setRemark(req.getRemark());

        try {
            workRecordMapper.insert(record);
        } catch (DuplicateKeyException e) {
            throw new BusinessException("同一天同一批次同一工序只能报工一次");
        }

        // 所有工序完成数均达到批次总数则自动完成
        autoCompleteBatchIfNeeded(batch);

        Map<String, Object> result = new HashMap<>();
        result.put("id", record.getId());
        result.put("totalPrice", totalPrice);
        result.put("unitPriceSnapshot", unitPrice);
        return result;
    }

    private void autoCompleteBatchIfNeeded(Batch batch) {
        var progress = batchService.progress(batch.getId());
        if (progress.isEmpty()) {
            return;
        }
        boolean allDone = progress.stream().allMatch(p -> p.getDoneCount() >= batch.getTotalQuantity());
        if (allDone) {
            batch.setStatus(2);
            batchMapper.updateById(batch);
        }
    }

    public PageResult<WorkRecordVO> myRecords(long page, long size, LocalDate start, LocalDate end) {
        Integer workerId = SecurityUtils.currentWorkerId();
        return queryRecords(page, size, workerId, null, null, null, null, start, end);
    }

    public PageResult<WorkRecordVO> allRecords(long page, long size, Integer workerId, Integer partId,
                                               Integer processId, Integer batchId, LocalDate start, LocalDate end) {
        SecurityUtils.requireAdmin();
        return queryRecords(page, size, workerId, partId, processId, batchId, null, start, end);
    }

    public void delete(Integer id) {
        SecurityUtils.requireAdmin();
        WorkRecord record = workRecordMapper.selectById(id);
        if (record == null) {
            throw new BusinessException("报工记录不存在");
        }
        workRecordMapper.deleteById(id);
    }

    private PageResult<WorkRecordVO> queryRecords(long page, long size, Integer workerId, Integer partId,
                                                  Integer processId, Integer batchId, String batchNo,
                                                  LocalDate start, LocalDate end) {
        LambdaQueryWrapper<WorkRecord> qw = new LambdaQueryWrapper<>();
        if (workerId != null) {
            qw.eq(WorkRecord::getWorkerId, workerId);
        }
        if (partId != null) {
            qw.eq(WorkRecord::getPartId, partId);
        }
        if (processId != null) {
            qw.eq(WorkRecord::getProcessId, processId);
        }
        if (batchId != null) {
            qw.eq(WorkRecord::getBatchId, batchId);
        }
        if (start != null) {
            qw.ge(WorkRecord::getWorkDate, start);
        }
        if (end != null) {
            qw.le(WorkRecord::getWorkDate, end);
        }
        qw.orderByDesc(WorkRecord::getId);
        Page<WorkRecord> result = workRecordMapper.selectPage(new Page<>(page, size), qw);
        var vos = result.getRecords().stream().map(this::toVO).toList();
        return PageResult.of(result.getTotal(), page, size, vos);
    }

    private WorkRecordVO toVO(WorkRecord r) {
        WorkRecordVO vo = new WorkRecordVO();
        vo.setId(r.getId());
        vo.setWorkerId(r.getWorkerId());
        vo.setBatchId(r.getBatchId());
        vo.setPartId(r.getPartId());
        vo.setProcessId(r.getProcessId());
        vo.setGoodCount(r.getGoodCount());
        vo.setBadCount(r.getBadCount());
        vo.setTotalPrice(r.getTotalPrice());
        vo.setUnitPriceSnapshot(r.getUnitPriceSnapshot());
        vo.setProcessNameSnapshot(r.getProcessNameSnapshot());
        vo.setPartNameSnapshot(r.getPartNameSnapshot());
        vo.setBatchNoSnapshot(r.getBatchNoSnapshot());
        vo.setWorkDate(r.getWorkDate());
        vo.setRemark(r.getRemark());
        vo.setCreatedAt(r.getCreatedAt());
        Worker worker = workerMapper.selectById(r.getWorkerId());
        if (worker != null) {
            vo.setWorkerName(worker.getName());
            vo.setWorkNo(worker.getWorkNo());
        }
        return vo;
    }

    @Data
    public static class WorkRecordVO {
        private Integer id;
        private Integer workerId;
        private String workNo;
        private String workerName;
        private Integer batchId;
        private Integer partId;
        private Integer processId;
        private Integer goodCount;
        private Integer badCount;
        private BigDecimal totalPrice;
        private BigDecimal unitPriceSnapshot;
        private String processNameSnapshot;
        private String partNameSnapshot;
        private String batchNoSnapshot;
        private LocalDate workDate;
        private String remark;
        private java.time.LocalDateTime createdAt;
    }
}
