package com.xingtu.workshop.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class PartProcessBindRequest {
    @NotNull(message = "工序ID不能为空")
    private Integer processId;
    private Integer sortOrder;
}
