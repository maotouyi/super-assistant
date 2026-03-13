package com.superassistant.module.schedule.task;

import com.superassistant.module.schedule.service.BarkNotifyService;
import com.superassistant.module.schedule.service.ScheduleService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class ScheduleNotifier {

    private final ScheduleService scheduleService;
    private final BarkNotifyService barkNotifyService;

    public ScheduleNotifier(ScheduleService scheduleService, BarkNotifyService barkNotifyService) {
        this.scheduleService = scheduleService;
        this.barkNotifyService = barkNotifyService;
    }

    @Scheduled(cron = "0 0 8,13,18,23 * * ?")
    public void checkAndNotify() {
        long count = scheduleService.countTodayPending();
        if (count > 0) {
            barkNotifyService.pushTodayPending(count);
        }
    }
}
