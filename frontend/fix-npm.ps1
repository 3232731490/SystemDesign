# npm EPERM 错误修复脚本
# 使用方法: 以管理员身份运行 PowerShell，然后执行: .\fix-npm.ps1

Write-Host "正在修复 npm 权限问题..." -ForegroundColor Yellow

# 1. 停止所有 Node.js 进程
Write-Host "`n1. 停止 Node.js 进程..." -ForegroundColor Cyan
try {
    Get-Process | Where-Object {$_.Path -like "*node*"} | Stop-Process -Force -ErrorAction SilentlyContinue
    Write-Host "   ✓ Node.js 进程已停止" -ForegroundColor Green
} catch {
    Write-Host "   ⚠ 没有运行的 Node.js 进程" -ForegroundColor Yellow
}

# 2. 清理 npm 缓存
Write-Host "`n2. 清理 npm 缓存..." -ForegroundColor Cyan
try {
    npm cache clean --force
    Write-Host "   ✓ npm 缓存已清理" -ForegroundColor Green
} catch {
    Write-Host "   ⚠ 清理缓存时出错，继续执行..." -ForegroundColor Yellow
}

# 3. 删除 node_modules
Write-Host "`n3. 删除 node_modules..." -ForegroundColor Cyan
if (Test-Path "node_modules") {
    try {
        Remove-Item -Recurse -Force node_modules -ErrorAction Stop
        Write-Host "   ✓ node_modules 已删除" -ForegroundColor Green
    } catch {
        Write-Host "   ✗ 无法删除 node_modules，请手动删除或重启后重试" -ForegroundColor Red
        exit 1
    }
} else {
    Write-Host "   ⚠ node_modules 不存在" -ForegroundColor Yellow
}

# 4. 删除 package-lock.json
Write-Host "`n4. 删除 package-lock.json..." -ForegroundColor Cyan
if (Test-Path "package-lock.json") {
    Remove-Item -Force package-lock.json -ErrorAction SilentlyContinue
    Write-Host "   ✓ package-lock.json 已删除" -ForegroundColor Green
}

# 5. 设置 npm 缓存到用户目录（避免权限问题）
Write-Host "`n5. 配置 npm 缓存位置..." -ForegroundColor Cyan
$userCache = "$env:USERPROFILE\AppData\Roaming\npm-cache"
npm config set cache $userCache --global
Write-Host "   ✓ npm 缓存已设置为: $userCache" -ForegroundColor Green

# 6. 重新安装依赖
Write-Host "`n6. 重新安装依赖..." -ForegroundColor Cyan
Write-Host "   这可能需要几分钟..." -ForegroundColor Yellow
try {
    npm install
    Write-Host "`n✓ 依赖安装完成！" -ForegroundColor Green
} catch {
    Write-Host "`n✗ 安装失败，请检查错误信息" -ForegroundColor Red
    Write-Host "`n建议：" -ForegroundColor Yellow
    Write-Host "1. 确保以管理员身份运行 PowerShell" -ForegroundColor White
    Write-Host "2. 临时禁用杀毒软件" -ForegroundColor White
    Write-Host "3. 尝试使用 yarn: npm install -g yarn && yarn install" -ForegroundColor White
    exit 1
}

Write-Host "`n修复完成！现在可以运行 'npm run dev' 启动开发服务器。" -ForegroundColor Green
