# 基于用户兴趣标签的轻量级游戏推荐系统

> 毕业设计 / 作品集项目：前后端分离 Web 应用，围绕「兴趣标签」实现游戏个性化推荐与基础社区互动。

---

## 项目简介

本系统面向游戏爱好者，提供 **注册登录、兴趣标签选择、首页推荐、关键字与标签组合搜索、游戏详情、点赞/收藏/评分、评论与回复、个人中心、管理后台** 等功能。

**推荐思路（轻量级，可解释）**：根据用户注册或维护的 1～6 个兴趣标签，统计候选游戏与标签的匹配数量，并与热度、上新权重加权排序，得到可解释的推荐列表；未登录或无标签时退化为「热门优先」排序。

**综合得分公式**（有标签时）：

```text
score = 0.6 × 标签匹配度 + 0.2 × 热度归一化 + 0.2 × 上新归一化
```

标签匹配度 = 游戏命中标签数 / 用户标签数（0～1）。

---

## 技术栈

| 层级 | 技术 |
|------|------|
| 后端 | Java 18、Spring Boot 3.5、Spring Security、JWT、MyBatis-Plus |
| 数据库 | MySQL 8 / MariaDB |
| 前端 | Vue 2.6、Vue Router、Element UI、Axios |
| 构建 | Maven（后端）、Vue CLI 4（前端） |

---

## 功能模块

| 模块 | 说明 |
|------|------|
| 用户端 | 首页 Banner、个性化推荐、游戏搜索、详情、评论互动、个人中心（标签/密码/收藏） |
| 推荐 | `/api/games/recommend`，按用户标签或请求参数中的标签 ID 排序 |
| 管理端 | 标签、游戏、用户、Banner 维护（`ROLE_ADMIN`） |
| 安全 | JWT 无状态鉴权；公开接口与受保护接口分离 |

更细的接口与页面说明见：

- [后端详细文档.md](./后端详细文档.md)
- [前端详细文档.md](./前端详细文档.md)
- [docs/](./docs/) 目录（与根目录文档内容对应）

---

## 目录结构

```text
├── README.md                 # 本文件
├── 127_0_0_1.sql             # 数据库结构与示例数据（库名 gemaning）
├── Push/                     # Spring Boot 后端（端口 8080）
│   ├── src/main/java/        # 业务代码
│   ├── src/main/resources/   # application.yml、SQL 升级脚本
│   └── mvnw / mvnw.cmd       # Maven 包装器
├── push-vue/                 # Vue 前端（开发端口 8081）
│   ├── src/
│   └── vue.config.js         # 开发代理 /api → 8080
├── docs/                     # 文档副本
├── 后端详细文档.md
└── 前端详细文档.md
```

---

## 环境要求

- **JDK 17+**（项目 `pom.xml` 声明 Java 18，17 一般可编译运行）
- **Maven 3.6+** 或使用 `Push/mvnw`
- **Node.js 14 / 16** + npm（前端）
- **MySQL 5.7+** 或 MariaDB

---

## 快速开始

### 1. 初始化数据库

1. 启动 MySQL，创建库或使用脚本中的库名 **`gemaning`**
2. 在 Navicat / 命令行执行项目根目录 **`127_0_0_1.sql`**
3. 若需评论、详情图等增量结构，可再执行：  
   `Push/src/main/resources/sql/upgrade_interaction_and_detail_images.sql`

### 2. 配置后端

编辑 `Push/src/main/resources/application.yml`：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/gemaning?...
    username: root
    password: 你的数据库密码

jwt:
  secret: 请改为足够长的随机字符串
```

> 勿将真实数据库密码、JWT 密钥提交到公开仓库。

### 3. 启动后端

```bash
cd Push
# Windows
mvnw.cmd spring-boot:run
# 或已安装 Maven
mvn spring-boot:run
```

启动成功后 API 基址：`http://localhost:8080`

### 4. 启动前端

```bash
cd push-vue
npm install
npm run serve
```

浏览器访问终端提示的地址（一般为 `http://localhost:8081`）。

### 5. 图片资源说明

SQL 中部分封面路径指向 **`Push/uploads/`**。若克隆后封面不显示，可：

- 在管理后台重新上传封面，或  
- 将本地已有的 `Push/uploads` 目录放回对应位置（该目录默认不纳入 Git，见 `.gitignore`）。

---

## 主要 API 示例

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | `/api/auth/register` | 注册（可选带标签） |
| POST | `/api/auth/login` | 登录，返回 JWT |
| GET | `/api/tags` | 标签列表 |
| GET | `/api/games/recommend` | 个性化推荐 |
| GET | `/api/games/search` | 关键字 + 标签搜索 |
| GET | `/api/games/{id}` | 游戏详情 |
| GET | `/api/banners` | 首页轮播 |
| GET/POST | `/api/admin/**` | 管理端（需管理员角色） |

---

## 推荐算法实现位置

核心逻辑：`Push/src/main/java/com/example/push/service/GameService.java` 中的 `recommend` 方法。

---

## 作者与说明

- 项目类型：专升本 / 计算机相关毕业设计、求职作品集
- 仓库：`week-07`（Gitee）
- 许可证：学习交流使用；数据集与图片请遵守相关版权

如有问题，可先查阅 `后端详细文档.md`、`前端详细文档.md` 中的联调与排错章节。
