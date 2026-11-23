package com.xingtu.workshop.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class LoginResponse {
    private String token;
    private Integer workerId;
    private String workNo;
    private String name;
    private Boolean isAdmin;
    private Boolean firstLogin;
}
