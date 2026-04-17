# Calendar Todo Application

基于日历的 TODO 记录应用，支持多用户、标签管理、任务周期、统计等功能。

## 项目结构

```
brain/
├── apps/
│   ├── api/          # Spring Boot 后端
│   └── web/          # Vue3 前端
├── docs/             # 文档
└── specs/            # 需求规格
```

## 技术栈

### 前端
- Vue 3 + Composition API
- TypeScript
- Vite
- Tailwind CSS
- Sass
- Pinia (状态管理)
- Vue Router
- date-fns

### 后端
- Spring Boot
- Spring Security (JWT)
- Spring Data JPA
- MySQL
- Lombok

##快速开始

### 前端

```bash
cd apps/web
npm install
npm run dev
```

### 后端

```bash
cd apps/api
./mvnw spring-boot:run
```

## 环境变量

前端 `.env.development`:
```
VITE_API_BASE_URL=http://localhost:8080/api/v1
```