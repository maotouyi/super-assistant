# super-assistant

同一目录下包含后端（Spring Boot）与前端（Vue3 + Vite + Element Plus）。

## 一、目录结构

- `src/`：后端源码（Java）
- `pom.xml`：后端 Maven 配置
- `frontend/`：前端工程（Vue3）
  - `src/api`：接口封装
  - `src/views`：页面（笔记、书签、日程、英语占位）
  - `src/router`：路由配置

---

## 二、后端启动

### 1) 初始化数据库

执行：

- `src/main/resources/sql/init.sql`

### 2) 修改配置

编辑 `src/main/resources/application.yml`：

- `spring.datasource.url`
- `spring.datasource.username`
- `spring.datasource.password`
- `app.bark.enabled`
- `app.bark.key`

### 3) 启动

```bash
mvn spring-boot:run
```

后端默认端口：`8080`

---

## 三、前端启动

进入前端目录安装依赖并启动：

```bash
cd frontend
npm install
npm run dev
```

前端默认地址：`http://localhost:5173`

前端通过 `src/api/http.js` 中的 `baseURL` 访问后端：

- `http://localhost:8080`

---

## 四、当前已实现模块

### 后端 API

- 笔记分类：`GET/POST/PUT/DELETE /api/notes/categories`
- 笔记：`GET /api/notes`、`GET /api/notes/{id}`、`POST/PUT/DELETE /api/notes`
- 书签分类：`GET/POST/PUT/DELETE /api/bookmarks/categories`
- 书签：`GET /api/bookmarks`、`POST/PUT/DELETE /api/bookmarks`
- 日程：`GET/POST/PUT /api/schedules`、`PUT /api/schedules/{id}/status`

### 前端页面

- `/notes`：笔记管理
- `/bookmarks`：书签管理
- `/schedules`：日程管理
- `/english`：英语学习占位页

---

## 五、Bark 定时任务

已实现定时检查：每天 `08:00, 13:00, 18:00, 23:00`。

当日 `status=0` 的待办数量 > 0 时触发 Bark 推送。
