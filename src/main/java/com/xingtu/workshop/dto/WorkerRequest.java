package com.xingtu.workshop.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class WorkerRequest {
    @NotBlank(message = "工号不能为空")
    private String workNo;
    @NotBlank(message = "姓名不能为空")
    private String name;
    private String phone;
    private String password;
    @NotNull(message = "是否管理员不能为空")
    private Integer isAdmin;
    private Integer status;
}
