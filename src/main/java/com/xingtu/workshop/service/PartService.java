package com.xingtu.workshop.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.xingtu.workshop.common.BusinessException;
import com.xingtu.workshop.dto.PartProcessBindRequest;
import com.xingtu.workshop.dto.PartRequest;
import com.xingtu.workshop.entity.Part;
import com.xingtu.workshop.entity.PartProcess;
import com.xingtu.workshop.entity.ProcessDict;
import com.xingtu.workshop.entity.WorkRecord;
import com.xingtu.workshop.mapper.BatchMapper;
import com.xingtu.workshop.mapper.PartMapper;
import com.xingtu.workshop.mapper.PartProcessMapper;
import com.xingtu.workshop.mapper.ProcessDictMapper;
import com.xingtu.workshop.mapper.WorkRecordMapper;
import com.xingtu.workshop.entity.Batch;
import com.xingtu.workshop.security.SecurityUtils;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PartService {

    private final PartMapper partMapper;
    private final PartProcessMapper partProcessMapper;
    private final ProcessDictMapper processDictMapper;
    private final BatchMapper batchMapper;
    private final WorkRecordMapper workRecordMapper;

    public List<Part> list(Integer status) {
        LambdaQueryWrapper<Part> qw = new LambdaQueryWrapper<>();
        if (status != null) {
            qw.eq(Part::getStatus, status);
        }
        qw.orderByDesc(Part::getId);
        return partMapper.selectList(qw);
    }

    public Part create(PartRequest req) {
        SecurityUtils.requireAdmin();
        Long count = partMapper.selectCount(new LambdaQueryWrapper<Part>().eq(Part::getPartCode, req.getPartCode()));
        if (count > 0) {
            throw new BusinessException("零件编号已存在");
        }
        Part part = new Part();
        part.setPartCode(req.getPartCode());
        part.setPartName(req.getPartName());
        part.setStatus(req.getStatus() == null ? 1 : req.getStatus());
        partMapper.insert(part);
        return part;
    }

    public Part update(Integer id, PartRequest req) {
        SecurityUtils.requireAdmin();
        Part part = partMapper.selectById(id);
        if (part == null) {
            throw new BusinessException("零件不存在");
        }
        if (StringUtils.hasText(req.getPartCode()) && !part.getPartCode().equals(req.getPartCode())) {
            Long count = partMapper.selectCount(new LambdaQueryWrapper<Part>().eq(Part::getPartCode, req.getPartCode()));
            if (count > 0) {
                throw new BusinessException("零件编号已存在");
            }
            part.setPartCode(req.getPartCode());
        }
        if (StringUtils.hasText(req.getPartName())) {
            part.setPartName(req.getPartName());
        }
        if (req.getStatus() != null) {
            part.setStatus(req.getStatus());
        }
        partMapper.updateById(part);
        return part;
    }

    public List<PartProcessVO> listProcesses(Integer partId) {
        List<PartProcess> links = partProcessMapper.selectList(new LambdaQueryWrapper<PartProcess>()
                .eq(PartProcess::getPartId, partId)
                .eq(PartProcess::getStatus, 1)
                .orderByAsc(PartProcess::getSortOrder));
        if (links.isEmpty()) {
            return List.of();
        }
        List<Integer> processIds = links.stream().map(PartProcess::getProcessId).toList();
        Map<Integer, ProcessDict> processMap = processDictMapper.selectBatchIds(processIds).stream()
                .collect(Collectors.toMap(ProcessDict::getId, p -> p));
        List<PartProcessVO> result = new ArrayList<>();
        for (PartProcess link : links) {
            ProcessDict process = processMap.get(link.getProcessId());
            if (process == null || process.getStatus() == null || process.getStatus() != 1) {
                continue;
            }
            PartProcessVO vo = new PartProcessVO();
            vo.setId(link.getId());
            vo.setPartId(link.getPartId());
            vo.setProcessId(process.getId());
            vo.setProcessCode(process.getProcessCode());
            vo.setProcessName(process.getProcessName());
            vo.setUnitPrice(process.getUnitPrice());
            vo.setSortOrder(link.getSortOrder());
            result.add(vo);
        }
        return result;
    }

    public PartProcess bindProcess(Integer partId, PartProcessBindRequest req) {
        SecurityUtils.requireAdmin();
        Part part = partMapper.selectById(partId);
        if (part == null) {
            throw new BusinessException("零件不存在");
        }
        ProcessDict process = processDictMapper.selectById(req.getProcessId());
        if (process == null) {
            throw new BusinessException("工序不存在");
        }
        Long count = partProcessMapper.selectCount(new LambdaQueryWrapper<PartProcess>()
                .eq(PartProcess::getPartId, partId)
                .eq(PartProcess::getProcessId, req.getProcessId()));
        if (count > 0) {
            throw new BusinessException("该零件已绑定该工序");
        }
        PartProcess link = new PartProcess();
        link.setPartId(partId);
        link.setProcessId(req.getProcessId());
        link.setSortOrder(req.getSortOrder() == null ? 0 : req.getSortOrder());
        link.setStatus(1);
        partProcessMapper.insert(link);
        return link;
    }

    public void updateSort(Integer partId, Integer processId, Integer sortOrder) {
        SecurityUtils.requireAdmin();
        PartProcess link = partProcessMapper.selectOne(new LambdaQueryWrapper<PartProcess>()
                .eq(PartProcess::getPartId, partId)
                .eq(PartProcess::getProcessId, processId));
        if (link == null) {
            throw new BusinessException("绑定关系不存在");
        }
        link.setSortOrder(sortOrder == null ? 0 : sortOrder);
        partProcessMapper.updateById(link);
    }

    public void unbind(Integer partId, Integer processId) {
        SecurityUtils.requireAdmin();
        partProcessMapper.delete(new LambdaQueryWrapper<PartProcess>()
                .eq(PartProcess::getPartId, partId)
                .eq(PartProcess::getProcessId, processId));
    }

    /** 有批次或报工记录则停用，否则物理删除 */
    public void delete(Integer id) {
        SecurityUtils.requireAdmin();
        Part part = partMapper.selectById(id);
        if (part == null) {
            throw new BusinessException("零件不存在");
        }
        Long batchCount = batchMapper.selectCount(new LambdaQueryWrapper<Batch>().eq(Batch::getPartId, id));
        Long recordCount = workRecordMapper.selectCount(new LambdaQueryWrapper<WorkRecord>().eq(WorkRecord::getPartId, id));
        if ((batchCount != null && batchCount > 0) || (recordCount != null && recordCount > 0)) {
            part.setStatus(0);
            partMapper.updateById(part);
            return;
        }
        partProcessMapper.delete(new LambdaQueryWrapper<PartProcess>().eq(PartProcess::getPartId, id));
        partMapper.deleteById(id);
    }

    @Data
    public static class PartProcessVO {
        private Integer id;
        private Integer partId;
        private Integer processId;
        private String processCode;
        private String processName;
        private java.math.BigDecimal unitPrice;
        private Integer sortOrder;
    }
}
