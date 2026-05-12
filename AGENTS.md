# AGENTS.md

本文件提供 AI Coding Agent（如 GitHub Copilot、Codex 等）在協作開發此專案時所需的背景知識、操作規範與注意事項。

---

## 專案目標

本專案為 **OkHttp 5 HTTP Client 封裝示範**，基於 **Spring Boot 4 / Java 17** 建置，打包為 WAR（可部署至外部 Tomcat，亦可獨立執行）。

核心目標：
- 封裝 OkHttp 5，提供統一的 HTTP 工具類別 `OkHttpClientUtility`，支援 GET / POST / PUT / PATCH / DELETE 五種方法
- 支援三種請求格式：`multipart/form-data`（預設）、`application/json`、`application/x-www-form-urlencoded`
- 透過 `application.properties` 集中管理 API Base URL 與 Proxy 設定
- 作為其他專案整合 OkHttp 的參考實作範本

### 專案架構

```
OkHttpClientDemoApplication  ← Spring Boot 啟動入口
ServletInitializer            ← WAR 部署掛鉤
config/PropertyConfig         ← 透過 @Value 綁定 api.* 屬性
utilities/OkHttpClientUtility ← HTTP 用戶端封裝（@Component）
```

**請求流程：**
呼叫方傳入相對路徑 + 資料 Map → 透過 `PropertyConfig.getApiUrl()` 解析完整 URL → `buildBody()` 依 Content-Type 建立 `RequestBody` → `buildClient()` 建立每次請求獨立的 `OkHttpClient` 並執行

---

## 開發流程

### 分支策略

- `main`：穩定主幹，僅合併已通過測試的變更
- `feature/<功能名稱>`：新功能開發分支
- `fix/<問題描述>`：錯誤修復分支

### 新增功能步驟

1. 從 `main` 建立 `feature/` 分支
2. 確認 `doc/spec/` 下有對應規格文件；若無，先補充規格
3. 實作功能並撰寫對應測試
4. 啟動測試伺服器（`http://localhost:3000`），執行 `./mvnw test` 確認全部通過
5. 建立 Pull Request，附上變更摘要與測試結果

### 修改 `OkHttpClientUtility` 的注意事項

- 每個公開方法須提供**兩個多載**：不帶 `contentType`（預設 `multipart/form-data`）與帶 `contentType`
- 針對特定資源的操作（PUT / PATCH / DELETE）需在路徑後附加 `"/" + id`
- `buildClient()` 採**每次請求獨立建立**設計，勿改為共用單例
- 新增 Content-Type 支援時，需同步更新 `buildBody()` 的分派邏輯

### 測試伺服器

整合測試依賴運行中的測試伺服器（`http://localhost:3000`）。請在執行測試前先啟動該伺服器，否則所有整合測試將失敗。

---

## 常用指令

```bash
# 建置專案（略過測試）
./mvnw clean package -DskipTests

# 執行所有測試（需先啟動 http://localhost:3000）
./mvnw test

# 執行單一測試方法
./mvnw test -Dtest="OkHttpClientDemoApplicationTests#testGet"

# 啟動應用程式（standalone 模式）
./mvnw spring-boot:run

# 清除建置產物
./mvnw clean
```

### `application.properties` 設定參考

| 屬性鍵            | 說明                                      | 範例值                    |
|-------------------|-------------------------------------------|---------------------------|
| `api.url`         | 所有請求的 Base URL                        | `http://localhost:3000`   |
| `api.useProxy`    | 是否啟用 HTTP Proxy（`true` / `false`）    | `false`                   |
| `api.proxyHost`   | Proxy 主機名稱或 IP                        | `proxy.example.com`       |
| `api.port`        | Proxy 連接埠                               | `8080`                    |

---

## 程式碼風格建議

### 語言與文件

- **所有 Javadoc 與行內註解一律使用繁體中文**，請勿改用英文或簡體中文
- 類別與公開方法均須撰寫 Javadoc，說明用途、參數與回傳值
- 規格文件置於 `doc/spec/`，新功能須對應補充或更新規格

### Java 編碼規範

- 遵循標準 Java 命名慣例：類別 `PascalCase`、方法與變數 `camelCase`、常數 `UPPER_SNAKE_CASE`
- 善用 Java 17 語法特性（`var`、`instanceof` 模式比對、文字區塊等）
- 所有 `@Value` 注入欄位應搭配合理的預設值（`@Value("${key:defaultValue}")`）
- `OkHttpClient`、`RequestBody`、`Response` 等資源物件需在 `try-with-resources` 或 `finally` 中正確關閉

### Spring 元件規範

- 新增 Spring Bean 優先使用 `@Component` / `@Service` / `@Configuration`，避免不必要的 `@Autowired` 欄位注入，改用建構子注入
- 設定類別集中於 `config/` 套件，工具類別集中於 `utilities/` 套件

### 錯誤處理

- HTTP 請求失敗（非 2xx）應在 `OkHttpClientUtility` 內統一記錄日誌，並將原始狀態碼與訊息傳遞給呼叫方
- 不得在工具類別內直接呼叫 `System.exit()` 或吞掉 Exception

---

## Content-Type 行為速查

| Content-Type                        | 預設？ | 說明                                         |
|-------------------------------------|:------:|----------------------------------------------|
| `multipart/form-data`               | ✅     | Map 各欄位以 `addFormDataPart` 逐一加入        |
| `application/json`                  |        | 使用 Jackson `ObjectMapper` 序列化整個 Map     |
| `application/x-www-form-urlencoded` |        | 使用 `URLEncoder` 手動編碼為 `key=value&...`   |

**注意：** GET 請求不使用 `RequestBody`，參數以 Query String 形式附加於 URL。

---

## 逾時設定

`buildClient()` 中硬編碼的逾時值：

| 類型            | 逾時時間 |
|-----------------|----------|
| Connect Timeout | 30 秒    |
| Read Timeout    | 60 秒    |
| Write Timeout   | 60 秒    |

如需調整，請修改 `OkHttpClientUtility.buildClient()` 並更新本文件。

---

## 規格文件索引

| 檔案              | 說明                                              |
|-------------------|---------------------------------------------------|
| `doc/spec/spec00.md` | `multipart/form-data` 各 HTTP 方法的請求與回應契約 |
| `doc/spec/spec01.md` | `application/x-www-form-urlencoded` 對應規格       |
| `doc/spec/spec02.md` | `application/json` 對應規格                        |

修改 `OkHttpClientUtility` 前，請先確認對應規格，確保行為符合預期。
