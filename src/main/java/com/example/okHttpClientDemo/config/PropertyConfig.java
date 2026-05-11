package com.example.okHttpClientDemo.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * 應用程式屬性設定類別。
 *
 * <p>此類別透過 Spring 的 {@code @Value} 注入機制，
 * 自動從 {@code src/main/resources/application.properties} 載入
 * API 相關的設定值，包含目標伺服器網址、Proxy 設定等。</p>
 *
 * <p>設定檔範例：</p>
 * <pre>
 * api.url=http://localhost:3000
 * api.useProxy=false
 * api.proxyHost=10.198.135.4
 * api.port=80
 * </pre>
 *
 * @author  okHttpClientDemo
 * @version 1.0
 */
@Component
public class PropertyConfig {

    /**
     * 目標 API 的基底 URL，例如 {@code http://localhost:3000}。
     * 對應 {@code application.properties} 中的 {@code api.url}。
     */
    @Value("${api.url}")
    private String apiUrl;

    /**
     * 是否啟用 HTTP Proxy。
     * {@code true} 表示所有 HTTP 請求都會透過 Proxy 伺服器轉發。
     * 對應 {@code application.properties} 中的 {@code api.useProxy}。
     */
    @Value("${api.useProxy}")
    private boolean useProxy;

    /**
     * Proxy 伺服器的主機名稱或 IP 位址，例如 {@code 10.198.135.4}。
     * 對應 {@code application.properties} 中的 {@code api.proxyHost}。
     */
    @Value("${api.proxyHost}")
    private String proxyHost;

    /**
     * Proxy 伺服器的連接埠號，例如 {@code 80}。
     * 對應 {@code application.properties} 中的 {@code api.port}。
     */
    @Value("${api.port}")
    private int proxyPort;

    // -------------------------------------------------------------------------
    // Getter 方法
    // -------------------------------------------------------------------------

    /**
     * 取得目標 API 的基底 URL。
     *
     * @return API 基底 URL 字串，例如 {@code http://localhost:3000}
     */
    public String getApiUrl() {
        return apiUrl;
    }

    /**
     * 判斷是否啟用 HTTP Proxy。
     *
     * @return 若啟用 Proxy 則回傳 {@code true}，否則回傳 {@code false}
     */
    public boolean isUseProxy() {
        return useProxy;
    }

    /**
     * 取得 Proxy 伺服器的主機名稱或 IP 位址。
     *
     * @return Proxy 主機字串
     */
    public String getProxyHost() {
        return proxyHost;
    }

    /**
     * 取得 Proxy 伺服器的連接埠號。
     *
     * @return Proxy 連接埠號
     */
    public int getProxyPort() {
        return proxyPort;
    }
}
