package com.xingtu.workshop.controller;

import com.xingtu.workshop.common.Result;
import com.xingtu.workshop.config.WechatMiniappProperties;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@Tag(name = "系统配置")
@RestController
@RequestMapping("/api/config")
@RequiredArgsConstructor
public class ConfigController {

    private final WechatMiniappProperties wechatMiniappProperties;

    @Operation(summary = "公开配置（不含 AppSecret）")
    @GetMapping("/public")
    public Result<Map<String, Object>> publicConfig() {
        Map<String, Object> data = new HashMap<>();
        data.put("appId", nullToEmpty(wechatMiniappProperties.getAppId()));
        data.put("apiBaseUrl", nullToEmpty(wechatMiniappProperties.getApiBaseUrl()));
        data.put("requestDomain", nullToEmpty(wechatMiniappProperties.getRequestDomain()));
        data.put("socketDomain", nullToEmpty(wechatMiniappProperties.getSocketDomain()));
        data.put("uploadDomain", nullToEmpty(wechatMiniappProperties.getUploadDomain()));
        data.put("downloadDomain", nullToEmpty(wechatMiniappProperties.getDownloadDomain()));
        data.put("configured", wechatMiniappProperties.isConfigured());
        data.put("hasAppSecret", StringUtils.hasText(wechatMiniappProperties.getAppSecret()));
        return Result.ok(data);
    }

    private String nullToEmpty(String v) {
        return v == null ? "" : v;
    }
}
