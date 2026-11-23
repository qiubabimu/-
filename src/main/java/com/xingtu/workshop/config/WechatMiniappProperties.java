package com.xingtu.workshop.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * 微信小程序 AppID / 服务器域名等配置（与微信公众平台开发设置对应）。
 */
@Data
@Component
@ConfigurationProperties(prefix = "wechat.miniapp")
public class WechatMiniappProperties {

    /** 小程序 AppID（与 project.config.json 中 appid 一致） */
    private String appId = "";

    /** 小程序 AppSecret（仅服务端使用，勿下发到前端） */
    private String appSecret = "";

    /**
     * request 合法域名（https://域名，不含路径）
     * 微信公众平台 → 开发 → 开发管理 → 开发设置 → 服务器域名
     */
    private String requestDomain = "";

    /** socket 合法域名 */
    private String socketDomain = "";

    /** uploadFile 合法域名 */
    private String uploadDomain = "";

    /** downloadFile 合法域名 */
    private String downloadDomain = "";

    /** 业务 API 根地址，如 https://api.example.com （小程序 baseUrl） */
    private String apiBaseUrl = "";

    /** 管理后台前端来源，用于 CORS，如 https://admin.example.com */
    private List<String> adminOrigins = new ArrayList<>();

    /** 是否已填写 AppID */
    public boolean isConfigured() {
        return appId != null && !appId.isBlank();
    }
}
