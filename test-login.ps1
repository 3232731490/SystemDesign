# 登录 API 测试脚本
# 使用方法: .\test-login.ps1

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "  登录 API 测试工具" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# 测试后端连接
Write-Host "1. 检查后端服务连接..." -ForegroundColor Yellow
try {
    $healthCheck = Invoke-WebRequest -Uri "http://localhost:8080/h2-console" -Method GET -TimeoutSec 2 -ErrorAction Stop
    Write-Host "   ✅ 后端服务正在运行" -ForegroundColor Green
} catch {
    Write-Host "   ❌ 无法连接到后端服务 (http://localhost:8080)" -ForegroundColor Red
    Write-Host "   " -NoNewline
    Write-Host "请先启动后端服务：" -ForegroundColor Yellow
    Write-Host "   cd backend" -ForegroundColor White
    Write-Host "   mvn spring-boot:run" -ForegroundColor White
    exit 1
}

Write-Host ""
Write-Host "2. 测试登录 API..." -ForegroundColor Yellow

$body = @{
    username = "admin"
    password = "admin123"
} | ConvertTo-Json

try {
    $response = Invoke-RestMethod -Uri "http://localhost:8080/api/auth/login" `
        -Method POST `
        -ContentType "application/json" `
        -Body $body `
        -ErrorAction Stop
    
    Write-Host "   ✅ 登录成功！" -ForegroundColor Green
    Write-Host ""
    Write-Host "   用户信息：" -ForegroundColor Cyan
    Write-Host "   - 用户ID: $($response.userId)" -ForegroundColor White
    Write-Host "   - 用户名: $($response.username)" -ForegroundColor White
    Write-Host "   - 角色: $($response.role)" -ForegroundColor White
    Write-Host "   - Session ID: $($response.sessionId)" -ForegroundColor White
    Write-Host ""
    Write-Host "✅ API 正常工作，可以使用以下账号登录前端：" -ForegroundColor Green
    Write-Host "   管理员: admin / admin123" -ForegroundColor White
    Write-Host "   普通用户: user / user123" -ForegroundColor White
    
} catch {
    Write-Host "   ❌ 登录失败！" -ForegroundColor Red
    Write-Host ""
    
    if ($_.Exception.Response) {
        $statusCode = $_.Exception.Response.StatusCode.value__
        $statusDescription = $_.Exception.Response.StatusDescription
        
        Write-Host "   错误详情：" -ForegroundColor Yellow
        Write-Host "   - 状态码: $statusCode" -ForegroundColor White
        Write-Host "   - 描述: $statusDescription" -ForegroundColor White
        
        if ($statusCode -eq 401) {
            Write-Host ""
            Write-Host "   💡 提示：用户名或密码错误，或用户未创建" -ForegroundColor Yellow
            Write-Host "   请确认：" -ForegroundColor Yellow
            Write-Host "   1. 使用正确的账号: admin / admin123" -ForegroundColor White
            Write-Host "   2. 重启后端服务以初始化用户数据" -ForegroundColor White
        }
    } else {
        Write-Host "   错误: $($_.Exception.Message)" -ForegroundColor White
        Write-Host ""
        Write-Host "   💡 可能的原因：" -ForegroundColor Yellow
        Write-Host "   1. 后端服务未完全启动" -ForegroundColor White
        Write-Host "   2. 数据库未初始化用户" -ForegroundColor White
        Write-Host "   3. 网络连接问题" -ForegroundColor White
    }
}

Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
