package com.example.okHttpClientDemo.utilities;

/**
 * HTTP 請求的 Content-Type 列舉。
 *
 * <p>用於 {@link OkHttpClientUtility} 的帶格式多載方法，
 * 取代原本的 {@code String} 參數，避免開發者輸入錯誤的 Content-Type 字串。</p>
 *
 * <p>使用範例：</p>
 * <pre>
 * okHttpClientUtility.post("/items", formData, ContentType.APPLICATION_JSON);
 * okHttpClientUtility.put("/items", "123", formData, ContentType.APPLICATION_X_WWW_FORM_URLENCODED);
 * </pre>
 *
 * @author  okHttpClientDemo
 * @version 1.0
 */
public enum ContentType {

    /** multipart/form-data（預設格式，表單多欄位上傳） */
    MULTIPART_FORM_DATA("multipart/form-data"),

    /** application/json（JSON 物件序列化） */
    APPLICATION_JSON("application/json"),

    /** application/x-www-form-urlencoded（URL 百分比編碼表單） */
    APPLICATION_X_WWW_FORM_URLENCODED("application/x-www-form-urlencoded");

    /** MIME 類型字串，用於設定 OkHttp 的 MediaType */
    private final String mimeType;

    ContentType(String mimeType) {
        this.mimeType = mimeType;
    }

    /**
     * 取得對應的 MIME 類型字串。
     *
     * @return MIME 類型字串，例如 {@code "application/json"}
     */
    public String getMimeType() {
        return mimeType;
    }
}
