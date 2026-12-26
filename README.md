# 在线考试系统 📝

想搭一套能真正「考起来」的在线考试平台？这个项目就是干这个的。

学生打开浏览器就能答题，老师在后台管题库、组卷、看成绩；主观题还能丢给 **AI 判题服务** 异步打分——Redis 当队列，Flask 当阅卷员，Java Web 主站负责整场考试流程。

---

## 能做什么

| 角色 | 你会用到的功能 |
|------|----------------|
| 👩‍🎓 学生 | 注册登录、个人中心、限时考试、成绩与错题分析 |
| 🧑‍🏫 管理员 | 题库增删改、组卷发布、成绩复核 / 调分、考试数据统计 |

一条完整链路大概是这样：

**组卷发布 → 学生作答提交 → 客观题本地判分 / 主观题进 Redis 队列 → AI 服务阅卷回写 → 老师还能人工改分**

题型覆盖：单选、多选、填空、简答、绘图（图片上传）。

---

## 技术栈（一览）

| 模块 | 选型 |
|------|------|
| Web 主站 | Jakarta EE 6 · Spring MVC · JSP/JSTL · MyBatis |
| 数据 | MySQL 8 · Redis 7（缓存 + 判题队列） |
| AI 判题 | Python Flask + 大模型 Chat Completions（默认对接讯飞星火开放接口形态） |
| 建议环境 | JDK 17+ · Tomcat 10+ · Python 3.9+ · Docker Desktop |

---

## 仓库长什么样

```text
.
├── README.md
├── docker-compose.yml      # 一键起 MySQL + Redis
├── docs/                   # 实验报告、演示视频等说明性材料
└── source/
    ├── online-exam/        # Java Web 主工程
    └── ai-judge/           # AI 判题微服务
```

实验报告、功能说明、项目汇报 PPT、演示视频等，都放在 **`docs/`** 文件夹里，需要了解项目背景或演示效果时可以到那里翻阅。

---

## 5 分钟上手（推荐 Docker）

先准备好这些工具：

- Docker Desktop（跑 MySQL / Redis 最省事）
- JDK 17+、Tomcat 10+（Jakarta）
- Python 3.9+
- IntelliJ IDEA（或任意能部署 Tomcat 的 IDE）

下面所有命令都在**项目根目录**（有 `docker-compose.yml` 的那一层）执行。

### ① 启动 MySQL + Redis

```bash
docker compose up -d
```

起来之后本机端口是：

| 服务 | 地址 | 默认账号 |
|------|------|----------|
| MySQL | `localhost:3306` | 库 `online_exam` · 用户 `root` · 密码 `root123456` |
| Redis | `localhost:6379` | 无密码 |

第一次启动会自动导入建表脚本：  
`source/online-exam/src/main/resources/sql/online_exam_schema.sql`

想确认容器是否健康：

```bash
docker compose ps
```

> 如果 3306 / 6379 被本机服务占用，先停掉冲突进程，或改 `docker-compose.yml` 的端口映射，并同步改 JDBC 配置。

不用了可以：

```bash
docker compose down          # 停容器，数据还在
docker compose down -v       # 停容器并清空数据卷（慎用）
```

### ② 核对主站配置（一般不用改）

**数据库**（已对齐 Docker MySQL）：  
`source/online-exam/src/main/webapp/META-INF/context.xml`

- URL：`jdbc:mysql://localhost:3306/online_exam?...`
- 用户：`root`
- 密码：`root123456`

**Redis**（已对齐 Docker Redis，无密码）：  
`source/online-exam/src/main/resources/spring/application-data.xml`

如果以后换成带密码的云 Redis，按文件里的注释打开 `password` 配置即可。

### ③ 部署 Java Web

1. 用 IDEA 打开 `source/online-exam`
2. 配置 Tomcat 10，补齐依赖（Spring MVC、MyBatis、MySQL 驱动、Spring Data Redis / Lettuce、Jackson、Gson、JSTL 等）
3. 部署启动后访问登录页，例如：

```text
http://localhost:8080/login
```

（具体路径以你设置的 context path 为准。）

演示账号（脚本已内置）：

| 用户名 | 密码 | 角色 |
|--------|------|------|
| `admin` | `admin123` | 管理员 |
| `student01` | `student123` | 学生 |

### ④ 启动 AI 判题服务

先到大模型开放平台申请 API Key（本服务默认兼容讯飞星火 Open API 形态），然后：

**Windows PowerShell**

```powershell
cd source/ai-judge
python -m venv .venv
.\.venv\Scripts\Activate.ps1
pip install -r requirements.txt

$env:SPARK_API_KEY="Bearer 你的APIKey"
python chat_api_pro.py
```

**Linux / macOS**

```bash
cd source/ai-judge
python3 -m venv .venv
source .venv/bin/activate
pip install -r requirements.txt

export SPARK_API_KEY="Bearer 你的APIKey"
python chat_api_pro.py
```

服务起来后：

| 接口 | 作用 |
|------|------|
| `GET http://localhost:5001/ping` | 健康检查，应返回 `{"status":"ok"}` |
| `POST http://localhost:5001/grade` | 判题接口（主站会自动调用） |

环境变量模板见：`source/ai-judge/.env.example`  
请把真实 Key 放在环境变量或本地 `.env` 里，**不要写进代码仓库**。

### ⑤ 快速自检

1. `docker compose ps` → MySQL、Redis 都是 Up  
2. 浏览器能打开登录页  
3. `http://localhost:5001/ping` 有响应  
4. 用学生账号交一份卷，主观题分数会异步回写（AI 服务 + Redis 都要在线）

---

## 不用 Docker 也可以

### MySQL

本机装好 MySQL 8 后导入：

```bash
mysql -u root -p < source/online-exam/src/main/resources/sql/online_exam_schema.sql
```

再把 `context.xml` 里的密码改成你自己的。

### Redis

本机启动 Redis，监听 `6379`：

- 无密码 → 保持当前 Spring 配置即可  
- 有密码 → 在 `application-data.xml` 按注释启用 `redisPassword`

---

## AI 判题是怎么串起来的

1. 交卷后，待判答案推进 Redis List  
2. `AiJudgeConsumer` 定时弹出，拼好题干 / 标答 / 学生答  
3. 请求 Flask `/grade`：选择题本地比对，填空 / 简答走大模型  
4. 分数写回数据库；老师端仍可人工调整  

---

## 小提示

- `docker-compose.yml` 里的 MySQL 密码只适合本地玩，别直接拿去上生产  
- API Key、真实账号密码请走环境变量或本地私密配置  
- 想看报告、PPT、演示视频 → 去 **`docs/`** 文件夹  

玩得开心，有问题欢迎提 Issue～ 🚀
