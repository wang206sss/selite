# 新闻管理系统使用说明

## 功能概述

本项目已成功实现了完整的新闻文章发布功能，包括：

### 后端功能
- ✅ **News实体类** - 完整的新闻数据模型
- ✅ **NewsRepository** - 数据访问层，支持各种查询操作
- ✅ **NewsService** - 业务逻辑层，处理新闻相关业务
- ✅ **NewsController** - 控制器层，提供RESTful API和页面路由
- ✅ **数据初始化** - 自动创建示例新闻数据

### 前台功能
- ✅ **新闻列表页面** (`/news`) - 展示所有已发布的新闻
- ✅ **新闻详情页面** (`/news/{id}`) - 显示单篇新闻的详细内容
- ✅ **分类筛选** - 按新闻分类进行筛选
- ✅ **关键词搜索** - 支持标题和内容搜索
- ✅ **分页功能** - 支持大量新闻的分页显示

### 后台管理功能
- ✅ **新闻管理列表** (`/admin/news`) - 管理所有新闻文章
- ✅ **新闻编辑表单** (`/admin/news/new`, `/admin/news/{id}/edit`) - 新增和编辑新闻
- ✅ **发布/取消发布** - 控制新闻的发布状态
- ✅ **推荐设置** - 设置新闻为推荐状态
- ✅ **删除功能** - 删除不需要的新闻
- ✅ **状态筛选** - 按发布状态筛选新闻
- ✅ **搜索功能** - 在后台搜索新闻

## 数据库表结构

### news 表字段
```sql
CREATE TABLE news (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(200) NOT NULL,
    content TEXT NOT NULL,
    summary VARCHAR(500),
    author VARCHAR(100),
    category VARCHAR(50),
    image_url VARCHAR(255),
    tags VARCHAR(255),
    publish_date DATETIME NOT NULL,
    update_date DATETIME,
    published BOOLEAN NOT NULL DEFAULT FALSE,
    view_count INT DEFAULT 0,
    comment_count INT DEFAULT 0,
    featured BOOLEAN NOT NULL DEFAULT FALSE,
    seo_description VARCHAR(255),
    seo_keywords VARCHAR(100)
);
```

## 使用方法

### 1. 启动应用
```bash
cd instrument-website/server
mvn spring-boot:run
```

### 2. 访问后台管理
- 后台管理地址：`http://localhost:8080/admin`
- 新闻管理地址：`http://localhost:8080/admin/news`

### 3. 发布新闻
1. 点击"发布新闻"按钮
2. 填写新闻信息：
   - **标题**（必填）
   - **分类**（可选：产品发布、企业动态、行业资讯等）
   - **作者**（可选）
   - **图片URL**（可选）
   - **摘要**（可选，会自动生成）
   - **内容**（必填）
   - **标签**（可选，用逗号分隔）
   - **SEO信息**（可选）
3. 选择是否立即发布和设为推荐
4. 点击"保存"按钮

### 4. 管理新闻
在新闻管理列表中，你可以：
- **编辑** - 点击编辑图标修改新闻
- **发布/取消发布** - 控制新闻的可见性
- **推荐设置** - 设置新闻为推荐状态
- **删除** - 删除不需要的新闻
- **筛选** - 按状态和分类筛选新闻
- **搜索** - 搜索新闻标题和内容

### 5. 前台查看
- 新闻列表：`http://localhost:8080/news`
- 新闻详情：`http://localhost:8080/news/{id}`

## API接口

### 前台API
- `GET /api/news` - 获取已发布的新闻列表
- `GET /api/news/{id}` - 获取新闻详情
- `GET /api/news/latest` - 获取最新新闻
- `GET /api/news/featured` - 获取推荐新闻
- `GET /api/news/popular` - 获取热门新闻

### 后台API
- `GET /admin/news` - 新闻管理列表页面
- `GET /admin/news/new` - 新增新闻页面
- `GET /admin/news/{id}/edit` - 编辑新闻页面
- `POST /admin/news` - 保存新闻
- `POST /admin/news/{id}/publish` - 发布新闻
- `POST /admin/news/{id}/unpublish` - 取消发布新闻
- `POST /admin/news/{id}/featured` - 设置推荐状态
- `POST /admin/news/{id}/delete` - 删除新闻

## 功能特点

### 1. 完整的CRUD操作
- 创建（Create）：新增新闻文章
- 读取（Read）：查看新闻列表和详情
- 更新（Update）：编辑新闻内容
- 删除（Delete）：删除新闻文章

### 2. 发布管理
- 支持草稿和发布两种状态
- 可以随时发布或取消发布
- 支持设置推荐新闻

### 3. 分类管理
- 预定义分类：产品发布、企业动态、行业资讯、技术分享、活动通知
- 支持按分类筛选新闻

### 4. SEO优化
- 支持SEO描述和关键词设置
- 自动生成新闻摘要
- 支持标签管理

### 5. 数据统计
- 浏览次数统计
- 评论次数统计
- 发布时间记录

### 6. 用户体验
- 响应式设计，支持移动端
- 直观的操作界面
- 实时状态反馈

## 示例数据

系统启动时会自动创建5篇示例新闻：
1. 全新升级的Professional Series萨克斯震撼上市
2. 公司研发中心荣获"国家级技术创新中心"称号
3. 全球萨克斯市场报告：亚洲地区需求增长迅猛
4. 全新Junior Series儿童萨克斯上市
5. 公司与中央音乐学院达成战略合作

## 技术栈

- **后端**：Spring Boot + Spring Data JPA + Thymeleaf
- **数据库**：H2（开发环境）
- **前端**：Tailwind CSS + Font Awesome
- **JavaScript**：原生JS + Fetch API

## 注意事项

1. **数据持久化**：确保数据库配置正确，数据能够正常保存
2. **图片上传**：目前支持图片URL，如需文件上传功能需要额外开发
3. **权限控制**：当前版本未实现用户权限控制，建议在生产环境中添加
4. **富文本编辑**：如需富文本编辑器，可以集成TinyMCE或CKEditor

## 扩展建议

1. **图片上传功能** - 支持本地图片上传
2. **富文本编辑器** - 提供更好的内容编辑体验
3. **用户权限管理** - 添加管理员登录和权限控制
4. **评论系统** - 为新闻添加评论功能
5. **搜索优化** - 集成Elasticsearch提供更好的搜索体验
6. **缓存机制** - 添加Redis缓存提升性能 