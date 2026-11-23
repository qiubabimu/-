package com.xingtu.workshop.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("work_records")
public class WorkRecord {
    @TableId(type = IdType.AUTO)
    private Integer id;
    private Integer workerId;
    private Integer batchId;
    private Integer partId;
    private Integer processId;
    private Integer goodCount;
    private Integer badCount;
    private BigDecimal totalPrice;
    private BigDecimal unitPriceSnapshot;
    private String processNameSnapshot;
    private String partNameSnapshot;
    private String batchNoSnapshot;
    private LocalDate workDate;
    private String remark;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
