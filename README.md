# 大学成绩管理系统

> 江西理工大学 工业软件学院 · 《Java Web 应用》课程设计
> 技术栈：Spring Boot 4.2.1 + MyBatis-Plus 3.5.19 + MySQL + JWT + Vue 3 + Vite 7 + Element Plus + ECharts

大学成绩管理系统面向高校教务管理场景，围绕“基础数据—教学班—选课名单—成绩录入—审核发布—统计查询”的完整业务链路，提供**教务管理员、任课教师、学生**三类角色的一体化 Web 应用。

## 一、功能概览

| 角色 | 主要功能 |
| --- | --- |
| 教务管理员 | 数据看板（学院成绩概况、等级分布）、学院/专业/班级/学生/教师/课程/学期管理（含按课程配置平时与期末成绩比例）、教学班管理与选课名单、成绩审核（通过/驳回）、成绩查询、通知公告、操作日志、账号管理 |
| 任课教师 | 教师工作台、我的教学班、成绩录入（按课程设置的比例自动计算总评、等级、绩点）、保存草稿、提交审核、撤回重审、查看驳回意见、公告查看 |
| 学生 | 成绩概览（GPA、加权平均分、班级排名、专业排名、学期趋势）、我的成绩、电子成绩单（可打印）、通知公告、个人信息与修改密码 |

### 成绩业务规则

- 总评成绩 = 平时成绩 × 平时比例 + 期末成绩 × 期末比例，保留 1 位小数；
- 默认平时 30% + 期末 70%，教务管理员可在“课程管理”中按课程修改成绩比例，两者均限制在 0–100 且合计必须为 100%；修改后新保存的成绩按新比例计算，该课程草稿和已驳回成绩自动重算，已提交、已发布成绩保持不变；
- 等级划分：优秀（≥90）、良好（80–89.9）、中等（70–79.9）、及格（60–69.9）、不及格（<60）；
- 绩点换算：90→4.0，85→3.7，82→3.3，78→3.0，75→2.7，72→2.3，68→2.0，64→1.5，60→1.0，60 分以下→0；
- 成绩状态机：`DRAFT（草稿）→ SUBMITTED（待审核）→ PUBLISHED（已发布）`；审核驳回后为 `REJECTED`，教师修改后可再次提交；已发布成绩可由管理员撤回为草稿。

## 二、技术栈

| 层次 | 技术选型 |
| --- | --- |
| 后端框架 | Spring Boot 4.2.1（Java 21）、Spring MVC、Bean Validation、AspectJ |
| 持久层 | MyBatis-Plus 3.5.19、MySQL 5.7 / 8.0、HikariCP |
| 安全认证 | JWT（jjwt 0.13.0）+ BCrypt（spring-security-crypto）密码加密 + 角色权限拦截 |
| 前端框架 | Vue 3.5、Vite 7.3、Vue Router 4.6、Pinia 3.0 |
| 前端组件 | Element Plus 2.14、ECharts 5.6、Axios 1.22 |
| 部署运维 | Docker 多阶段构建、Nginx 反向代理、Docker Compose |

## 三、项目目录结构

```
grade-management-system/
├── backend/                     # Spring Boot 后端工程
│   ├── src/main/java/com/jxust/grade/
│   │   ├── common/              # 统一响应、异常处理、JWT 工具、成绩计算、权限注解
│   │   ├── config/              # Web、拦截器、MyBatis-Plus 配置
│   │   ├── controller/          # 15 个 REST 控制器
│   │   ├── dto/ vo/             # 请求参数与响应视图对象
│   │   ├── entity/              # 13 个实体类
│   │   ├── mapper/              # MyBatis-Plus Mapper 接口
│   │   ├── service/             # 16 个业务服务类
│   │   └── aspect/              # 操作日志切面
│   ├── src/main/resources/
│   │   ├── mapper/              # XML 映射文件
│   │   └── application.yml      # 配置文件
│   ├── Dockerfile
│   └── pom.xml
├── frontend/                    # Vue 3 前端工程
│   ├── src/
│   │   ├── api/                 # Axios 封装与接口定义
│   │   ├── components/          # 通用组件（指标卡、图表容器）
│   │   ├── layout/              # 主布局与侧边栏菜单
│   │   ├── router/              # 路由与守卫
│   │   ├── stores/              # Pinia 状态
│   │   ├── styles/              # 全局样式
│   │   ├── utils/               # 格式化工具
│   │   └── views/               # 登录注册、管理员/教师/学生业务页面
│   ├── Dockerfile
│   ├── nginx.conf
│   └── package.json
├── sql/
│   ├── 01_schema.sql            # 建表脚本（13 张表）
│   └── 02_init_data.sql         # 测试数据（多角色、多专业、多班级、多课程全流程业务数据）
├── docker-compose.yml           # 一键部署编排
└── README.md
```

## 四、快速开始

### 方式一：Docker Compose 一键部署（推荐）

要求：已安装 Docker（24+）与 Docker Compose v2。

```bash
# 在项目根目录执行
docker compose up -d --build

# 查看容器状态（grade-mysql 显示 healthy，grade-backend 与 grade-frontend 显示 running）
docker compose ps

# 查看后端启动日志
docker compose logs -f backend
```

启动后访问：

- 前端页面：<http://localhost>
- 后端接口：<http://localhost:8080/api>

> MySQL 容器首次启动会自动执行 `sql/01_schema.sql` 与 `sql/02_init_data.sql`，完成建表与测试数据导入（约需 30–60 秒）。
> 如需重置数据库：`docker compose down -v && docker compose up -d`。

### 方式二：本地开发运行

环境要求：JDK 21+、Maven 3.9+、Node.js 20+、MySQL 5.7 / 8.0。

```bash
# 1. 导入数据库
mysql -uroot -p < sql/01_schema.sql
mysql -uroot -p < sql/02_init_data.sql

# 2. 启动后端（默认连接 127.0.0.1:3306，root/123456，可通过环境变量覆盖）
cd backend
mvn -DskipTests package
java -jar target/grade-management-system-1.0.0.jar

# 3. 启动前端（Vite 已配置 /api 代理到 127.0.0.1:8080）
cd frontend
npm install
npm run dev
```

前端开发地址：<http://localhost:5173>

后端支持的环境变量：`SERVER_PORT`、`DB_HOST`、`DB_PORT`、`DB_NAME`、`DB_USERNAME`、`DB_PASSWORD`、`JWT_SECRET`。

## 五、演示账号

| 角色 | 账号 | 密码 | 说明 |
| --- | --- | --- | --- |
| 教务管理员 | `admin` | `admin123` | 陈立，教务管理员 |
| 教务管理员 | `jwc` | `123456` | 教务处工作人员 |
| 任课教师 | `t2002` | `123456` | 王芳，副教授，讲授《操作系统》（当前学期空白待录） |
| 任课教师 | `t2007` | `123456` | 赵磊，教授，讲授《计算机网络》（含驳回意见待修改） |
| 任课教师 | `t2012` | `123456` | 孙丽，副教授，讲授《Web前端开发技术》（已录满草稿） |
| 学生 | `20240309` | `123456` | 杜嘉豪，软工2401，加权第一 |
| 学生 | `20240301` | `123456` | 彭诗雨，软工2401 |

> 教师账号为 `t2001`–`t2012`，学生账号为各学号，初始密码均为 `123456`。

> 答辩演示“调整成绩比例”：`admin` 登录 → 课程管理 → 搜索并编辑《操作系统》→ 将平时占比由 30 改为 40（期末自动变为 60）→ 保存；再用 `t2002` 登录 → 我的教学班 → 《操作系统》→ 录入平时 80、期末 90，页面与保存后的总评均为 86.0（良好，绩点 3.7）。演示后可在课程管理中将比例改回 30/70。

## 六、测试数据说明

- 13 张数据表：`sys_user`、`department`、`major`、`class_info`、`student`、`teacher`、`semester`、`course`、`course_offering`、`enrollment`、`grade`、`sys_notice`、`operation_log`；
- 5 个二级学院、7 个专业、12 个班级、144 名学生、12 名教师、20 门课程、3 个学期、26 个教学班、708 条选课与成绩记录；
- 当前学期为 `2026-2027学年第一学期`，教学班覆盖草稿（未录、录入中、已录满）、待审核、已驳回、已发布五种成绩状态，便于演示成绩录入、提交、审核、驳回重提、撤回、发布、查询、统计的全流程。

## 七、接口与响应规范

- 统一响应格式：`{ "code": 200, "message": "success", "data": ... }`；
- 分页响应：`{ "records": [], "total": 0, "size": 10, "current": 1, "pages": 0 }`；
- 认证方式：登录成功返回 JWT 令牌，后续请求头携带 `Authorization: Bearer <token>`；
- 接口分组：`/api/auth`、`/api/users`、`/api/departments`、`/api/majors`、`/api/classes`、`/api/students`、`/api/teachers`、`/api/courses`、`/api/semesters`、`/api/offerings`、`/api/enrollments`、`/api/grades`、`/api/stats`、`/api/notices`、`/api/logs`，详见设计报告 3.2.1 节接口设计。

## 八、文档与交付物

- `Java Web课程设计报告-大学成绩管理系统-李政.docx`：课程设计报告（按模板撰写）；
- `AI使用说明与对话记录-李政.md`：AI 工具使用说明与关键对话记录；
- `GitHub上传与Docker演示指导.md`：源码上传 GitHub 与 Docker 部署演示操作步骤。