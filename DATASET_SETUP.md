# 数据集配置指南

## 您的数据结构

根据您的描述，您的图像文件组织格式如下：

```
某个目录/
  ├── rgb/
  │   ├── 1.jpg
  │   ├── 2.jpg
  │   └── ...
  ├── tir/
  │   ├── 1.jpg
  │   ├── 2.jpg
  │   └── ...
  └── result/
      ├── result_1.jpg
      ├── result_2.jpg
      └── ...
```

这三个文件夹（rgb、tir、result）在同一级目录中。

## 配置方法

### 方法 1：配置数据集根目录（推荐）

1. 找到您的数据集根目录（包含 rgb、tir、result 三个文件夹的目录）
2. 编辑 `backend/src/main/resources/application.yml`：

```yaml
app:
  storage:
    dataset-root: E:/您的数据集路径  # 例如: E:/MyDataset 或 E:/SystemDesign/data/dataset
```

3. 重启后端服务

### 方法 2：将数据集放在项目目录下

将您的三个文件夹（rgb、tir、result）放在以下任一位置：

- `./result/` （项目根目录下的 result 文件夹）
- `./data/result/` （项目根目录下的 data/result 文件夹）

系统会自动尝试这些位置。

## 验证配置

1. 确保 `result` 文件夹存在
2. 确保 `result` 文件夹中包含格式为 `result_<原文件名>` 的图像
   - 例如：如果 RGB 图像是 `1.jpg`，结果图像应该是 `result_1.jpg`
3. 重启后端服务后测试

## 常见问题

### 问题：找不到 result 文件夹

**解决方案：**
1. 检查 `application.yml` 中的 `dataset-root` 配置是否正确
2. 确保路径使用正斜杠 `/` 或双反斜杠 `\\`（Windows）
3. 确保路径是绝对路径或相对于项目根目录的相对路径

### 问题：找不到结果图像

**检查清单：**
- [ ] RGB 图像文件名和结果图像文件名是否匹配（例如：`1.jpg` → `result_1.jpg`）
- [ ] 结果图像文件名是否有 `result_` 前缀
- [ ] 文件扩展名是否一致（.jpg、.png 等）

## 示例配置

假设您的数据集在 `E:\MyDataset`：

```yaml
app:
  storage:
    dataset-root: E:/MyDataset
```

或者使用相对路径（如果数据集在项目目录下）：

```yaml
app:
  storage:
    dataset-root: ./data/dataset
```
