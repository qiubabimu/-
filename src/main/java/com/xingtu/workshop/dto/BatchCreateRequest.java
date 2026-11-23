package com.xingtu.workshop.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class BatchCreateRequest {
    @NotNull(message = "零件ID不能为空")
    private Integer partId;
    @NotNull(message = "批次总数不能为空")
    @Min(value = 1, message = "批次总数至少为1")
    private Integer totalQuantity;
    private String remark;
    private String batchNo;
}
