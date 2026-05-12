請協在 `src/main/java/com/example/okHttpClientDemo/utilities/OkHttpClientUtility.java` 內容裡，完成 以下相關程式碼撰寫，其中有相關參數資訊，其中基本參數資訊可以從 `src/main/resources/application.properties` 取得

- HTTP GET http://localhost:3000/items?key1=value1&key2=value2

```java
OkHttpClient client = new OkHttpClient().newBuilder()
  .build();
MediaType mediaType = MediaType.parse("text/plain");
RequestBody body = RequestBody.create(mediaType, "");
Request request = new Request.Builder()
  .url("http://localhost:3001/items?key1=value1&key2=value2")
  .method("GET", body)
  .build();
Response response = client.newCall(request).execute();
```

Response Payload
```json
{
    "method": "GET",
    "contentType": "QueryString (x-www-form-urlencoded 格式僅適用於 body，GET 使用 QueryString)",
    "message": "QueryString 已轉換為 JSON",
    "data": {
        "key1": "value1",
        "key2": "value2"
    }
}
```

- HTTP POST http://localhost:3000/items

```java
OkHttpClient client = new OkHttpClient().newBuilder()
  .build();
MediaType mediaType = MediaType.parse("application/x-www-form-urlencoded");
RequestBody body = RequestBody.create(mediaType, "key1=value1&key2=value2");
Request request = new Request.Builder()
  .url("http://localhost:3001/items")
  .method("POST", body)
  .addHeader("Content-Type", "application/x-www-form-urlencoded")
  .build();
Response response = client.newCall(request).execute();
```

Response Payload
```json
{
    "method": "POST",
    "contentType": "application/x-www-form-urlencoded",
    "message": "x-www-form-urlencoded 已轉換為 JSON",
    "data": {
        "key1": "value1",
        "key2": "value2"
    }
}
```

- HTTP PUT http://localhost:3000/items

```java
OkHttpClient client = new OkHttpClient().newBuilder()
  .build();
MediaType mediaType = MediaType.parse("application/x-www-form-urlencoded");
RequestBody body = RequestBody.create(mediaType, "key1=value1&key2=value2");
Request request = new Request.Builder()
  .url("http://localhost:3001/items/123")
  .method("PUT", body)
  .addHeader("Content-Type", "application/x-www-form-urlencoded")
  .build();
Response response = client.newCall(request).execute();;
```

Response Payload
```json
{
    "method": "PUT",
    "contentType": "application/x-www-form-urlencoded",
    "message": "ID 123 的資源已更新",
    "id": "123",
    "data": {
        "key1": "value1",
        "key2": "value2"
    }
}
```

- HTTP PATCH http://localhost:3000/items

```java
OkHttpClient client = new OkHttpClient().newBuilder()
  .build();
MediaType mediaType = MediaType.parse("application/x-www-form-urlencoded");
RequestBody body = RequestBody.create(mediaType, "key1=value1&key2=value2");
Request request = new Request.Builder()
  .url("http://localhost:3001/items/123")
  .method("PATCH", body)
  .addHeader("Content-Type", "application/x-www-form-urlencoded")
  .build();
Response response = client.newCall(request).execute();
```

Response Payload
```json
{
    "method": "PATCH",
    "contentType": "application/x-www-form-urlencoded",
    "message": "ID 123 的資源已部分更新",
    "id": "123",
    "data": {
        "key1": "value1",
        "key2": "value2"
    }
}
```

- HTTP DELETE http://localhost:3000/items

```java
OkHttpClient client = new OkHttpClient().newBuilder()
  .build();
MediaType mediaType = MediaType.parse("text/plain");
RequestBody body = RequestBody.create(mediaType, "");
Request request = new Request.Builder()
  .url("http://localhost:3001/items/123")
  .method("DELETE", body)
  .build();
Response response = client.newCall(request).execute();
```

Response Payload
```json
{
    "method": "DELETE",
    "contentType": "application/x-www-form-urlencoded",
    "message": "ID 123 的資源已刪除",
    "id": "123",
    "query": {}
}
```

---

```java
private OkHttpClient buildIamClient() {
        OkHttpClient.Builder builder = new OkHttpClient.Builder()
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(60, TimeUnit.SECONDS)
                .writeTimeout(60, TimeUnit.SECONDS);

        if (propertyConfig.isIAM_USE_PROXY()) {
            builder.proxy(new Proxy(Proxy.Type.HTTP,
                    new InetSocketAddress(propertyConfig.getIAM_PROXY_HOST(),
                            propertyConfig.getIAM_PROXY_PORT())));
        }

        return builder.build();
    }
```
