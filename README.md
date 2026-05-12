# OkHttp 5 HTTP Client 範例

> 以 **Spring Boot 4 / Java 17** 封裝 OkHttp 5 的 HTTP 用戶端工具類別，提供簡潔、統一的 REST API 呼叫介面，適合作為整合其他服務的起點或學習參考。

---

## 📋 目錄

- [簡介](#簡介)
- [功能列表](#功能列表)
- [技術架構](#技術架構)
- [快速上手](#快速上手)
- [設定說明](#設定說明)
- [使用範例](#使用範例)
- [執行測試](#執行測試)
- [Demo](#demo)
- [貢獻指南](#貢獻指南)

---

## 簡介

本專案示範如何將 [OkHttp 5](https://square.github.io/okhttp/) 整合進 Spring Boot 應用程式，並將常用的 HTTP 操作封裝為可重用的 `OkHttpClientUtility` 元件。

**適合以下情境：**

- 📦 需要在 Spring 專案中呼叫外部 REST API
- 🔌 想將 OkHttp 5 的建立、設定與執行流程集中管理
- 🚧 需要透過 HTTP Proxy 存取外部服務
- 📚 正在學習如何整合 OkHttp 5 的初學者

---

## 功能列表

| 功能 | 說明 |
|------|------|
| ✅ **五種 HTTP 方法** | 支援 `GET`、`POST`、`PUT`、`PATCH`、`DELETE` |
| ✅ **三種 Content-Type** | `multipart/form-data`（預設）、`application/json`、`application/x-www-form-urlencoded` |
| ✅ **自訂 HTTP 標頭** | 任何方法皆可附加自訂 Header（如 `Authorization`） |
| ✅ **Proxy 支援** | 透過 `application.properties` 一鍵切換 HTTP Proxy |
| ✅ **集中化設定** | Base URL 與 Proxy 設定統一由 `PropertyConfig` 管理 |
| ✅ **型別安全的 Content-Type** | 使用 `ContentType` 列舉取代易出錯的字串常數 |
| ✅ **WAR / 獨立執行雙模式** | 可部署至外部 Tomcat，也可獨立執行 |

---

## 技術架構

### 技術棧

| 技術 | 版本 | 用途 |
|------|------|------|
| Java | 17 | 開發語言 |
| Spring Boot | 4.0.6 | 應用程式框架 |
| OkHttp | 5.3.2 | HTTP 用戶端 |
| Jackson Databind | 2.21.3 | JSON 序列化 |
| Maven | 3.x | 建置工具 |

### 專案結構

```
src/main/java/com/example/okHttpClientDemo/
├── OkHttpClientDemoApplication.java   # Spring Boot 啟動入口
├── ServletInitializer.java            # WAR 部署掛鉤
├── config/
│   └── PropertyConfig.java            # 讀取 application.properties 設定
└── utilities/
    ├── OkHttpClientUtility.java        # 核心 HTTP 用戶端封裝（@Component）
    └── ContentType.java               # Content-Type 列舉
```

### 請求流程

```
呼叫方（測試 / 其他 Bean）
    │
    ▼
OkHttpClientUtility          ← Spring @Component，注入至任何 Bean
    │
    ├── PropertyConfig       ← 解析 Base URL 與 Proxy 設定
    ├── buildBody()          ← 依 ContentType 建立 RequestBody
    │     ├── multipart/form-data        → MultipartBody
    │     ├── application/json          → Jackson ObjectMapper
    │     └── x-www-form-urlencoded     → URLEncoder
    └── buildClient()        ← 每次請求獨立建立 OkHttpClient（含 Proxy 判斷）
```

---

## 快速上手

### 前置需求

- JDK 17 或以上
- Maven 3.8+（或直接使用專案內附的 `mvnw`）

### 1. 取得專案

```bash
git clone <repository-url>
cd okHttpClientDemo
```

### 2. 設定 Base URL

編輯 `src/main/resources/application.properties`：

```properties
api.url=http://localhost:3000
api.useProxy=false
api.proxyHost=
api.port=8080
```

> 將 `api.url` 替換為你要呼叫的目標 API 位址。

### 3. 建置專案

```bash
# 建置並跳過測試（建議第一次先這樣做）
./mvnw clean package -DskipTests
```

### 4. 啟動應用程式（獨立模式）

```bash
./mvnw spring-boot:run
```

---

## 設定說明

所有設定集中於 `src/main/resources/application.properties`：

| 屬性鍵 | 說明 | 範例值 |
|--------|------|--------|
| `api.url` | 目標 API 的 Base URL | `http://localhost:3000` |
| `api.useProxy` | 是否啟用 HTTP Proxy | `false` |
| `api.proxyHost` | Proxy 伺服器主機名稱或 IP | `proxy.example.com` |
| `api.port` | Proxy 伺服器連接埠 | `8080` |

> 💡 **Proxy 啟用方式：** 將 `api.useProxy` 改為 `true`，並填入 `api.proxyHost` 與 `api.port` 即可，無需修改任何程式碼。

---

## 使用範例

在任何 Spring Bean 中注入 `OkHttpClientUtility` 即可使用：

```java
@Autowired
private OkHttpClientUtility okHttpClientUtility;
```

### GET — 帶 QueryString 參數

```java
Map<String, String> params = new LinkedHashMap<>();
params.put("key1", "value1");
params.put("key2", "value2");

// 發送 GET /items?key1=value1&key2=value2
String response = okHttpClientUtility.get("/items", params);
```

### POST — 預設 `multipart/form-data`

```java
Map<String, String> form = new LinkedHashMap<>();
form.put("title", "Hello");
form.put("author", "Bob");

// 發送 POST /items
String response = okHttpClientUtility.post("/items", form);
```

### POST — 指定 `application/json`

```java
Map<String, String> body = new LinkedHashMap<>();
body.put("key1", "value1");
body.put("key2", "value2");

// 發送 POST /items，body 為 JSON
String response = okHttpClientUtility.post("/items", body, ContentType.APPLICATION_JSON);
```

### POST — 指定 `application/x-www-form-urlencoded`

```java
String response = okHttpClientUtility.post(
    "/items", body, ContentType.APPLICATION_X_WWW_FORM_URLENCODED
);
```

### PUT / PATCH — 帶資源 ID

```java
// PUT /items/123
String response = okHttpClientUtility.put("/items", "123", form);

// PATCH /items/123，使用 JSON
String response = okHttpClientUtility.patch("/items", "123", form, ContentType.APPLICATION_JSON);
```

### DELETE — 刪除指定資源

```java
// DELETE /items/123
String response = okHttpClientUtility.delete("/items", "123");
```

### 附加自訂 HTTP 標頭

所有方法皆支援傳入自訂標頭（Headers）：

```java
Map<String, String> headers = new LinkedHashMap<>();
headers.put("Authorization", "Bearer your-token");
headers.put("X-Custom-Header", "value");

// 帶標頭的 GET
String response = okHttpClientUtility.get("/items", params, headers);

// 帶標頭的 POST（JSON）
String response = okHttpClientUtility.post("/items", body, ContentType.APPLICATION_JSON, headers);
```

---

## 執行測試

本專案整合測試需要一個運行中的測試伺服器（預設位址：`http://localhost:3000`）。

### 啟動測試伺服器

請在執行測試前先確認伺服器正常運行於 `http://localhost:3000`。

### 執行所有測試

```bash
./mvnw test
```

### 執行單一測試方法

```bash
# 例如只執行 GET 測試
./mvnw test -Dtest="OkHttpClientDemoApplicationTests#testGet"
```

### 測試案例一覽

| 測試方法 | 說明 |
|----------|------|
| `testGet` | GET 帶 QueryString |
| `testPost` | POST `multipart/form-data` |
| `testPut` | PUT `multipart/form-data` |
| `testPatch` | PATCH `multipart/form-data` |
| `testDelete` | DELETE |
| `testGetWithHeaders` | GET 帶自訂 Headers |
| `testPostUrlEncoded` | POST `x-www-form-urlencoded` |
| `testPutUrlEncoded` | PUT `x-www-form-urlencoded` |
| `testPatchUrlEncoded` | PATCH `x-www-form-urlencoded` |
| `testPostJson` | POST `application/json` |
| `testPutJson` | PUT `application/json` |
| `testPatchJson` | PATCH `application/json` |
| `testDeleteJson` | DELETE `application/json` |
| `testPostJsonWithHeaders` | POST JSON 帶自訂 Headers |

---

## Demo

> 🚧 **Demo 連結**
>
> *(此區塊保留供日後補充線上展示連結或 API Playground 網址)*
>
> 若你已在本地啟動應用程式，可直接參考 [使用範例](#使用範例) 章節進行測試。

---

## 貢獻指南

歡迎任何形式的貢獻！以下是參與本專案的建議流程：

### 分支策略

```
main                  ← 穩定主幹，僅合併已通過測試的變更
├── feature/<功能名稱>  ← 新功能開發
└── fix/<問題描述>      ← 錯誤修復
```

### 貢獻步驟

1. **Fork** 本專案並建立你的功能分支
   ```bash
   git checkout -b feature/your-feature-name
   ```

2. **確認規格**：在 `doc/spec/` 下確認或補充對應的規格文件

3. **實作功能**，並遵守以下程式碼規範：
   - 類別與公開方法均需撰寫 **Javadoc**（繁體中文）
   - 新增方法需提供**兩個多載**（不帶 / 帶 `ContentType` 參數）
   - 使用建構子注入取代 `@Autowired` 欄位注入（新增 Bean 時）

4. **撰寫測試** 並確認全部通過
   ```bash
   ./mvnw test
   ```

5. **提交 Pull Request**，附上：
   - 變更摘要
   - 測試結果截圖或輸出

### 程式碼風格

- Java 命名慣例：類別 `PascalCase`、方法/變數 `camelCase`、常數 `UPPER_SNAKE_CASE`
- 善用 Java 17 語法（`var`、文字區塊、`instanceof` 模式比對等）
- 資源物件（`OkHttpClient`、`Response` 等）須使用 `try-with-resources` 或 `finally` 正確關閉
- **所有 Javadoc 與行內註解一律使用繁體中文**

### 回報問題

發現 Bug 或有功能建議？歡迎開立 [Issue](../../issues) 並附上：

- 問題描述與重現步驟
- 預期行為 vs. 實際行為
- 相關的錯誤訊息或 Log

---

<div align="center">
  <sub>Built with ❤️ using OkHttp 5 + Spring Boot 4</sub>
</div>
