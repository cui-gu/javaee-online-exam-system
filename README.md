<div align="center">

# 📝 在线考试系统

### Online Examination System（JavaEE）

**一个基于 Spring MVC + MyBatis + Redis 的在线考试平台**

支持题库组卷、限时答题、AI 异步判题与成绩分析

[![Java](https://img.shields.io/badge/Java-17+-orange.svg)](https://www.oracle.com/java/)
[![Spring](https://img.shields.io/badge/Spring_MVC-5%2F6-green.svg)](https://spring.io/)
[![MySQL](https://img.shields.io/badge/MySQL-8.0-blue.svg)](https://www.mysql.com/)
[![Redis](https://img.shields.io/badge/Redis-7-red.svg)](https://redis.io/)
[![Python](https://img.shields.io/badge/Python-3.9+-yellow.svg)](https://www.python.org/)

[项目结构](#-项目结构一眼看全) • [功能介绍](#-主要功能) • [快速开始](#-快速开始) • [技术栈](#️-技术栈) • [文档](#-相关文档)

---

</div>

## 👋 写在前面

> 💡 **嗨！这是一份 JavaEE 课程设计项目。**
>
> 代码肯定还有不少可以打磨的地方，但主流程是完整能跑的：组卷、考试、AI 阅卷、成绩管理都串起来了 🙈
>
> 如果你也在做在线考试 / JavaEE 课设，希望这份仓库能给你一点参考！**能帮到你会特别开心** 😊

### 📦 项目包含

- ✅ **Java Web 主站源码** - Spring MVC + MyBatis + JSP
- ✅ **AI 判题微服务** - Flask + 大模型接口（默认兼容讯飞星火 Open API 形态）
- ✅ **数据库脚本** - 建库建表 + 演示账号 / 示例题目
- ✅ **Docker Compose** - 一键启动 MySQL + Redis
- ✅ **课设文档与演示** - 报告、PPT、演示视频都在 `docs/`（想先看效果的可以直接翻这里）

### 🌟 如果这个项目对你有帮助

- ⭐ **给个 Star** 支持一下
- 🔀 **Fork** 后自己改改玩玩
- 🐛 **提 Issue** 指出问题或建议
- 💬 **一起交流** 学习心得

---

## 📁 项目结构（一眼看全）

> 下面就是本仓库的**完整文件树**（到文件名），方便你快速定位每一块代码和文档在哪。

```text
.
├── .gitignore
├── README.md
├── docker-compose.yml                          # 一键启动 MySQL + Redis
│
├── docs/                                       # 📚 课设文档 / 演示材料
│   ├── AI判题模块使用介绍.docx
│   ├── JAVAee实验报告.doc
│   ├── 在线考试系统功能介绍.docx
│   ├── 在线考试系统项目汇报.pptx
│   ├── 数据库设计相关说明.docx
│   ├── 演示视频.mp4
│   ├── 需求分析.docx
│   └── 题目-在线考试系统.jpg
│
└── source/
    ├── ai-judge/                               # 🤖 AI 判题微服务（Flask）
    │   ├── .env.example                        # API Key 环境变量模板
    │   ├── chat_api_pro.py                     # 判题服务入口（/ping /grade）
    │   ├── chat模型接口示例.py                   # 接口调用示例（参考）
    │   └── requirements.txt
    │
    └── online-exam/                            # 🖥️ Java Web 主工程
        └── src/
            ├── main/
            │   ├── java/com/example/exam/
            │   │   ├── AppConfig.java
            │   │   ├── config/
            │   │   │   └── RedisConfig.java
            │   │   ├── controller/
            │   │   │   ├── AnalysisController.java
            │   │   │   ├── AuthController.java
            │   │   │   ├── DashboardController.java
            │   │   │   ├── ExamController.java
            │   │   │   ├── FileUploadController.java
            │   │   │   ├── GradeController.java
            │   │   │   ├── ProfileController.java
            │   │   │   ├── QuestionController.java
            │   │   │   ├── StudentExamController.java
            │   │   │   └── TestController.java
            │   │   ├── domain/
            │   │   │   ├── ExamAnswer.java
            │   │   │   ├── ExamAttempt.java
            │   │   │   ├── ExamInvigilateLog.java
            │   │   │   ├── ExamPaper.java
            │   │   │   ├── ExamPaperQuestion.java
            │   │   │   ├── QuestionBank.java
            │   │   │   ├── QuestionOption.java
            │   │   │   ├── Role.java
            │   │   │   ├── StudentProfile.java
            │   │   │   └── UserAccount.java
            │   │   ├── dto/
            │   │   │   ├── AiGradingRequest.java
            │   │   │   ├── AiJudgeRequest.java
            │   │   │   ├── CategoryErrorRateDTO.java
            │   │   │   ├── ExamAttemptDTO.java
            │   │   │   ├── ExamPageDTO.java
            │   │   │   ├── ExamPaperDTO.java
            │   │   │   ├── ExamSubmitRequest.java
            │   │   │   └── ScoreUpdateDTO.java
            │   │   ├── exception/
            │   │   │   └── GlobalExceptionHandler.java
            │   │   ├── listener/                # （预留目录）
            │   │   ├── mapper/
            │   │   │   ├── AnalysisMapper.java
            │   │   │   ├── ExamAnswerMapper.java
            │   │   │   ├── ExamAttemptMapper.java
            │   │   │   ├── ExamInvigilateLogMapper.java
            │   │   │   ├── ExamPaperMapper.java
            │   │   │   ├── ExamPaperQuestionMapper.java
            │   │   │   ├── QuestionBankMapper.java
            │   │   │   ├── StudentProfileMapper.java
            │   │   │   └── UserAccountMapper.java
            │   │   ├── service/
            │   │   │   ├── AiJudgeConsumer.java
            │   │   │   ├── AiJudgeQueueService.java
            │   │   │   ├── AnalysisService.java
            │   │   │   ├── ExamPaperService.java
            │   │   │   ├── ExamService.java
            │   │   │   ├── GradeService.java
            │   │   │   ├── QuestionService.java
            │   │   │   └── UserService.java
            │   │   └── support/
            │   │       ├── LocalDateTimeAdapter.java
            │   │       ├── RedisKeyBuilder.java
            │   │       ├── SecurityInterceptor.java
            │   │       └── SessionAttributes.java
            │   │
            │   ├── resources/
            │   │   ├── META-INF/
            │   │   │   ├── beans.xml
            │   │   │   └── persistence.xml
            │   │   ├── mybatis/
            │   │   │   ├── mybatis-config.xml
            │   │   │   ├── mapper/
            │   │   │   │   └── AnalysisMapper.xml
            │   │   │   └── mappers/
            │   │   │       ├── ExamAnswerMapper.xml
            │   │   │       ├── ExamAttemptMapper.xml
            │   │   │       ├── ExamInvigilateLogMapper.xml
            │   │   │       ├── ExamPaperMapper.xml
            │   │   │       ├── ExamPaperQuestionMapper.xml
            │   │   │       ├── QuestionBankMapper.xml
            │   │   │       ├── StudentProfileMapper.xml
            │   │   │       └── UserAccountMapper.xml
            │   │   ├── spring/
            │   │   │   ├── application-data.xml      # 主 Spring / MVC / Redis 配置
            │   │   │   └── applicationContext.xml
            │   │   └── sql/
            │   │       └── online_exam_schema.sql    # 建库建表 + 演示数据
            │   │
            │   └── webapp/
            │       ├── test-upload.html
            │       ├── META-INF/
            │       │   ├── context.xml               # JNDI 数据源（对齐 Docker MySQL）
            │       │   └── context.xml.example
            │       ├── assets/css/
            │       │   └── main.css
            │       ├── resources/
            │       │   ├── css/exam.css
            │       │   └── js/exam.js
            │       └── WEB-INF/
            │           ├── web.xml
            │           └── jsp/
            │               ├── analysis.jsp
            │               ├── dashboard.jsp
            │               ├── error.jsp
            │               ├── exam-detail.jsp
            │               ├── exam-form.jsp
            │               ├── exam-list.jsp
            │               ├── exam-result.jsp
            │               ├── exam-submit-success.jsp
            │               ├── exam-take.jsp
            │               ├── grade-management.jsp
            │               ├── login.jsp
            │               ├── paper-form.jsp
            │               ├── profile.jsp
            │               ├── question-form.jsp
            │               ├── question-list.jsp
            │               ├── record-detail.jsp
            │               ├── record-list.jsp
            │               ├── register.jsp
            │               └── includes/
            │                   ├── footer.jspf
            │                   ├── header.jspf
            │                   └── styles.css
            │
            └── test/
                ├── java/
                └── resources/spring/
```

> 💡 **提示**：`docs/` 里有实验报告、功能介绍、汇报 PPT 和演示视频；想先看界面效果，优先打开演示视频或功能介绍文档。

---

## 📋 项目简介

本系统是一个 **JavaEE 课程设计项目**，目标是搭一套能真正「考起来」的在线考试平台。

学生打开浏览器答题，老师在后台管题库、组卷、看成绩；主观题还会丢给 **AI 判题服务** 异步打分——**Redis 当队列，Flask 当阅卷员，Java Web 主站负责整场考试流程**。

题型覆盖：单选、多选、填空、简答、绘图（图片上传）。

---

## ✨ 主要功能

### 👩‍🎓 学生端

| 功能 | 说明 |
|------|------|
| 🔐 **注册 / 登录** | 学员账号注册与会话登录 |
| 👤 **个人中心** | 查看与维护个人资料 |
| 📝 **在线考试** | 限时答题、交卷 |
| 📊 **成绩与分析** | 查看成绩、错题与学习分析 |

### 🧑‍🏫 管理端

| 功能 | 说明 |
|------|------|
| 📚 **题库管理** | 题目增删改查 |
| 🧾 **组卷发布** | 组卷、设置时长 / 分值、发布试卷 |
| ✅ **成绩管理** | 查看作答、人工调分 |
| 📈 **数据统计** | 考试数据与错题分析 |
| 🤖 **AI 判题** | 主观题异步阅卷并回写分数 |

### 🔁 核心流程

**组卷发布 → 学生作答提交 → 客观题本地判分 / 主观题进 Redis 队列 → AI 服务阅卷回写 → 老师还可人工改分**

---

## 🛠️ 技术栈

<table>
<tr>
<td valign="top" width="33%">

### Web 主站
- ☕ **JDK 17+**
- 🌱 **Spring MVC**
- 🗄️ **MyBatis**
- 🌐 **JSP / JSTL**
- 📦 **Jakarta EE 6**（Tomcat 10+）

</td>
<td valign="top" width="33%">

### 数据与中间件
- 🐬 **MySQL 8**
- 🔴 **Redis 7**（缓存 + 判题队列）
- 🐳 **Docker Compose**

</td>
<td valign="top" width="33%">

### AI 判题
- 🐍 **Python 3.9+**
- 🔥 **Flask + flask-cors**
- 🤖 **大模型 Chat Completions**
- 🔗 **RestTemplate** 调用判题服务

</td>
</tr>
</table>

---

## 📦 环境要求

| 环境 | 版本要求 |
|------|---------|
| ☕ **JDK** | 17 或更高 |
| 🚀 **Tomcat** | 10+（Jakarta） |
| 🗄️ **MySQL** | 8.0+ |
| 🔴 **Redis** | 7+ |
| 🐍 **Python** | 3.9+ |
| 🐳 **Docker Desktop** | 推荐（一键起 MySQL / Redis） |
| 💻 **IDE** | IntelliJ IDEA / Eclipse |

---

## 🚀 快速开始

> 💡 **提示**：跟着下面做，一般就能把主站 + AI 判题跑起来！

### 📥 1. 克隆项目

```bash
git clone https://github.com/cui-gu/javaee-online-exam-system.git
cd javaee-online-exam-system
```

### 🐳 2. 启动 MySQL + Redis（推荐 Docker）

在项目根目录执行：

```bash
docker compose up -d
```

| 服务 | 地址 | 默认账号 |
|------|------|----------|
| MySQL | `localhost:3306` | 库 `online_exam` · 用户 `root` · 密码 `root123456` |
| Redis | `localhost:6379` | 无密码 |

首次启动会自动导入：  
`source/online-exam/src/main/resources/sql/online_exam_schema.sql`

```bash
docker compose ps          # 查看状态
docker compose down        # 停止（数据保留）
docker compose down -v     # 停止并清空数据卷（慎用）
```

> ⚠️ 若本机 3306 / 6379 被占用，先停掉冲突服务，或改 `docker-compose.yml` 端口映射，并同步改 JDBC 配置。

### ⚙️ 3. 核对主站配置

**数据库**（默认已对齐 Docker MySQL）：  
`source/online-exam/src/main/webapp/META-INF/context.xml`

- 用户：`root`
- 密码：`root123456`

**Redis**（默认本机无密码）：  
`source/online-exam/src/main/resources/spring/application-data.xml`

若使用带密码的云 Redis，按文件内注释打开 `password` 配置即可。

### 🔨 4. 部署 Java Web 主站

1. 用 IDEA 打开 `source/online-exam`
2. 配置 **Tomcat 10+**
3. 补齐依赖（Spring MVC、MyBatis、MySQL 驱动、Spring Data Redis / Lettuce、Jackson、Gson、JSTL 等）
4. 部署启动后访问（context path 以你的部署名为准）：

```text
http://localhost:8080/login
```

#### 👤 演示账号（脚本已内置）

| 用户名 | 密码 | 角色 |
|--------|------|------|
| `admin` | `admin123` | 管理员 |
| `student01` | `student123` | 学生 |

### 🤖 5. 启动 AI 判题服务

先到大模型开放平台申请 API Key，然后：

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

| 接口 | 作用 |
|------|------|
| `GET http://localhost:5001/ping` | 健康检查 |
| `POST http://localhost:5001/grade` | 判题接口（主站自动调用） |

> 🔒 **安全提示**：真实 API Key 请放环境变量或本地 `.env`（参考 `.env.example`），**不要写进代码仓库**。

### ✅ 6. 快速自检

1. `docker compose ps` → MySQL、Redis 为 Up  
2. 浏览器能打开登录页  
3. `http://localhost:5001/ping` 有响应  
4. 学生交卷后，主观题分数会异步回写（AI 服务 + Redis 都要在线）

---

## 🧩 不用 Docker 也可以

### MySQL

```bash
mysql -u root -p < source/online-exam/src/main/resources/sql/online_exam_schema.sql
```

然后把 `context.xml` 里的密码改成你自己的。

### Redis

本机启动 Redis，监听 `6379`：

- 无密码 → 保持当前 Spring 配置  
- 有密码 → 在 `application-data.xml` 按注释启用 `redisPassword`

---

## 🤖 AI 判题是怎么串起来的

1. 交卷后，待判答案推进 Redis List  
2. `AiJudgeConsumer` 定时弹出，拼好题干 / 标答 / 学生答  
3. 请求 Flask `/grade`：选择题本地比对，填空 / 简答走大模型  
4. 分数写回数据库；老师端仍可人工调整  

---

## 📚 相关文档

> 📂 **完整说明材料都在 `docs/` 目录**

| 文档 | 内容 |
|------|------|
| 📘 **需求分析.docx** | 需求说明 |
| 📗 **数据库设计相关说明.docx** | 库表设计说明 |
| 📙 **在线考试系统功能介绍.docx** | 功能介绍 |
| 📕 **AI判题模块使用介绍.docx** | AI 判题使用说明 |
| 📄 **JAVAee实验报告.doc** | 实验报告 |
| 📊 **在线考试系统项目汇报.pptx** | 项目汇报 PPT |
| 🎬 **演示视频.mp4** | 系统演示 |
| 🖼️ **题目-在线考试系统.jpg** | 课设题目截图 |

---

## 🔒 安全说明

> 🛡️ **本地开发方便 ≠ 生产可用**

- ✅ API Key 通过环境变量注入，仓库内仅为占位 / 示例
- ✅ Docker Compose 中的 MySQL 密码仅适合本地联调
- ✅ 建议生产环境使用更强密码，并通过私密配置管理敏感信息

---

## 💭 一些碎碎念

> 💬 **开发心得**

这套系统把「考试流程」和「AI 阅卷」拆成了 Java 主站 + Flask 服务两块，中间用 Redis 队列解耦。踩过配置坑、联调坑，也学到了不少工程化的小经验。

代码肯定还能再优雅一点。如果你发现 bug，或者有更好的实现方式，非常欢迎提 Issue / PR！

---

## 📄 许可证

本项目仅用于 **学习与教学交流**。

> ⚠️ **学术诚信提醒**
>
> - ✅ 欢迎学习和参考  
> - ✅ 可以 Fork 后自己改造  
> - ❌ 请不要直接抄袭当作自己的作业提交哦~ 😉

---

## 🤝 贡献

| 方式 | 说明 |
|------|------|
| 🐛 **发现 Bug** | 请提 [Issue](../../issues) |
| 💡 **改进建议** | 欢迎提 [Pull Request](../../pulls) |
| ⭐ **觉得有帮助** | 给个 Star 鼓励一下吧！ |

---

<div align="center">

### 🎉 如果这个项目对你有帮助，请给个 ⭐ Star 支持一下！

**一起学习，一起进步** 💪

**Happy Coding!** 🚀

</div>
