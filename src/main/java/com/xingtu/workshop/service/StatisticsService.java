package com.xingtu.workshop.service;

import com.alibaba.excel.EasyExcel;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.xingtu.workshop.common.BusinessException;
import com.xingtu.workshop.entity.WorkRecord;
import com.xingtu.workshop.entity.Worker;
import com.xingtu.workshop.mapper.WorkRecordMapper;
import com.xingtu.workshop.mapper.WorkerMapper;
import com.xingtu.workshop.security.SecurityUtils;
import jakarta.servlet.http.HttpServletResponse;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class StatisticsService {

    private final WorkRecordMapper workRecordMapper;
    private final WorkerMapper workerMapper;
    private final BatchService batchService;

    public Map<String, Object> workerSummary(LocalDate start, LocalDate end) {
        Integer workerId = SecurityUtils.currentWorkerId();
        LocalDate[] range = resolveRange(start, end, "month");
        Map<String, Object> sum = workRecordMapper.sumByWorkerAndDate(workerId, range[0], range[1]);
        Map<String, Object> result = new HashMap<>();
        result.put("startDate", range[0]);
        result.put("endDate", range[1]);
        result.put("totalGood", sum == null ? 0 : sum.get("totalGood"));
        result.put("totalBad", sum == null ? 0 : sum.get("totalBad"));
        result.put("totalPrice", sum == null ? BigDecimal.ZERO : sum.get("totalPrice"));
        return result;
    }

    public List<Map<String, Object>> workerDaily(LocalDate start, LocalDate end) {
        Integer workerId = SecurityUtils.currentWorkerId();
        LocalDate[] range = resolveRange(start, end, "month");
        return workRecordMapper.groupByDate(workerId, range[0], range[1]);
    }

    public List<Map<String, Object>> workerByProcess(LocalDate start, LocalDate end) {
        Integer workerId = SecurityUtils.currentWorkerId();
        LocalDate[] range = resolveRange(start, end, "month");
        return workRecordMapper.groupByProcess(workerId, range[0], range[1]);
    }

    public Map<String, Object> allSummary(LocalDate start, LocalDate end) {
        SecurityUtils.requireAdmin();
        LocalDate[] range = resolveRange(start, end, "month");
        Map<String, Object> sum = workRecordMapper.sumAll(range[0], range[1]);
        Map<String, Object> result = new HashMap<>();
        result.put("startDate", range[0]);
        result.put("endDate", range[1]);
        result.put("totalGood", sum == null ? 0 : sum.get("totalGood"));
        result.put("totalBad", sum == null ? 0 : sum.get("totalBad"));
        result.put("totalPrice", sum == null ? BigDecimal.ZERO : sum.get("totalPrice"));
        result.put("recordCount", sum == null ? 0 : sum.get("recordCount"));
        return result;
    }

    public Object batchReport(Integer batchId) {
        SecurityUtils.requireAdmin();
        return batchService.detail(batchId);
    }

    public void export(LocalDate start, LocalDate end, HttpServletResponse response) throws IOException {
        SecurityUtils.requireAdmin();
        LocalDate[] range = resolveRange(start, end, "month");
        List<WorkRecord> records = workRecordMapper.selectList(new LambdaQueryWrapper<WorkRecord>()
                .ge(WorkRecord::getWorkDate, range[0])
                .le(WorkRecord::getWorkDate, range[1])
                .orderByDesc(WorkRecord::getWorkDate)
                .orderByDesc(WorkRecord::getId));

        List<ExportRow> rows = records.stream().map(r -> {
            ExportRow row = new ExportRow();
            Worker w = workerMapper.selectById(r.getWorkerId());
            row.setWorkNo(w == null ? "" : w.getWorkNo());
            row.setWorkerName(w == null ? "" : w.getName());
            row.setBatchNo(r.getBatchNoSnapshot());
            row.setPartName(r.getPartNameSnapshot());
            row.setProcessName(r.getProcessNameSnapshot());
            row.setGoodCount(r.getGoodCount());
            row.setBadCount(r.getBadCount());
            row.setUnitPrice(r.getUnitPriceSnapshot());
            row.setTotalPrice(r.getTotalPrice());
            row.setWorkDate(r.getWorkDate() == null ? "" : r.getWorkDate().toString());
            return row;
        }).toList();

        String fileName = URLEncoder.encode("报工记录_" + range[0] + "_" + range[1] + ".xlsx", StandardCharsets.UTF_8)
                .replaceAll("\\+", "%20");
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding("utf-8");
        response.setHeader("Content-disposition", "attachment;filename*=utf-8''" + fileName);
        EasyExcel.write(response.getOutputStream(), ExportRow.class).sheet("报工记录").doWrite(rows);
    }

    private LocalDate[] resolveRange(LocalDate start, LocalDate end, String defaultPeriod) {
        if (start != null && end != null) {
            if (end.isBefore(start)) {
                throw new BusinessException("结束日期不能早于开始日期");
            }
            return new LocalDate[]{start, end};
        }
        LocalDate today = LocalDate.now();
        return switch (defaultPeriod) {
            case "day" -> new LocalDate[]{today, today};
            case "week" -> {
                LocalDate monday = today.with(DayOfWeek.MONDAY);
                yield new LocalDate[]{monday, today};
            }
            default -> new LocalDate[]{today.withDayOfMonth(1), today};
        };
    }

    @Data
    public static class ExportRow {
        @com.alibaba.excel.annotation.ExcelProperty("工号")
        private String workNo;
        @com.alibaba.excel.annotation.ExcelProperty("姓名")
        private String workerName;
        @com.alibaba.excel.annotation.ExcelProperty("批次号")
        private String batchNo;
        @com.alibaba.excel.annotation.ExcelProperty("零件")
        private String partName;
        @com.alibaba.excel.annotation.ExcelProperty("工序")
        private String processName;
        @com.alibaba.excel.annotation.ExcelProperty("成品数")
        private Integer goodCount;
        @com.alibaba.excel.annotation.ExcelProperty("报废数")
        private Integer badCount;
        @com.alibaba.excel.annotation.ExcelProperty("单价")
        private BigDecimal unitPrice;
        @com.alibaba.excel.annotation.ExcelProperty("金额")
        private BigDecimal totalPrice;
        @com.alibaba.excel.annotation.ExcelProperty("报工日期")
        private String workDate;
    }
}
