package com.xingtu.workshop.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.xingtu.workshop.entity.Part;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface PartMapper extends BaseMapper<Part> {
}
