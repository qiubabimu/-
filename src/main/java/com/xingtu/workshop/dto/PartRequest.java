package com.xingtu.workshop.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class PartRequest {
    @NotBlank(message = "零件编号不能为空")
    private String partCode;
    @NotBlank(message = "零件名称不能为空")
    private String partName;
    private Integer status;
}
