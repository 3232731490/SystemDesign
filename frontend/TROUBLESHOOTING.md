# Frontend Troubleshooting Guide

## npm EPERM 错误解决方案

### 问题描述
```
npm error code EPERM
npm error syscall open
npm error path D:\nodejs\node_cache\_cacache\tmp\...
npm error errno EPERM
```

### 解决方案（按顺序尝试）

#### 方案 1: 清理 npm 缓存
```powershell
# 清理 npm 缓存
npm cache clean --force

# 删除 node_modules 和 package-lock.json
Remove-Item -Recurse -Force node_modules
Remove-Item -Force package-lock.json

# 重新安装
npm install
```

#### 方案 2: 以管理员身份运行 PowerShell
1. 右键点击 PowerShell
2. 选择"以管理员身份运行"
3. 导航到项目目录
4. 运行 `npm install`

#### 方案 3: 更改 npm 缓存位置
```powershell
# 设置 npm 缓存到用户目录
npm config set cache "C:\Users\$env:USERNAME\AppData\Roaming\npm-cache" --global

# 清理旧缓存
npm cache clean --force

# 重新安装
npm install
```

#### 方案 4: 检查杀毒软件
- 临时禁用杀毒软件
- 将项目目录添加到杀毒软件白名单
- 特别是 `node_modules` 和 npm 缓存目录

#### 方案 5: 使用 yarn 替代 npm
```powershell
# 安装 yarn（如果未安装）
npm install -g yarn

# 使用 yarn 安装依赖
yarn install
```

#### 方案 6: 修复 npm 权限
```powershell
# 检查 npm 配置
npm config list

# 重置 npm 配置
npm config delete cache
npm config delete prefix

# 重新设置
npm config set cache "C:\Users\$env:USERNAME\AppData\Roaming\npm-cache"
```

#### 方案 7: 使用国内镜像源（如果网络问题）
```powershell
# 使用淘宝镜像
npm config set registry https://registry.npmmirror.com

# 或者使用 cnpm
npm install -g cnpm --registry=https://registry.npmmirror.com
cnpm install
```

### 快速修复脚本

创建 `fix-npm.ps1` 文件：

```powershell
# 停止可能占用文件的进程
Get-Process | Where-Object {$_.Path -like "*node*"} | Stop-Process -Force

# 清理缓存
npm cache clean --force

# 删除本地文件
if (Test-Path node_modules) {
    Remove-Item -Recurse -Force node_modules
}
if (Test-Path package-lock.json) {
    Remove-Item -Force package-lock.json
}

# 重新安装
npm install
```

运行：
```powershell
.\fix-npm.ps1
```

### 如果问题仍然存在

1. **检查磁盘空间**：确保有足够的磁盘空间
2. **检查文件权限**：确保对项目目录有完全控制权限
3. **重启计算机**：有时可以释放被占用的文件
4. **使用 WSL**：在 Windows Subsystem for Linux 中运行 npm
