package com.xingtu.workshop.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("worker_processes")
public class WorkerProcess {
    @TableId(type = IdType.AUTO)
    private Integer id;
    private Integer workerId;
    private Integer processId;
    private Integer status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
