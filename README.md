# 🏢 平面图展示与穿透系统

> **智能可视化楼宇管理平台** - 基于 Vue3 + D3.js + Spring Boot 构建的商业级平面图展示系统

---

## 🎯 项目摘要

本系统解决了传统楼宇管理中**空间可视化能力弱、人员定位困难**的痛点。通过 D3.js 实现交互式平面图渲染，支持**楼栋→楼层→房间→人员**的四级穿透查询，让楼宇管理更加直观高效。

**核心价值主张**：一目了然的平面图展示，一键穿透的人员定位。

---

## 🏗 系统架构

```mermaid
flowchart LR
    subgraph Frontend["前端 (Vue3 + D3.js)"]
        A[用户界面] --> B[楼层选择]
        B --> C[D3.js 平面图]
        C --> D[房间点击]
        D --> E[人员信息弹窗]
    end
    
    subgraph Backend["后端 (Spring Boot)"]
        F[REST API]
        G[业务逻辑层]
        H[数据访问层]
    end
    
    subgraph Database["数据库 (H2 Embedded)"]
        I[(楼栋/楼层/房间/人员)]
    end
    
    E --> F
    F --> G --> H --> I
```

---

## 💾 数据库设计

```mermaid
erDiagram
    BUILDING ||--o{ FLOOR : contains
    FLOOR ||--o{ ROOM : contains
    ROOM ||--o{ PERSON : occupies
    
    BUILDING {
        bigint id PK
        varchar name
        varchar description
        int total_floors
    }
    
    FLOOR {
        bigint id PK
        bigint building_id FK
        int floor_number
        varchar name
    }
    
    ROOM {
        bigint id PK
        bigint floor_id FK
        varchar room_number
        varchar name
        varchar type
        int x_position
        int y_position
    }
    
    PERSON {
        bigint id PK
        bigint room_id FK
        varchar name
        varchar department
        varchar position
        varchar phone
    }
```

---

## 🛠 技术栈

| 层次 | 技术 |
|------|------|
| **Frontend** | Vue 3 + Vite + D3.js + Element Plus |
| **Backend** | Spring Boot 3.2 + MyBatis-Plus + JDK 17 |
| **Database** | H2 Embedded |
| **Infra** | Dockerfile 单容器启动 |

---

## 🚀 快速启动 (Docker)

1. 确保 Docker Desktop 已运行
2. 在项目同级目录执行：
```bash
docker build -t floorplan504 .
docker run --rm -p 8080:8080 floorplan504
```
3. 等待日志出现 `Tomcat started on port 8080`

---

## 🔗 服务地址

| 服务 | 地址 |
|------|------|
| **Frontend** | http://localhost:8080 |
| **Backend API** | http://localhost:8080/api |
| **Database** | H2 内嵌数据库，随服务自动初始化 |

---

## 📱 功能介绍

### 1. 楼栋/楼层选择
从左侧导航面板选择楼栋和楼层，系统自动加载对应的平面图数据。

### 2. D3.js 平面图展示（高级特性）
- **缩放/平移**：使用 `d3.zoom()` 支持 30%-300% 缩放 + 鼠标拖拽平移
- **SVG 渐变填充**：每种房型使用 `<linearGradient>` 渐变色
- **阴影/发光滤镜**：`<feDropShadow>` 投影 + `<feGaussianBlur>` 悬停发光
- **网格背景**：`<pattern>` 创建专业网格图案
- **进入动画**：`.transition().delay()` 级联动画效果
- **房间场景装饰**：办公桌、会议桌、沙发等象征性家具图形
- **工具栏**：放大/缩小/重置视图 + 实时缩放比例显示
- **统计面板**：实时显示房间总数和总面积

### 3. 房间穿透查询
点击任意房间，弹出详情弹窗展示：
- 房间基本信息（编号、类型、面积、坐标、尺寸）
- 入驻人员列表（姓名、职位、部门、电话、邮箱）

### 4. 人员信息展示
每位人员显示姓名首字母头像、职位、部门和联系方式。

---

## 📂 项目结构

```
平面图504/
├── README.md              # 项目文档
├── init.sql               # 数据库初始化脚本
├── backend/               # Spring Boot 后端
│   ├── pom.xml
│   ├── src/main/resources/schema.sql
│   ├── src/main/resources/data.sql
│   └── src/main/java/com/floorplan/
│       ├── controller/    # REST 控制器
│       ├── service/       # 业务逻辑层
│       ├── mapper/        # 数据访问层
│       ├── entity/        # 实体类
│       └── config/        # 配置类
└── frontend/              # Vue3 前端
    ├── package.json
    └── src/
        ├── api/           # API 调用封装
        ├── components/    # Vue 组件
        ├── views/         # 页面视图
        └── styles/        # 全局样式
```

---

## 🔧 专业工程实践

### 1. 日志系统
- 使用 SLF4J + Logback 标准日志框架
- 按模块分级记录日志，便于问题定位
- 生产环境日志输出到 stdout/stderr

### 2. 错误处理
- 全局异常处理器 `GlobalExceptionHandler`
- 前端统一错误提示（Element Plus Message）
- 参数校验失败返回友好提示

### 3. 数据校验
- 后端使用 Spring Validation 校验输入
- 前端使用 Axios 拦截器统一处理响应

### 4. 接口设计
- RESTful API 规范设计
- 统一响应格式 `Result<T>`
- CORS 跨域配置

### 5. 生产级特性清单

| 特性 | 状态 |
|------|------|
| ✅ 响应式布局 | 已实现 |
| ✅ 演示数据初始化 | H2 + schema.sql/data.sql |
| ✅ 模块化架构 | 分层设计 |
| ✅ 容器化部署 | 单 Dockerfile |
| ✅ UTF-8 编码 | 全链路支持中文 |
| ✅ 单端口访问 | 前端与 API 共用 8080 |

---

## 🌟 预置数据

系统包含以下演示数据：
- **2 栋楼**：科技创新大厦、行政服务中心  
- **5 个楼层**：各楼层含多个功能区域
- **33 个房间**：办公室、会议室、卫生间等
- **22 位人员**：含职位、部门、联系方式

---

## ❓ 常见问题

**Q: 首次启动很慢？**  
A: Maven 需要下载依赖，后续启动会使用缓存加速。

**Q: 中文显示乱码？**  
A: 已配置全链路 UTF-8，确保 `schema.sql` 和 `data.sql` 文件为 UTF-8 编码保存。

**Q: 端口被占用？**  
A: 修改 `docker run` 的端口映射，例如 `-p 18080:8080` 后访问 `http://localhost:18080`。

---

© 2026 平面图展示系统 - 基于 Vue3 + D3.js + Spring Boot
