package com.superassistant.module.schedule.service;

import com.superassistant.config.BarkProperties;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;

@Service
public class BarkNotifyService {

    private final BarkProperties barkProperties;
    private final RestTemplate restTemplate;

    public BarkNotifyService(BarkProperties barkProperties, RestTemplate restTemplate) {
        this.barkProperties = barkProperties;
        this.restTemplate = restTemplate;
    }

    public void pushTodayPending(long pendingCount) {
        if (!barkProperties.isEnabled() || barkProperties.getKey() == null || barkProperties.getKey().trim().isEmpty()) {
            return;
        }
        String title = encode("今日待办提醒");
        String body = encode("您还有 " + pendingCount + " 条待办未完成");
        String url = barkProperties.getBaseUrl() + "/" + barkProperties.getKey() + "/" + title + "/" + body;
        restTemplate.getForObject(url, String.class);
    }

    private String encode(String val) {
        try {
            return URLEncoder.encode(val, "UTF-8");
        } catch (UnsupportedEncodingException e) {
            return val;
        }
    }
}
