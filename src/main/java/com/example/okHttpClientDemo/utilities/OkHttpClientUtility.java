package com.example.okHttpClientDemo.utilities;

import com.example.okHttpClientDemo.config.PropertyConfig;
import com.fasterxml.jackson.databind.ObjectMapper;
import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import okhttp3.HttpUrl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.Proxy;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * OkHttp HTTP 用戶端工具類別。
 *
 * <p>封裝 OkHttp3 常用的五種 HTTP 方法（GET、POST、PUT、PATCH、DELETE），
 * 提供簡潔的呼叫介面。所有請求的基底 URL 及 Proxy 設定皆從
 * {@link PropertyConfig} 讀取，不需在呼叫端重複設定。</p>
 *
 * <p>使用方式範例：</p>
 * <pre>
 * // GET 帶 QueryString
 * Map&lt;String, String&gt; params = Map.of("key1", "value1", "key2", "value2");
 * String result = okHttpClientUtility.get("/items", params);
 *
 * // POST 帶 multipart/form-data（預設）
 * Map&lt;String, String&gt; form = Map.of("title", "Hello", "author", "Bob");
 * String result = okHttpClientUtility.post("/items", form);
 *
 * // POST 帶 application/x-www-form-urlencoded
 * Map&lt;String, String&gt; form = Map.of("key1", "value1", "key2", "value2");
 * String result = okHttpClientUtility.post("/items", form, ContentType.APPLICATION_X_WWW_FORM_URLENCODED);
 *
 * // POST 帶 application/json
 * Map&lt;String, String&gt; form = Map.of("key1", "value1", "key2", "value2");
 * String result = okHttpClientUtility.post("/items", form, ContentType.APPLICATION_JSON);
 *
 * // 任何方法皆可附加自訂 HTTP 標頭
 * Map&lt;String, String&gt; headers = Map.of("Authorization", "Bearer token", "X-Custom", "value");
 * String result = okHttpClientUtility.get("/items", params, headers);
 * String result = okHttpClientUtility.post("/items", form, ContentType.APPLICATION_JSON, headers);
 * </pre>
 *
 * @author  okHttpClientDemo
 * @version 1.0
 * @see PropertyConfig
 */
@Component
public class OkHttpClientUtility {

    /**
     * 應用程式屬性設定，由 Spring 自動注入。
     * 提供 API 基底 URL 與 Proxy 相關設定。
     */
    @Autowired
    private PropertyConfig propertyConfig;

    // =========================================================================
    // 公開 HTTP 方法
    // =========================================================================

    /**
     * 發送 HTTP GET 請求，並以 QueryString 方式帶入參數。
     *
     * <p>範例請求：{@code GET http://localhost:3000/items?key1=value1&key2=value2}</p>
     *
     * <p>範例回應：</p>
     * <pre>
     * {
     *   "method": "GET",
     *   "message": "QueryString 已轉換為 JSON",
     *   "data": { "key1": "value1", "key2": "value2" }
     * }
     * </pre>
     *
     * @param path        API 路徑，例如 {@code /items}（不含 base URL）
     * @param queryParams 要附加到 URL 的 QueryString 參數，可傳入 {@code null} 或空 Map 表示無參數
     * @return 伺服器回應的 body 字串（通常為 JSON）
     * @throws IOException 當網路連線或 I/O 發生錯誤時拋出
     */
    public String get(String path, Map<String, String> queryParams) throws IOException {
        return get(path, queryParams, null);
    }

    /**
     * 發送 HTTP GET 請求，並以 QueryString 方式帶入參數，同時附加自訂 HTTP 標頭。
     *
     * <p>範例請求：{@code GET http://localhost:3000/items?key1=value1&key2=value2}</p>
     *
     * @param path        API 路徑，例如 {@code /items}（不含 base URL）
     * @param queryParams 要附加到 URL 的 QueryString 參數，可傳入 {@code null} 或空 Map 表示無參數
     * @param headers     自訂 HTTP 標頭，例如 {@code {"Authorization": "Bearer token"}}；
     *                    可傳入 {@code null} 表示不附加任何自訂標頭
     * @return 伺服器回應的 body 字串（通常為 JSON）
     * @throws IOException 當網路連線或 I/O 發生錯誤時拋出
     */
    public String get(String path, Map<String, String> queryParams, Map<String, String> headers) throws IOException {
        HttpUrl.Builder urlBuilder = HttpUrl.parse(propertyConfig.getApiUrl() + path).newBuilder();
        if (queryParams != null) {
            for (Map.Entry<String, String> entry : queryParams.entrySet()) {
                urlBuilder.addQueryParameter(entry.getKey(), entry.getValue());
            }
        }

        Request.Builder requestBuilder = new Request.Builder()
                .url(urlBuilder.build())
                .get();
        applyHeaders(requestBuilder, headers);
        return executeRequest(requestBuilder.build());
    }

    /**
     * 發送 HTTP POST 請求，以 multipart/form-data 格式傳送表單資料。
     *
     * <p>範例請求：{@code POST http://localhost:3000/items}，body 含 form-data 欄位</p>
     *
     * <p>範例回應：</p>
     * <pre>
     * {
     *   "method": "POST",
     *   "message": "form-data 已轉換為 JSON",
     *   "data": { "title": "Hello", "author": "Bob" }
     * }
     * </pre>
     *
     * @param path     API 路徑，例如 {@code /items}
     * @param formData 要以 form-data 格式傳送的欄位，key 為欄位名稱，value 為欄位值
     * @return 伺服器回應的 body 字串（通常為 JSON）
     * @throws IOException 當網路連線或 I/O 發生錯誤時拋出
     */
    public String post(String path, Map<String, String> formData) throws IOException {
        return post(path, formData, (ContentType) null, null);
    }

    /**
     * 發送 HTTP POST 請求，依 {@code contentType} 決定傳送格式。
     *
     * <p>支援的 Content-Type：</p>
     * <ul>
     *   <li>{@code multipart/form-data}（預設，當傳入其他值時亦使用此格式）</li>
     *   <li>{@code application/x-www-form-urlencoded}</li>
     *   <li>{@code application/json}（Map 會自動序列化為 JSON 字串）</li>
     * </ul>
     *
     * @param path        API 路徑，例如 {@code /items}
     * @param formData    要傳送的欄位，key 為欄位名稱，value 為欄位值
     * @param contentType 指定 Content-Type，使用 {@link ContentType} 列舉，
     *                    例如 {@code ContentType.APPLICATION_JSON}、
     *                    {@code ContentType.APPLICATION_X_WWW_FORM_URLENCODED} 或 {@code ContentType.MULTIPART_FORM_DATA}
     * @return 伺服器回應的 body 字串（通常為 JSON）
     * @throws IOException 當網路連線或 I/O 發生錯誤時拋出
     */
    public String post(String path, Map<String, String> formData, ContentType contentType) throws IOException {
        return post(path, formData, contentType, null);
    }

    /**
     * 發送 HTTP POST 請求，以 multipart/form-data 格式傳送表單資料，同時附加自訂 HTTP 標頭。
     *
     * @param path     API 路徑，例如 {@code /items}
     * @param formData 要以 form-data 格式傳送的欄位，key 為欄位名稱，value 為欄位值
     * @param headers  自訂 HTTP 標頭；可傳入 {@code null} 表示不附加任何自訂標頭
     * @return 伺服器回應的 body 字串（通常為 JSON）
     * @throws IOException 當網路連線或 I/O 發生錯誤時拋出
     */
    public String post(String path, Map<String, String> formData, Map<String, String> headers) throws IOException {
        return post(path, formData, (ContentType) null, headers);
    }

    /**
     * 發送 HTTP POST 請求，依 {@code contentType} 決定傳送格式，同時附加自訂 HTTP 標頭。
     *
     * <p>支援的 Content-Type：</p>
     * <ul>
     *   <li>{@code multipart/form-data}（預設，當傳入其他值時亦使用此格式）</li>
     *   <li>{@code application/x-www-form-urlencoded}</li>
     *   <li>{@code application/json}（Map 會自動序列化為 JSON 字串）</li>
     * </ul>
     *
     * @param path        API 路徑，例如 {@code /items}
     * @param formData    要傳送的欄位，key 為欄位名稱，value 為欄位值
     * @param contentType 指定 Content-Type，使用 {@link ContentType} 列舉，
     *                    例如 {@code ContentType.APPLICATION_JSON}
     * @param headers     自訂 HTTP 標頭；可傳入 {@code null} 表示不附加任何自訂標頭
     * @return 伺服器回應的 body 字串（通常為 JSON）
     * @throws IOException 當網路連線或 I/O 發生錯誤時拋出
     */
    public String post(String path, Map<String, String> formData, ContentType contentType, Map<String, String> headers) throws IOException {
        RequestBody body = buildBody(formData, contentType);

        Request.Builder requestBuilder = new Request.Builder()
                .url(propertyConfig.getApiUrl() + path)
                .post(body);
        applyHeaders(requestBuilder, headers);
        return executeRequest(requestBuilder.build());
    }

    /**
     * 發送 HTTP PUT 請求，以 multipart/form-data 格式取代指定 ID 的資源。
     *
     * <p>範例請求：{@code PUT http://localhost:3000/items/123}</p>
     *
     * <p>範例回應：</p>
     * <pre>
     * {
     *   "method": "PUT",
     *   "message": "ID 123 的資源已更新",
     *   "id": "123",
     *   "data": { "title": "Hello", "author": "Bob" }
     * }
     * </pre>
     *
     * @param path     API 路徑，例如 {@code /items}
     * @param id       要更新的資源 ID，將附加在路徑後，例如 {@code 123}
     * @param formData 要以 form-data 格式傳送的欄位
     * @return 伺服器回應的 body 字串（通常為 JSON）
     * @throws IOException 當網路連線或 I/O 發生錯誤時拋出
     */
    public String put(String path, String id, Map<String, String> formData) throws IOException {
        return put(path, id, formData, (ContentType) null, null);
    }

    /**
     * 發送 HTTP PUT 請求，依 {@code contentType} 決定傳送格式，取代指定 ID 的資源。
     *
     * <p>支援的 Content-Type：</p>
     * <ul>
     *   <li>{@code multipart/form-data}（預設）</li>
     *   <li>{@code application/x-www-form-urlencoded}</li>
     *   <li>{@code application/json}（Map 會自動序列化為 JSON 字串）</li>
     * </ul>
     *
     * @param path        API 路徑，例如 {@code /items}
     * @param id          要更新的資源 ID
     * @param formData    要傳送的欄位
     * @param contentType 指定 Content-Type，使用 {@link ContentType} 列舉
     * @return 伺服器回應的 body 字串（通常為 JSON）
     * @throws IOException 當網路連線或 I/O 發生錯誤時拋出
     */
    public String put(String path, String id, Map<String, String> formData, ContentType contentType) throws IOException {
        return put(path, id, formData, contentType, null);
    }

    /**
     * 發送 HTTP PUT 請求，以 multipart/form-data 格式取代指定 ID 的資源，同時附加自訂 HTTP 標頭。
     *
     * @param path     API 路徑，例如 {@code /items}
     * @param id       要更新的資源 ID，將附加在路徑後，例如 {@code 123}
     * @param formData 要以 form-data 格式傳送的欄位
     * @param headers  自訂 HTTP 標頭；可傳入 {@code null} 表示不附加任何自訂標頭
     * @return 伺服器回應的 body 字串（通常為 JSON）
     * @throws IOException 當網路連線或 I/O 發生錯誤時拋出
     */
    public String put(String path, String id, Map<String, String> formData, Map<String, String> headers) throws IOException {
        return put(path, id, formData, (ContentType) null, headers);
    }

    /**
     * 發送 HTTP PUT 請求，依 {@code contentType} 決定傳送格式，取代指定 ID 的資源，同時附加自訂 HTTP 標頭。
     *
     * <p>支援的 Content-Type：</p>
     * <ul>
     *   <li>{@code multipart/form-data}（預設）</li>
     *   <li>{@code application/x-www-form-urlencoded}</li>
     *   <li>{@code application/json}（Map 會自動序列化為 JSON 字串）</li>
     * </ul>
     *
     * @param path        API 路徑，例如 {@code /items}
     * @param id          要更新的資源 ID
     * @param formData    要傳送的欄位
     * @param contentType 指定 Content-Type，使用 {@link ContentType} 列舉
     * @param headers     自訂 HTTP 標頭；可傳入 {@code null} 表示不附加任何自訂標頭
     * @return 伺服器回應的 body 字串（通常為 JSON）
     * @throws IOException 當網路連線或 I/O 發生錯誤時拋出
     */
    public String put(String path, String id, Map<String, String> formData, ContentType contentType, Map<String, String> headers) throws IOException {
        RequestBody body = buildBody(formData, contentType);

        Request.Builder requestBuilder = new Request.Builder()
                .url(propertyConfig.getApiUrl() + path + "/" + id)
                .put(body);
        applyHeaders(requestBuilder, headers);
        return executeRequest(requestBuilder.build());
    }

    /**
     * 發送 HTTP PATCH 請求，以 multipart/form-data 格式部分更新指定 ID 的資源。
     *
     * <p>範例請求：{@code PATCH http://localhost:3000/items/123}</p>
     *
     * <p>範例回應：</p>
     * <pre>
     * {
     *   "method": "PATCH",
     *   "message": "ID 123 的資源已部分更新",
     *   "id": "123",
     *   "data": { "title": "Hello", "author": "Bob" }
     * }
     * </pre>
     *
     * @param path     API 路徑，例如 {@code /items}
     * @param id       要部分更新的資源 ID
     * @param formData 要以 form-data 格式傳送的欄位
     * @return 伺服器回應的 body 字串（通常為 JSON）
     * @throws IOException 當網路連線或 I/O 發生錯誤時拋出
     */
    public String patch(String path, String id, Map<String, String> formData) throws IOException {
        return patch(path, id, formData, (ContentType) null, null);
    }

    /**
     * 發送 HTTP PATCH 請求，依 {@code contentType} 決定傳送格式，部分更新指定 ID 的資源。
     *
     * <p>支援的 Content-Type：</p>
     * <ul>
     *   <li>{@code multipart/form-data}（預設）</li>
     *   <li>{@code application/x-www-form-urlencoded}</li>
     *   <li>{@code application/json}（Map 會自動序列化為 JSON 字串）</li>
     * </ul>
     *
     * @param path        API 路徑，例如 {@code /items}
     * @param id          要部分更新的資源 ID
     * @param formData    要傳送的欄位
     * @param contentType 指定 Content-Type，使用 {@link ContentType} 列舉
     * @return 伺服器回應的 body 字串（通常為 JSON）
     * @throws IOException 當網路連線或 I/O 發生錯誤時拋出
     */
    public String patch(String path, String id, Map<String, String> formData, ContentType contentType) throws IOException {
        return patch(path, id, formData, contentType, null);
    }

    /**
     * 發送 HTTP PATCH 請求，以 multipart/form-data 格式部分更新指定 ID 的資源，同時附加自訂 HTTP 標頭。
     *
     * @param path     API 路徑，例如 {@code /items}
     * @param id       要部分更新的資源 ID
     * @param formData 要以 form-data 格式傳送的欄位
     * @param headers  自訂 HTTP 標頭；可傳入 {@code null} 表示不附加任何自訂標頭
     * @return 伺服器回應的 body 字串（通常為 JSON）
     * @throws IOException 當網路連線或 I/O 發生錯誤時拋出
     */
    public String patch(String path, String id, Map<String, String> formData, Map<String, String> headers) throws IOException {
        return patch(path, id, formData, (ContentType) null, headers);
    }

    /**
     * 發送 HTTP PATCH 請求，依 {@code contentType} 決定傳送格式，部分更新指定 ID 的資源，同時附加自訂 HTTP 標頭。
     *
     * <p>支援的 Content-Type：</p>
     * <ul>
     *   <li>{@code multipart/form-data}（預設）</li>
     *   <li>{@code application/x-www-form-urlencoded}</li>
     *   <li>{@code application/json}（Map 會自動序列化為 JSON 字串）</li>
     * </ul>
     *
     * @param path        API 路徑，例如 {@code /items}
     * @param id          要部分更新的資源 ID
     * @param formData    要傳送的欄位
     * @param contentType 指定 Content-Type，使用 {@link ContentType} 列舉
     * @param headers     自訂 HTTP 標頭；可傳入 {@code null} 表示不附加任何自訂標頭
     * @return 伺服器回應的 body 字串（通常為 JSON）
     * @throws IOException 當網路連線或 I/O 發生錯誤時拋出
     */
    public String patch(String path, String id, Map<String, String> formData, ContentType contentType, Map<String, String> headers) throws IOException {
        RequestBody body = buildBody(formData, contentType);

        Request.Builder requestBuilder = new Request.Builder()
                .url(propertyConfig.getApiUrl() + path + "/" + id)
                .patch(body);
        applyHeaders(requestBuilder, headers);
        return executeRequest(requestBuilder.build());
    }

    /**
     * 發送 HTTP DELETE 請求，刪除指定 ID 的資源。
     *
     * <p>範例請求：{@code DELETE http://localhost:3000/items/123}</p>
     *
     * <p>範例回應：</p>
     * <pre>
     * {
     *   "method": "DELETE",
     *   "message": "ID 123 的資源已刪除",
     *   "id": "123",
     *   "query": {}
     * }
     * </pre>
     *
     * @param path API 路徑，例如 {@code /items}
     * @param id   要刪除的資源 ID
     * @return 伺服器回應的 body 字串（通常為 JSON）
     * @throws IOException 當網路連線或 I/O 發生錯誤時拋出
     */
    public String delete(String path, String id) throws IOException {
        return delete(path, id, null, null, null);
    }

    /**
     * 發送 HTTP DELETE 請求，以 multipart/form-data 格式帶入 body，刪除指定 ID 的資源。
     *
     * @param path     API 路徑，例如 {@code /items}
     * @param id       要刪除的資源 ID
     * @param formData 要以 form-data 格式傳送的欄位
     * @return 伺服器回應的 body 字串（通常為 JSON）
     * @throws IOException 當網路連線或 I/O 發生錯誤時拋出
     */
    public String delete(String path, String id, Map<String, String> formData) throws IOException {
        return delete(path, id, formData, null, null);
    }

    /**
     * 發送 HTTP DELETE 請求，依 {@code contentType} 決定 body 格式，刪除指定 ID 的資源。
     *
     * <p>支援的 Content-Type：</p>
     * <ul>
     *   <li>{@code multipart/form-data}（預設）</li>
     *   <li>{@code application/x-www-form-urlencoded}</li>
     *   <li>{@code application/json}（Map 會自動序列化為 JSON 字串）</li>
     * </ul>
     *
     * <p>範例回應（application/json）：</p>
     * <pre>
     * {
     *   "method": "DELETE",
     *   "contentType": "application/json",
     *   "message": "ID 123 的資源已刪除",
     *   "id": "123",
     *   "data": { "key1": "value1", "key2": "value2" }
     * }
     * </pre>
     *
     * @param path        API 路徑，例如 {@code /items}
     * @param id          要刪除的資源 ID
     * @param formData    要傳送的欄位
     * @param contentType 指定 Content-Type，使用 {@link ContentType} 列舉
     * @return 伺服器回應的 body 字串（通常為 JSON）
     * @throws IOException 當網路連線或 I/O 發生錯誤時拋出
     */
    public String delete(String path, String id, Map<String, String> formData, ContentType contentType) throws IOException {
        return delete(path, id, formData, contentType, null);
    }

    /**
     * 發送 HTTP DELETE 請求，以 multipart/form-data 格式帶入 body，刪除指定 ID 的資源，同時附加自訂 HTTP 標頭。
     *
     * <p>若需不帶 body 但附加標頭，可傳入 {@code null} 給 {@code formData}，
     * 例如 {@code delete("/items", "123", null, headers)}。</p>
     *
     * @param path     API 路徑，例如 {@code /items}
     * @param id       要刪除的資源 ID
     * @param formData 要以 form-data 格式傳送的欄位；傳入 {@code null} 表示空 body
     * @param headers  自訂 HTTP 標頭；可傳入 {@code null} 表示不附加任何自訂標頭
     * @return 伺服器回應的 body 字串（通常為 JSON）
     * @throws IOException 當網路連線或 I/O 發生錯誤時拋出
     */
    public String delete(String path, String id, Map<String, String> formData, Map<String, String> headers) throws IOException {
        return delete(path, id, formData, null, headers);
    }

    /**
     * 發送 HTTP DELETE 請求，依 {@code contentType} 決定 body 格式，刪除指定 ID 的資源，同時附加自訂 HTTP 標頭。
     *
     * <p>支援的 Content-Type：</p>
     * <ul>
     *   <li>{@code multipart/form-data}（預設）</li>
     *   <li>{@code application/x-www-form-urlencoded}</li>
     *   <li>{@code application/json}（Map 會自動序列化為 JSON 字串）</li>
     * </ul>
     *
     * @param path        API 路徑，例如 {@code /items}
     * @param id          要刪除的資源 ID
     * @param formData    要傳送的欄位；傳入 {@code null} 表示空 body
     * @param contentType 指定 Content-Type，使用 {@link ContentType} 列舉
     * @param headers     自訂 HTTP 標頭；可傳入 {@code null} 表示不附加任何自訂標頭
     * @return 伺服器回應的 body 字串（通常為 JSON）
     * @throws IOException 當網路連線或 I/O 發生錯誤時拋出
     */
    public String delete(String path, String id, Map<String, String> formData, ContentType contentType, Map<String, String> headers) throws IOException {
        // 若未提供 formData，則建立空的 body；否則依 contentType 建構
        // 注意：OkHttp5 不允許建立空的 MultipartBody，改用空的 application/octet-stream body
        RequestBody body = formData != null
                ? buildBody(formData, contentType)
                : RequestBody.create(new byte[0], MediaType.parse("application/octet-stream"));

        Request.Builder requestBuilder = new Request.Builder()
                .url(propertyConfig.getApiUrl() + path + "/" + id)
                .delete(body);
        applyHeaders(requestBuilder, headers);
        return executeRequest(requestBuilder.build());
    }

    // =========================================================================
    // 私有輔助方法
    // =========================================================================

    /**
     * 將自訂 HTTP 標頭逐一加入 {@link Request.Builder}。
     *
     * <p>若 {@code headers} 為 {@code null}，則不做任何處理。</p>
     *
     * @param requestBuilder 要加入標頭的 {@link Request.Builder}
     * @param headers        自訂 HTTP 標頭 Map，key 為標頭名稱，value 為標頭值；
     *                       傳入 {@code null} 時略過不處理
     */
    private void applyHeaders(Request.Builder requestBuilder, Map<String, String> headers) {
        if (headers == null) {
            return;
        }
        for (Map.Entry<String, String> entry : headers.entrySet()) {
            requestBuilder.addHeader(entry.getKey(), entry.getValue());
        }
    }

    /**
     * 建立 OkHttpClient 實例，並根據 {@link PropertyConfig} 的設定決定是否啟用 Proxy。
     *
     * <p>逾時設定：</p>
     * <ul>
     *   <li>連線逾時（connectTimeout）：30 秒</li>
     *   <li>讀取逾時（readTimeout）：60 秒</li>
     *   <li>寫入逾時（writeTimeout）：60 秒</li>
     * </ul>
     *
     * <p>若 {@code api.useProxy=true}，則所有請求會透過
     * {@code api.proxyHost:api.port} 所指定的 HTTP Proxy 伺服器轉發。</p>
     *
     * @return 已設定好的 {@link OkHttpClient} 實例
     */
    private OkHttpClient buildClient() {
        OkHttpClient.Builder builder = new OkHttpClient.Builder()
                .connectTimeout(30, TimeUnit.SECONDS)   // 等待伺服器建立連線的最長時間
                .readTimeout(60, TimeUnit.SECONDS)      // 等待伺服器回應資料的最長時間
                .writeTimeout(60, TimeUnit.SECONDS);    // 傳送請求資料的最長時間

        // 若設定啟用 Proxy，則加入 Proxy 設定
        if (propertyConfig.isUseProxy()) {
            builder.proxy(new Proxy(
                    Proxy.Type.HTTP,
                    new InetSocketAddress(propertyConfig.getProxyHost(), propertyConfig.getProxyPort())
            ));
        }

        return builder.build();
    }

    /**
     * 依據 {@code contentType} 將 {@code Map} 轉換為對應的 {@link RequestBody}。
     *
     * <ul>
     *   <li>{@link ContentType#APPLICATION_JSON} → JSON 字串 body</li>
     *   <li>{@link ContentType#APPLICATION_X_WWW_FORM_URLENCODED} → URL 編碼 body</li>
     *   <li>{@link ContentType#MULTIPART_FORM_DATA}（含 {@code null}）→ multipart/form-data body</li>
     * </ul>
     *
     * @param formData    表單欄位 Map
     * @param contentType 指定的 Content-Type 列舉值
     * @return 對應的 {@link RequestBody}
     * @throws IOException 當 JSON 序列化失敗時拋出
     */
    private RequestBody buildBody(Map<String, String> formData, ContentType contentType) throws IOException {
        if (contentType == null) {
            return buildFormBody(formData);
        }
        return switch (contentType) {
            case APPLICATION_JSON -> buildJsonBody(formData);
            case APPLICATION_X_WWW_FORM_URLENCODED -> buildUrlEncodedBody(formData);
            default -> buildFormBody(formData);
        };
    }

    /**
     * 將 {@code Map} 格式的欄位序列化為 JSON 字串，並組合成 OkHttp {@link RequestBody}（application/json）。
     *
     * <p>例如 {@code {"key1": "value1", "key2": "value2"}} 會被序列化為
     * {@code {"key1":"value1","key2":"value2"}}。</p>
     *
     * @param data 欄位 Map，key 為欄位名稱，value 為欄位值；
     *             傳入 {@code null} 時以空物件 {@code {}} 替代
     * @return 組合完成的 {@link RequestBody}，Content-Type 為 {@code application/json}
     * @throws IOException 當 JSON 序列化失敗時拋出
     */
    private RequestBody buildJsonBody(Map<String, String> data) throws IOException {
        MediaType mediaType = MediaType.parse("application/json");
        ObjectMapper mapper = new ObjectMapper();
        String json = mapper.writeValueAsString(data != null ? data : Map.of());
        return RequestBody.create(json, mediaType);
    }

    /**
     * 將 {@code Map} 格式的表單欄位組合成 OkHttp {@link RequestBody}（multipart/form-data）。
     *
     * <p>multipart/form-data 是 HTML 表單最常用的編碼格式，
     * 可同時傳送多個文字欄位（甚至檔案）。</p>
     *
     * @param formData 表單欄位 Map，key 為欄位名稱，value 為欄位值；
     *                 傳入 {@code null} 或空 Map 時回傳空 body
     * @return 組合完成的 {@link RequestBody}
     */
    private RequestBody buildFormBody(Map<String, String> formData) {
        MultipartBody.Builder bodyBuilder = new MultipartBody.Builder()
                .setType(MultipartBody.FORM); // 指定編碼型別為 multipart/form-data

        if (formData != null) {
            // 逐一將每個 key=value 加入 form-data 欄位
            for (Map.Entry<String, String> entry : formData.entrySet()) {
                bodyBuilder.addFormDataPart(entry.getKey(), entry.getValue());
            }
        }

        return bodyBuilder.build();
    }

    /**
     * 將 {@code Map} 格式的表單欄位組合成 OkHttp {@link RequestBody}（application/x-www-form-urlencoded）。
     *
     * <p>x-www-form-urlencoded 是 HTML 表單預設的編碼格式，
     * 資料以 {@code key=value&key2=value2} 的形式放在 request body 中。</p>
     *
     * <p>特殊字元（如空格、中文）會自動進行 URL 百分比編碼（Percent-encoding），
     * 例如空格會編碼成 {@code +}，中文字「你好」會編碼成 {@code %E4%BD%A0%E5%A5%BD}。</p>
     *
     * @param formData 表單欄位 Map，key 為欄位名稱，value 為欄位值；
     *                 傳入 {@code null} 或空 Map 時回傳空 body
     * @return 組合完成的 {@link RequestBody}，Content-Type 為 {@code application/x-www-form-urlencoded}
     */
    private RequestBody buildUrlEncodedBody(Map<String, String> formData) {
        MediaType mediaType = MediaType.parse("application/x-www-form-urlencoded");
        StringBuilder sb = new StringBuilder();

        if (formData != null) {
            for (Map.Entry<String, String> entry : formData.entrySet()) {
                if (sb.length() > 0) {
                    sb.append("&"); // 多個參數之間用 & 分隔
                }
                // 對 key 和 value 進行 URL 百分比編碼，確保特殊字元不破壞格式
                sb.append(URLEncoder.encode(entry.getKey(), StandardCharsets.UTF_8));
                sb.append("=");
                sb.append(URLEncoder.encode(entry.getValue(), StandardCharsets.UTF_8));
            }
        }

        return RequestBody.create(sb.toString(), mediaType);
    }

    /**
     * 執行 HTTP 請求並回傳回應的 body 字串。
     *
     * <p>使用 try-with-resources 確保 {@link Response} 物件在使用完畢後自動關閉，
     * 避免連線資源洩漏。</p>
     *
     * @param request 已組合完成的 {@link Request} 物件
     * @return 伺服器回應的 body 字串；若 body 為空則回傳空字串 {@code ""}
     * @throws IOException 當網路連線或 I/O 發生錯誤時拋出
     */
    private String executeRequest(Request request) throws IOException {
        OkHttpClient client = buildClient();

        // try-with-resources：Response 實作了 Closeable，離開 try 區塊後會自動關閉
        try (Response response = client.newCall(request).execute()) {
            return response.body() != null ? response.body().string() : "";
        }
    }
}

