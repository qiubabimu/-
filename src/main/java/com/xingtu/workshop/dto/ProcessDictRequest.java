package com.xingtu.workshop.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class ProcessDictRequest {
    @NotBlank(message = "工序编号不能为空")
    private String processCode;
    @NotBlank(message = "工序名称不能为空")
    private String processName;
    @NotNull(message = "工价不能为空")
    private BigDecimal unitPrice;
    private Integer status;
}
