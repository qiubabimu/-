package com.xingtu.workshop.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("parts")
public class Part {
    @TableId(type = IdType.AUTO)
    private Integer id;
    private String partCode;
    private String partName;
    private Integer status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
