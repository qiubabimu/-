package com.xingtu.workshop.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.xingtu.workshop.entity.OperationLog;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface OperationLogMapper extends BaseMapper<OperationLog> {
}
