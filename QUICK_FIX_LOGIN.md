# 快速修复登录问题

## 默认账号密码

✅ **管理员：** `admin` / `admin123`  
✅ **普通用户：** `user` / `user123`

## 三步快速检查

### 第 1 步：确认后端服务运行

打开新的 PowerShell 窗口，运行：
```powershell
cd E:\SystemDesign\backend
mvn spring-boot:run
```

**等待看到：**
```
Started MultispectralApplication in X.XXX seconds
```

### 第 2 步：测试 API 连接

在另一个 PowerShell 窗口运行：
```powershell
Invoke-RestMethod -Uri "http://localhost:8080/api/auth/login" `
  -Method POST `
  -ContentType "application/json" `
  -Body '{"username":"admin","password":"admin123"}'
```

**如果成功，会返回：**
```json
userId    : 1
username  : admin
role      : ADMIN
sessionId : xxx-xxx-xxx
```

**如果失败：**
- `无法连接` → 后端未启动，回到第 1 步
- `401 Unauthorized` → 检查用户名密码是否正确

### 第 3 步：检查前端连接

1. 打开浏览器，访问：`http://localhost:5173`
2. 按 F12 打开开发者工具
3. 切换到 "Network"（网络）标签
4. 尝试登录
5. 查看是否有对 `localhost:8080` 的请求

**如果看到：**
- ✅ 请求成功（200）→ 登录应该成功
- ❌ `ERR_CONNECTION_REFUSED` → 后端未运行
- ❌ `CORS error` → 检查后端 CORS 配置
- ❌ `401` → 用户名或密码错误

## 常见错误及解决

### 错误：`Cannot connect to server`

**原因：** 后端服务未运行

**解决：**
```powershell
cd E:\SystemDesign\backend
mvn spring-boot:run
```

### 错误：`Invalid username or password`

**原因：** 用户名或密码错误，或数据库未初始化

**解决：**
1. 确认使用：`admin` / `admin123`
2. 重启后端服务（会自动创建用户）
3. 或访问 H2 控制台检查：`http://localhost:8080/h2-console`

### 错误：`CORS policy`

**原因：** 跨域请求被阻止

**解决：**
- 确认前端运行在 `http://localhost:5173`
- 确认后端 `WebConfig.java` 允许该端口

### 错误：`Network Error`

**原因：** 无法连接到后端

**检查：**
1. 后端是否运行在 8080 端口
2. 防火墙是否阻止
3. `frontend/src/services/api.js` 中的 `baseURL` 是否正确

## 调试技巧

### 查看浏览器控制台

按 F12 → Console 标签，查看错误信息

### 查看网络请求

按 F12 → Network 标签：
- 查看请求 URL
- 查看请求状态码
- 查看响应内容

### 查看后端日志

后端控制台会显示：
- 收到的请求
- 处理结果
- 错误信息

## 一键测试脚本

创建 `test-login.ps1`：

```powershell
Write-Host "测试登录 API..." -ForegroundColor Cyan

$body = @{
    username = "admin"
    password = "admin123"
} | ConvertTo-Json

try {
    $response = Invoke-RestMethod -Uri "http://localhost:8080/api/auth/login" `
        -Method POST `
        -ContentType "application/json" `
        -Body $body
    
    Write-Host "`n✅ 登录成功！" -ForegroundColor Green
    Write-Host "用户ID: $($response.userId)"
    Write-Host "用户名: $($response.username)"
    Write-Host "角色: $($response.role)"
    Write-Host "Session ID: $($response.sessionId)"
} catch {
    Write-Host "`n❌ 登录失败！" -ForegroundColor Red
    Write-Host "错误: $($_.Exception.Message)"
    Write-Host "`n请确认："
    Write-Host "1. 后端服务正在运行 (http://localhost:8080)"
    Write-Host "2. 用户名和密码正确 (admin/admin123)"
}
```

运行：
```powershell
.\test-login.ps1
```
