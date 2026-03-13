package com.superassistant.module.schedule.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.superassistant.module.schedule.entity.Schedule;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ScheduleMapper extends BaseMapper<Schedule> {
}
