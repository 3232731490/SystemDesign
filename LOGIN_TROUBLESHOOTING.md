# 登录问题排查指南

## 默认账号密码

**管理员账号：**
- 用户名：`admin`
- 密码：`admin123`

**普通用户账号：**
- 用户名：`user`
- 密码：`user123`

## 常见问题及解决方案

### 1. 检查后端服务是否运行

**问题**：前端无法连接到后端 API

**解决步骤：**

1. 打开浏览器开发者工具（F12）
2. 切换到 "Network"（网络）标签
3. 尝试登录
4. 查看是否有对 `http://localhost:8080/api/auth/login` 的请求

**如果看到错误：**
- `ERR_CONNECTION_REFUSED` → 后端服务未启动
- `CORS error` → CORS 配置问题
- `404 Not Found` → API 路径错误

**启动后端服务：**
```powershell
cd E:\SystemDesign\backend
mvn spring-boot:run
```

等待看到类似输出：
```
Started MultispectralApplication in X.XXX seconds
```

### 2. 检查 API 地址配置

**文件位置：** `frontend/src/services/api.js`

**确认配置：**
```javascript
const api = axios.create({
  baseURL: 'http://localhost:8080/api',  // 确保端口是 8080
  ...
})
```

**如果后端运行在不同端口：**
- 修改 `baseURL` 为实际端口
- 或修改后端 `application.yml` 中的 `server.port`

### 3. 检查后端数据库初始化

**问题**：用户数据未创建

**解决：**

后端启动时会自动创建默认用户（通过 `DataInitializer`），但需要确认：

1. 检查后端日志，应该看到：
   ```
   Initializing default users...
   ```

2. 如果数据库是空的，可以：
   - 重启后端服务（会自动初始化）
   - 或访问 H2 控制台：`http://localhost:8080/h2-console`
     - JDBC URL: `jdbc:h2:mem:multispectraldb`
     - 用户名: `sa`
     - 密码: （留空）
   - 执行 SQL 查询：
     ```sql
     SELECT * FROM USERS;
     ```

### 4. 检查 CORS 配置

**问题**：浏览器控制台显示 CORS 错误

**解决：**

后端已配置 CORS，但确认 `WebConfig.java` 包含：
```java
@Override
public void addCorsMappings(CorsRegistry registry) {
    registry.addMapping("/api/**")
            .allowedOrigins("http://localhost:5173", "http://localhost:3000")
            ...
}
```

**如果前端运行在不同端口：**
- 在 `WebConfig.java` 中添加你的前端端口

### 5. 检查浏览器控制台错误

**步骤：**
1. 打开浏览器开发者工具（F12）
2. 切换到 "Console"（控制台）标签
3. 尝试登录
4. 查看错误信息

**常见错误：**
- `Network Error` → 后端服务未运行
- `401 Unauthorized` → 用户名或密码错误
- `CORS policy` → CORS 配置问题
- `Cannot read property` → 前端代码错误

### 6. 测试 API 连接

**使用 curl 或 Postman 测试：**

```powershell
# PowerShell 测试登录 API
Invoke-RestMethod -Uri "http://localhost:8080/api/auth/login" `
  -Method POST `
  -ContentType "application/json" `
  -Body '{"username":"admin","password":"admin123"}'
```

**预期响应：**
```json
{
  "userId": 1,
  "username": "admin",
  "role": "ADMIN",
  "sessionId": "uuid-string"
}
```

### 7. 检查前端控制台日志

**修改 `frontend/src/stores/auth.js` 添加调试日志：**

```javascript
async function login(username, password) {
  try {
    console.log('Attempting login:', username)
    const response = await api.post('/auth/login', { username, password })
    console.log('Login response:', response.data)
    // ... 其余代码
  } catch (error) {
    console.error('Login error:', error)
    console.error('Error response:', error.response)
    return { success: false, error: error.response?.data || 'Login failed' }
  }
}
```

### 8. 清除浏览器缓存和 LocalStorage

**步骤：**
1. 打开浏览器开发者工具（F12）
2. 切换到 "Application"（应用）标签
3. 左侧选择 "Local Storage" → `http://localhost:5173`
4. 删除所有项（特别是 `sessionId`）
5. 刷新页面重试

### 9. 检查后端日志

**查看后端控制台输出：**

登录请求应该看到：
```
POST /api/auth/login
User logged in: admin
```

如果有错误，会显示异常堆栈。

### 10. 手动创建用户（如果自动初始化失败）

**访问 H2 控制台：**
1. 打开：`http://localhost:8080/h2-console`
2. 连接信息：
   - JDBC URL: `jdbc:h2:mem:multispectraldb`
   - 用户名: `sa`
   - 密码: （留空）
3. 执行 SQL：

```sql
INSERT INTO USERS (username, password, role, created_at) 
VALUES ('admin', 'admin123', 'ADMIN', CURRENT_TIMESTAMP);

INSERT INTO USERS (username, password, role, created_at) 
VALUES ('user', 'user123', 'USER', CURRENT_TIMESTAMP);
```

## 快速检查清单

- [ ] 后端服务正在运行（端口 8080）
- [ ] 前端服务正在运行（端口 5173）
- [ ] 浏览器控制台没有错误
- [ ] 网络请求能到达后端（检查 Network 标签）
- [ ] 使用正确的用户名和密码
- [ ] CORS 配置正确
- [ ] 数据库已初始化用户数据

## 如果仍然无法登录

1. **查看完整错误信息**：
   - 浏览器控制台（F12）
   - 后端控制台日志

2. **测试 API 直接调用**：
   ```powershell
   # 使用 PowerShell 测试
   $body = @{
       username = "admin"
       password = "admin123"
   } | ConvertTo-Json
   
   Invoke-RestMethod -Uri "http://localhost:8080/api/auth/login" `
       -Method POST `
       -ContentType "application/json" `
       -Body $body
   ```

3. **检查防火墙**：确保端口 8080 未被阻止

4. **重启所有服务**：
   - 停止后端（Ctrl+C）
   - 停止前端（Ctrl+C）
   - 重新启动后端
   - 重新启动前端

## 联系支持

如果以上方法都无法解决，请提供：
1. 浏览器控制台完整错误信息
2. 后端控制台完整日志
3. Network 标签中的请求和响应详情
