package com.xingtu.workshop.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xingtu.workshop.common.BusinessException;
import com.xingtu.workshop.common.PageResult;
import com.xingtu.workshop.dto.BatchCreateRequest;
import com.xingtu.workshop.entity.Batch;
import com.xingtu.workshop.entity.Part;
import com.xingtu.workshop.entity.PartProcess;
import com.xingtu.workshop.entity.ProcessDict;
import com.xingtu.workshop.mapper.BatchMapper;
import com.xingtu.workshop.mapper.PartMapper;
import com.xingtu.workshop.mapper.PartProcessMapper;
import com.xingtu.workshop.mapper.ProcessDictMapper;
import com.xingtu.workshop.mapper.WorkRecordMapper;
import com.xingtu.workshop.security.SecurityUtils;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
@Service
@RequiredArgsConstructor
public class BatchService {

    private final BatchMapper batchMapper;
    private final PartMapper partMapper;
    private final PartProcessMapper partProcessMapper;
    private final ProcessDictMapper processDictMapper;
    private final WorkRecordMapper workRecordMapper;

    public Batch create(BatchCreateRequest req) {
        SecurityUtils.requireAdmin();
        Part part = partMapper.selectById(req.getPartId());
        if (part == null || part.getStatus() == null || part.getStatus() != 1) {
            throw new BusinessException("零件不存在或已停用");
        }
        Batch batch = new Batch();
        batch.setBatchNo(StringUtils.hasText(req.getBatchNo()) ? req.getBatchNo() : generateBatchNo());
        batch.setPartId(req.getPartId());
        batch.setTotalQuantity(req.getTotalQuantity());
        batch.setStatus(1);
        batch.setCreatedBy(SecurityUtils.currentWorkerId());
        batch.setRemark(req.getRemark());
        try {
            batchMapper.insert(batch);
        } catch (Exception e) {
            throw new BusinessException("批次号已存在");
        }
        return batch;
    }

    public PageResult<BatchVO> page(long page, long size, Integer partId, Integer status, String keyword) {
        SecurityUtils.requireAdmin();
        LambdaQueryWrapper<Batch> qw = new LambdaQueryWrapper<>();
        if (partId != null) {
            qw.eq(Batch::getPartId, partId);
        }
        if (status != null) {
            qw.eq(Batch::getStatus, status);
        }
        if (StringUtils.hasText(keyword)) {
            qw.like(Batch::getBatchNo, keyword);
        }
        qw.orderByDesc(Batch::getId);
        Page<Batch> result = batchMapper.selectPage(new Page<>(page, size), qw);
        List<BatchVO> vos = result.getRecords().stream().map(this::toVO).toList();
        return PageResult.of(result.getTotal(), page, size, vos);
    }

    public BatchDetailVO detail(Integer id) {
        SecurityUtils.requireAdmin();
        Batch batch = batchMapper.selectById(id);
        if (batch == null) {
            throw new BusinessException("批次不存在");
        }
        BatchDetailVO vo = new BatchDetailVO();
        vo.setBatch(toVO(batch));
        vo.setProgress(progress(id));
        return vo;
    }

    public List<ProcessProgressVO> progress(Integer batchId) {
        Batch batch = batchMapper.selectById(batchId);
        if (batch == null) {
            throw new BusinessException("批次不存在");
        }
        List<PartProcess> links = partProcessMapper.selectList(new LambdaQueryWrapper<PartProcess>()
                .eq(PartProcess::getPartId, batch.getPartId())
                .eq(PartProcess::getStatus, 1)
                .orderByAsc(PartProcess::getSortOrder));
        List<ProcessProgressVO> list = new ArrayList<>();
        for (PartProcess link : links) {
            ProcessDict process = processDictMapper.selectById(link.getProcessId());
            if (process == null) {
                continue;
            }
            Integer done = workRecordMapper.sumGoodByBatchAndProcess(batchId, process.getId());
            ProcessProgressVO p = new ProcessProgressVO();
            p.setProcessId(process.getId());
            p.setProcessCode(process.getProcessCode());
            p.setProcessName(process.getProcessName());
            p.setSortOrder(link.getSortOrder());
            p.setDoneCount(done == null ? 0 : done);
            p.setTotalQuantity(batch.getTotalQuantity());
            p.setRate(batch.getTotalQuantity() == 0 ? 0.0 :
                    Math.min(100.0, p.getDoneCount() * 100.0 / batch.getTotalQuantity()));
            list.add(p);
        }
        return list;
    }

    public List<BatchVO> available(Integer partId) {
        LambdaQueryWrapper<Batch> qw = new LambdaQueryWrapper<Batch>().eq(Batch::getStatus, 1);
        if (partId != null) {
            qw.eq(Batch::getPartId, partId);
        }
        qw.orderByDesc(Batch::getId);
        return batchMapper.selectList(qw).stream().map(this::toVO).toList();
    }

    public Batch updateStatus(Integer id, Integer status) {
        SecurityUtils.requireAdmin();
        Batch batch = batchMapper.selectById(id);
        if (batch == null) {
            throw new BusinessException("批次不存在");
        }
        if (status == null || status < 0 || status > 2) {
            throw new BusinessException("无效状态");
        }
        batch.setStatus(status);
        batchMapper.updateById(batch);
        return batch;
    }

    /** 有报工记录则取消，否则物理删除 */
    public void delete(Integer id) {
        SecurityUtils.requireAdmin();
        Batch batch = batchMapper.selectById(id);
        if (batch == null) {
            throw new BusinessException("批次不存在");
        }
        Long recordCount = workRecordMapper.selectCount(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<com.xingtu.workshop.entity.WorkRecord>()
                        .eq(com.xingtu.workshop.entity.WorkRecord::getBatchId, id));
        if (recordCount != null && recordCount > 0) {
            batch.setStatus(0);
            batchMapper.updateById(batch);
            return;
        }
        batchMapper.deleteById(id);
    }

    private BatchVO toVO(Batch batch) {
        BatchVO vo = new BatchVO();
        vo.setId(batch.getId());
        vo.setBatchNo(batch.getBatchNo());
        vo.setPartId(batch.getPartId());
        vo.setTotalQuantity(batch.getTotalQuantity());
        vo.setStatus(batch.getStatus());
        vo.setRemark(batch.getRemark());
        vo.setCreatedAt(batch.getCreatedAt());
        Part part = partMapper.selectById(batch.getPartId());
        if (part != null) {
            vo.setPartCode(part.getPartCode());
            vo.setPartName(part.getPartName());
        }
        List<ProcessProgressVO> progress = progress(batch.getId());
        int maxDone = progress.stream().mapToInt(ProcessProgressVO::getDoneCount).max().orElse(0);
        vo.setMaxDoneCount(maxDone);
        vo.setCompletionRate(batch.getTotalQuantity() == 0 ? 0.0 :
                Math.min(100.0, maxDone * 100.0 / batch.getTotalQuantity()));
        return vo;
    }

    private String generateBatchNo() {
        String prefix = "B" + LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE) + "-";
        Long count = batchMapper.selectCount(new LambdaQueryWrapper<Batch>().likeRight(Batch::getBatchNo, prefix));
        return prefix + String.format("%03d", count + 1);
    }

    @Data
    public static class BatchVO {
        private Integer id;
        private String batchNo;
        private Integer partId;
        private String partCode;
        private String partName;
        private Integer totalQuantity;
        private Integer status;
        private String remark;
        private Integer maxDoneCount;
        private Double completionRate;
        private java.time.LocalDateTime createdAt;
    }

    @Data
    public static class BatchDetailVO {
        private BatchVO batch;
        private List<ProcessProgressVO> progress;
    }

    @Data
    public static class ProcessProgressVO {
        private Integer processId;
        private String processCode;
        private String processName;
        private Integer sortOrder;
        private Integer doneCount;
        private Integer totalQuantity;
        private Double rate;
    }
}
