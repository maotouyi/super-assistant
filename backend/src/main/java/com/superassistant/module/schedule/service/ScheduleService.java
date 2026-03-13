package com.superassistant.module.schedule.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.superassistant.common.BusinessException;
import com.superassistant.module.schedule.dto.ScheduleSaveRequest;
import com.superassistant.module.schedule.entity.Schedule;
import com.superassistant.module.schedule.mapper.ScheduleMapper;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class ScheduleService {

    private final ScheduleMapper scheduleMapper;

    public ScheduleService(ScheduleMapper scheduleMapper) {
        this.scheduleMapper = scheduleMapper;
    }

    public List<Schedule> listSchedules(LocalDate startDate, LocalDate endDate) {
        LambdaQueryWrapper<Schedule> wrapper = new LambdaQueryWrapper<Schedule>()
                .orderByAsc(Schedule::getTaskDate)
                .orderByDesc(Schedule::getId);
        if (startDate != null) {
            wrapper.ge(Schedule::getTaskDate, startDate);
        }
        if (endDate != null) {
            wrapper.le(Schedule::getTaskDate, endDate);
        }
        return scheduleMapper.selectList(wrapper);
    }

    public void createSchedule(ScheduleSaveRequest request) {
        Schedule schedule = new Schedule();
        schedule.setTaskDate(request.getTaskDate());
        schedule.setContent(request.getContent());
        schedule.setPriorityColor(request.getPriorityColor() == null ? "#FFFFFF" : request.getPriorityColor());
        schedule.setStatus(0);
        scheduleMapper.insert(schedule);
    }

    public void updateSchedule(Integer id, ScheduleSaveRequest request) {
        Schedule schedule = requireSchedule(id);
        schedule.setTaskDate(request.getTaskDate());
        schedule.setContent(request.getContent());
        schedule.setPriorityColor(request.getPriorityColor() == null ? "#FFFFFF" : request.getPriorityColor());
        scheduleMapper.updateById(schedule);
    }

    public void updateStatus(Integer id, Integer status) {
        if (status == null || (status != 1 && status != 2)) {
            throw new BusinessException("状态仅支持1(完成)或2(未完成)");
        }
        Schedule schedule = requireSchedule(id);
        schedule.setStatus(status);
        scheduleMapper.updateById(schedule);
    }

    public long countTodayPending() {
        LocalDate today = LocalDate.now();
        Long count = scheduleMapper.selectCount(new LambdaQueryWrapper<Schedule>()
                .eq(Schedule::getTaskDate, today)
                .eq(Schedule::getStatus, 0));
        return count == null ? 0 : count;
    }

    private Schedule requireSchedule(Integer id) {
        Schedule schedule = scheduleMapper.selectById(id);
        if (schedule == null) {
            throw new BusinessException("日程不存在: " + id);
        }
        return schedule;
    }
}
