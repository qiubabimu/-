package com.xingtu.workshop.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

@Data
public class WorkSubmitRequest {
    @NotNull(message = "批次ID不能为空")
    private Integer batchId;
    @NotNull(message = "工序ID不能为空")
    private Integer processId;
    @NotNull(message = "成品数不能为空")
    @Min(value = 0, message = "成品数不能为负")
    private Integer goodCount;
    @Min(value = 0, message = "报废数不能为负")
    private Integer badCount;
    private LocalDate workDate;
    private String remark;
}
