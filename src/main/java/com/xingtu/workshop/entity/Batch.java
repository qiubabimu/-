package com.xingtu.workshop.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("batches")
public class Batch {
    @TableId(type = IdType.AUTO)
    private Integer id;
    private String batchNo;
    private Integer partId;
    private Integer totalQuantity;
    private Integer status;
    private Integer createdBy;
    private String remark;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
