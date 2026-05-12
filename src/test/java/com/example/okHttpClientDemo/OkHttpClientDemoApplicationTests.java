package com.example.okHttpClientDemo;

import com.example.okHttpClientDemo.utilities.ContentType;
import com.example.okHttpClientDemo.utilities.OkHttpClientUtility;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * {@link OkHttpClientDemoApplication} 整合測試類別。
 *
 * <p>使用 {@code @SpringBootTest} 啟動完整的 Spring 應用程式環境，
 * 透過 {@link OkHttpClientUtility} 對 {@code http://localhost:3000} 執行
 * 五種 HTTP 方法（GET、POST、PUT、PATCH、DELETE）的整合測試。</p>
 *
 * <p><b>注意：</b>執行這些測試前，請先確認 {@code http://localhost:3000} 的
 * 測試伺服器已正常啟動。</p>
 *
 * @author  okHttpClientDemo
 * @version 1.0
 */
@SpringBootTest
class OkHttpClientDemoApplicationTests {

	/**
	 * OkHttp 工具類別，由 Spring 自動注入。
	 * 提供 GET、POST、PUT、PATCH、DELETE 五種 HTTP 方法的封裝。
	 */
	@Autowired
	private OkHttpClientUtility okHttpClientUtility;

	/**
	 * 驗證 Spring ApplicationContext 是否能正常載入。
	 *
	 * <p>這是最基本的啟動測試，若 Bean 設定有誤或屬性注入失敗，此測試會報錯。</p>
	 */
	@Test
	void contextLoads() {
		// 若 ApplicationContext 無法啟動，此方法不會被執行到
	}

	/**
	 * 測試 HTTP GET 請求，並帶入 QueryString 參數。
	 *
	 * <p>對 {@code GET /items?key1=value1&key2=value2} 發出請求，
	 * 驗證伺服器回應不為 {@code null}，並印出回應內容供人工確認。</p>
	 *
	 * <p>預期回應格式：</p>
	 * <pre>
	 * {
	 *   "method": "GET",
	 *   "message": "QueryString 已轉換為 JSON",
	 *   "data": { "key1": "value1", "key2": "value2" }
	 * }
	 * </pre>
	 *
	 * @throws IOException 若網路連線發生問題時拋出
	 */
	@Test
	void testGet() throws IOException {
		// 準備 QueryString 參數
		Map<String, String> queryParams = new LinkedHashMap<>();
		queryParams.put("key1", "value1");
		queryParams.put("key2", "value2");

		String response = okHttpClientUtility.get("/items", queryParams);

		System.out.println("=== GET Response ===");
		System.out.println(response);

		// 驗證回應不為 null
		assertNotNull(response);
	}

	/**
	 * 測試 HTTP POST 請求，以 form-data 傳送資料。
	 *
	 * <p>對 {@code POST /items} 發出請求，body 帶有 {@code title=Hello} 與 {@code author=Bob}，
	 * 驗證伺服器回應不為 {@code null}。</p>
	 *
	 * <p>預期回應格式：</p>
	 * <pre>
	 * {
	 *   "method": "POST",
	 *   "message": "form-data 已轉換為 JSON",
	 *   "data": { "title": "Hello", "author": "Bob" }
	 * }
	 * </pre>
	 *
	 * @throws IOException 若網路連線發生問題時拋出
	 */
	@Test
	void testPost() throws IOException {
		// 準備 form-data 欄位
		Map<String, String> formData = new LinkedHashMap<>();
		formData.put("title", "Hello");
		formData.put("author", "Bob");

		String response = okHttpClientUtility.post("/items", formData);

		System.out.println("=== POST Response ===");
		System.out.println(response);

		assertNotNull(response);
	}

	/**
	 * 測試 HTTP PUT 請求，以 form-data 取代指定 ID 的資源。
	 *
	 * <p>對 {@code PUT /items/123} 發出請求，驗證伺服器回應不為 {@code null}。</p>
	 *
	 * <p>預期回應格式：</p>
	 * <pre>
	 * {
	 *   "method": "PUT",
	 *   "message": "ID 123 的資源已更新",
	 *   "id": "123",
	 *   "data": { "title": "Hello", "author": "Bob" }
	 * }
	 * </pre>
	 *
	 * @throws IOException 若網路連線發生問題時拋出
	 */
	@Test
	void testPut() throws IOException {
		Map<String, String> formData = new LinkedHashMap<>();
		formData.put("title", "Hello");
		formData.put("author", "Bob");

		String response = okHttpClientUtility.put("/items", "123", formData);

		System.out.println("=== PUT Response ===");
		System.out.println(response);

		assertNotNull(response);
	}

	/**
	 * 測試 HTTP PATCH 請求，以 form-data 部分更新指定 ID 的資源。
	 *
	 * <p>對 {@code PATCH /items/123} 發出請求，驗證伺服器回應不為 {@code null}。</p>
	 *
	 * <p>預期回應格式：</p>
	 * <pre>
	 * {
	 *   "method": "PATCH",
	 *   "message": "ID 123 的資源已部分更新",
	 *   "id": "123",
	 *   "data": { "title": "Hello", "author": "Bob" }
	 * }
	 * </pre>
	 *
	 * @throws IOException 若網路連線發生問題時拋出
	 */
	@Test
	void testPatch() throws IOException {
		Map<String, String> formData = new LinkedHashMap<>();
		formData.put("title", "Hello");
		formData.put("author", "Bob");

		String response = okHttpClientUtility.patch("/items", "123", formData);

		System.out.println("=== PATCH Response ===");
		System.out.println(response);

		assertNotNull(response);
	}

	/**
	 * 測試 HTTP DELETE 請求，刪除指定 ID 的資源。
	 *
	 * <p>對 {@code DELETE /items/123} 發出請求，驗證伺服器回應不為 {@code null}。</p>
	 *
	 * <p>預期回應格式：</p>
	 * <pre>
	 * {
	 *   "method": "DELETE",
	 *   "message": "ID 123 的資源已刪除",
	 *   "id": "123",
	 *   "query": {}
	 * }
	 * </pre>
	 *
	 * @throws IOException 若網路連線發生問題時拋出
	 */
	@Test
	void testDelete() throws IOException {
		String response = okHttpClientUtility.delete("/items", "123");

		System.out.println("=== DELETE Response ===");
		System.out.println(response);

		assertNotNull(response);
	}

	/**
	 * 測試 HTTP GET 請求，同時帶入 QueryString 參數與自訂 HTTP 標頭。
	 *
	 * <p>對 {@code GET /items?key1=value1} 發出請求，並附加 {@code X-Custom-Header} 與
	 * {@code Authorization} 標頭，驗證伺服器回應不為 {@code null}。</p>
	 *
	 * @throws IOException 若網路連線發生問題時拋出
	 */
	@Test
	void testGetWithHeaders() throws IOException {
		Map<String, String> queryParams = new LinkedHashMap<>();
		queryParams.put("key1", "value1");

		Map<String, String> headers = new LinkedHashMap<>();
		headers.put("X-Custom-Header", "test-value");
		headers.put("Authorization", "Bearer test-token");

		String response = okHttpClientUtility.get("/items", queryParams, headers);

		System.out.println("=== GET with Headers Response ===");
		System.out.println(response);

		assertNotNull(response);
	}

	/**
	 * 測試 HTTP POST 請求，以 {@code application/json} 格式傳送資料，同時附加自訂 HTTP 標頭。
	 *
	 * @throws IOException 若網路連線發生問題時拋出
	 */
	@Test
	void testPostJsonWithHeaders() throws IOException {
		Map<String, String> formData = new LinkedHashMap<>();
		formData.put("key1", "value1");
		formData.put("key2", "value2");

		Map<String, String> headers = new LinkedHashMap<>();
		headers.put("Authorization", "Bearer test-token");

		String response = okHttpClientUtility.post("/items", formData, ContentType.APPLICATION_JSON, headers);

		System.out.println("=== POST (application/json) with Headers Response ===");
		System.out.println(response);

		assertNotNull(response);
	}

	// =========================================================================
	// application/x-www-form-urlencoded 測試
	// =========================================================================

	/**
	 * 測試 HTTP POST 請求，以 {@code application/x-www-form-urlencoded} 格式傳送表單資料。
	 *
	 * <p>對 {@code POST /items} 發出請求，body 為 {@code key1=value1&key2=value2}，
	 * 驗證伺服器回應不為 {@code null}。</p>
	 *
	 * <p>預期回應格式：</p>
	 * <pre>
	 * {
	 *   "method": "POST",
	 *   "contentType": "application/x-www-form-urlencoded",
	 *   "message": "x-www-form-urlencoded 已轉換為 JSON",
	 *   "data": { "key1": "value1", "key2": "value2" }
	 * }
	 * </pre>
	 *
	 * @throws IOException 若網路連線發生問題時拋出
	 */
	@Test
	void testPostUrlEncoded() throws IOException {
		Map<String, String> formData = new LinkedHashMap<>();
		formData.put("key1", "value1");
		formData.put("key2", "value2");

		String response = okHttpClientUtility.post("/items", formData, ContentType.APPLICATION_X_WWW_FORM_URLENCODED);

		System.out.println("=== POST (x-www-form-urlencoded) Response ===");
		System.out.println(response);

		assertNotNull(response);
	}

	/**
	 * 測試 HTTP PUT 請求，以 {@code application/x-www-form-urlencoded} 格式取代指定 ID 的資源。
	 *
	 * <p>對 {@code PUT /items/123} 發出請求，body 為 {@code key1=value1&key2=value2}，
	 * 驗證伺服器回應不為 {@code null}。</p>
	 *
	 * <p>預期回應格式：</p>
	 * <pre>
	 * {
	 *   "method": "PUT",
	 *   "contentType": "application/x-www-form-urlencoded",
	 *   "message": "ID 123 的資源已更新",
	 *   "id": "123",
	 *   "data": { "key1": "value1", "key2": "value2" }
	 * }
	 * </pre>
	 *
	 * @throws IOException 若網路連線發生問題時拋出
	 */
	@Test
	void testPutUrlEncoded() throws IOException {
		Map<String, String> formData = new LinkedHashMap<>();
		formData.put("key1", "value1");
		formData.put("key2", "value2");

		String response = okHttpClientUtility.put("/items", "123", formData, ContentType.APPLICATION_X_WWW_FORM_URLENCODED);

		System.out.println("=== PUT (x-www-form-urlencoded) Response ===");
		System.out.println(response);

		assertNotNull(response);
	}

	/**
	 * 測試 HTTP PATCH 請求，以 {@code application/x-www-form-urlencoded} 格式部分更新指定 ID 的資源。
	 *
	 * <p>對 {@code PATCH /items/123} 發出請求，body 為 {@code key1=value1&key2=value2}，
	 * 驗證伺服器回應不為 {@code null}。</p>
	 *
	 * <p>預期回應格式：</p>
	 * <pre>
	 * {
	 *   "method": "PATCH",
	 *   "contentType": "application/x-www-form-urlencoded",
	 *   "message": "ID 123 的資源已部分更新",
	 *   "id": "123",
	 *   "data": { "key1": "value1", "key2": "value2" }
	 * }
	 * </pre>
	 *
	 * @throws IOException 若網路連線發生問題時拋出
	 */
	@Test
	void testPatchUrlEncoded() throws IOException {
		Map<String, String> formData = new LinkedHashMap<>();
		formData.put("key1", "value1");
		formData.put("key2", "value2");

		String response = okHttpClientUtility.patch("/items", "123", formData, ContentType.APPLICATION_X_WWW_FORM_URLENCODED);

		System.out.println("=== PATCH (x-www-form-urlencoded) Response ===");
		System.out.println(response);

		assertNotNull(response);
	}

	// =========================================================================
	// application/json 測試
	// =========================================================================

	/**
	 * 測試 HTTP POST 請求，以 {@code application/json} 格式傳送資料。
	 *
	 * <p>對 {@code POST /items} 發出請求，body 為 JSON 物件，
	 * 驗證伺服器回應不為 {@code null}。</p>
	 *
	 * <p>預期回應格式：</p>
	 * <pre>
	 * {
	 *   "method": "POST",
	 *   "contentType": "application/json",
	 *   "message": "JSON body 已接收並回傳",
	 *   "data": { "key1": "value1", "key2": "value2" }
	 * }
	 * </pre>
	 *
	 * @throws IOException 若網路連線發生問題時拋出
	 */
	@Test
	void testPostJson() throws IOException {
		Map<String, String> formData = new LinkedHashMap<>();
		formData.put("key1", "value1");
		formData.put("key2", "value2");

		String response = okHttpClientUtility.post("/items", formData, ContentType.APPLICATION_JSON);

		System.out.println("=== POST (application/json) Response ===");
		System.out.println(response);

		assertNotNull(response);
	}

	/**
	 * 測試 HTTP PUT 請求，以 {@code application/json} 格式取代指定 ID 的資源。
	 *
	 * <p>對 {@code PUT /items/123} 發出請求，body 為 JSON 物件，
	 * 驗證伺服器回應不為 {@code null}。</p>
	 *
	 * <p>預期回應格式：</p>
	 * <pre>
	 * {
	 *   "method": "PUT",
	 *   "contentType": "application/json",
	 *   "message": "ID 123 的資源已更新",
	 *   "id": "123",
	 *   "data": { "key1": "value1", "key2": "value2" }
	 * }
	 * </pre>
	 *
	 * @throws IOException 若網路連線發生問題時拋出
	 */
	@Test
	void testPutJson() throws IOException {
		Map<String, String> formData = new LinkedHashMap<>();
		formData.put("key1", "value1");
		formData.put("key2", "value2");

		String response = okHttpClientUtility.put("/items", "123", formData, ContentType.APPLICATION_JSON);

		System.out.println("=== PUT (application/json) Response ===");
		System.out.println(response);

		assertNotNull(response);
	}

	/**
	 * 測試 HTTP PATCH 請求，以 {@code application/json} 格式部分更新指定 ID 的資源。
	 *
	 * <p>對 {@code PATCH /items/123} 發出請求，body 為 JSON 物件，
	 * 驗證伺服器回應不為 {@code null}。</p>
	 *
	 * <p>預期回應格式：</p>
	 * <pre>
	 * {
	 *   "method": "PATCH",
	 *   "contentType": "application/json",
	 *   "message": "ID 123 的資源已部分更新",
	 *   "id": "123",
	 *   "data": { "key1": "value1", "key2": "value2" }
	 * }
	 * </pre>
	 *
	 * @throws IOException 若網路連線發生問題時拋出
	 */
	@Test
	void testPatchJson() throws IOException {
		Map<String, String> formData = new LinkedHashMap<>();
		formData.put("key1", "value1");
		formData.put("key2", "value2");

		String response = okHttpClientUtility.patch("/items", "123", formData, ContentType.APPLICATION_JSON);

		System.out.println("=== PATCH (application/json) Response ===");
		System.out.println(response);

		assertNotNull(response);
	}

	/**
	 * 測試 HTTP DELETE 請求，以 {@code application/json} 格式帶入 body，刪除指定 ID 的資源。
	 *
	 * <p>對 {@code DELETE /items/123} 發出請求，body 為 JSON 物件，
	 * 驗證伺服器回應不為 {@code null}。</p>
	 *
	 * <p>預期回應格式：</p>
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
	 * @throws IOException 若網路連線發生問題時拋出
	 */
	@Test
	void testDeleteJson() throws IOException {
		Map<String, String> formData = new LinkedHashMap<>();
		formData.put("key1", "value1");
		formData.put("key2", "value2");

		String response = okHttpClientUtility.delete("/items", "123", formData, ContentType.APPLICATION_JSON);

		System.out.println("=== DELETE (application/json) Response ===");
		System.out.println(response);

		assertNotNull(response);
	}
}

