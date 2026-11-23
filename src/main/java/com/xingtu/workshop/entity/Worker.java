package com.xingtu.workshop.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("workers")
public class Worker {
    @TableId(type = IdType.AUTO)
    private Integer id;
    private String workNo;
    private String name;
    private String password;
    private String phone;
    private Integer isAdmin;
    private Integer firstLogin;
    private Integer status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
