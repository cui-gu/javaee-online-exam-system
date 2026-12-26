-- 在线考试系统核心数据库结构
-- MySQL 8.x，字符集统一使用 utf8mb4

DROP DATABASE IF EXISTS online_exam;
CREATE DATABASE online_exam CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE online_exam;

-- 1. 用户与角色
CREATE TABLE user_account (
    id              BIGINT UNSIGNED PRIMARY KEY AUTO_INCREMENT,
    username        VARCHAR(64)    NOT NULL UNIQUE,
    password_hash   VARCHAR(128)   NOT NULL,
    role            ENUM('STUDENT','ADMIN') NOT NULL DEFAULT 'STUDENT',
    status          TINYINT        NOT NULL DEFAULT 1 COMMENT '1=启用,0=禁用',
    level           VARCHAR(32)    DEFAULT NULL,
    last_login      DATETIME       DEFAULT NULL,
    created_at      DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_user_role (role)
) ENGINE=InnoDB COMMENT='用户账号表';

CREATE TABLE student_profile (
    user_id         BIGINT UNSIGNED PRIMARY KEY,
    real_name       VARCHAR(64)    NOT NULL,
    gender          TINYINT        DEFAULT NULL COMMENT '0女1男',
    grade           VARCHAR(32)    DEFAULT NULL,
    avatar          VARCHAR(255)   DEFAULT NULL,
    preferences     JSON           DEFAULT NULL COMMENT '题型/难度偏好',
    stats_json      JSON           DEFAULT NULL COMMENT '学习画像/个性化数据',
    FOREIGN KEY (user_id) REFERENCES user_account(id) ON DELETE CASCADE
) ENGINE=InnoDB COMMENT='学员扩展资料';

-- 2. 题库
CREATE TABLE question_bank (
    id              BIGINT UNSIGNED PRIMARY KEY AUTO_INCREMENT,
    category        VARCHAR(64)    NOT NULL,
    difficulty      ENUM('EASY','MEDIUM','HARD') NOT NULL,
    question_type   ENUM('SINGLE','MULTI','FILL','SHORT','DRAWING') NOT NULL,
    stem            TEXT           NOT NULL,
    options_json    JSON           DEFAULT NULL COMMENT '选择题选项',
    answer_json     JSON           NOT NULL COMMENT '标准答案结构，供AI判题使用',
    analysis        TEXT           DEFAULT NULL,
    creator_id      BIGINT UNSIGNED NOT NULL,
    status          TINYINT        NOT NULL DEFAULT 1,
    created_at      DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_question_cat (category, difficulty, question_type),
    INDEX idx_question_creator (creator_id),
    FOREIGN KEY (creator_id) REFERENCES user_account(id)
) ENGINE=InnoDB COMMENT='题库';

-- 3. 试卷与组卷
CREATE TABLE exam_paper (
    id              BIGINT UNSIGNED PRIMARY KEY AUTO_INCREMENT,
    title           VARCHAR(128)   NOT NULL,
    description     TEXT           DEFAULT NULL,
    total_score     DECIMAL(6,2)   NOT NULL,
    duration_minutes INT           NOT NULL,
    start_time      DATETIME       DEFAULT NULL,
    end_time        DATETIME       DEFAULT NULL,
    publish_status  ENUM('DRAFT','PUBLISHED','CLOSED') NOT NULL DEFAULT 'DRAFT',
    creator_id      BIGINT UNSIGNED NOT NULL,
    created_at      DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_paper_status (publish_status),
    FOREIGN KEY (creator_id) REFERENCES user_account(id)
) ENGINE=InnoDB COMMENT='试卷信息';

CREATE TABLE exam_paper_question (
    id              BIGINT UNSIGNED PRIMARY KEY AUTO_INCREMENT,
    paper_id        BIGINT UNSIGNED NOT NULL,
    question_id     BIGINT UNSIGNED NOT NULL,
    score           DECIMAL(5,2)   NOT NULL DEFAULT 1,
    order_no        INT            NOT NULL,
    UNIQUE KEY uk_paper_question (paper_id, question_id),
    INDEX idx_paper_order (paper_id, order_no),
    FOREIGN KEY (paper_id) REFERENCES exam_paper(id) ON DELETE CASCADE,
    FOREIGN KEY (question_id) REFERENCES question_bank(id)
) ENGINE=InnoDB COMMENT='试卷-题目关联';

-- 4. 考试过程
CREATE TABLE exam_attempt (
    id              BIGINT UNSIGNED PRIMARY KEY AUTO_INCREMENT,
    paper_id        BIGINT UNSIGNED NOT NULL,
    user_id         BIGINT UNSIGNED NOT NULL,
    status          ENUM('NOT_START','IN_PROGRESS','FINISHED','CANCELLED') NOT NULL DEFAULT 'NOT_START',
    start_time      DATETIME       DEFAULT NULL,
    submit_time     DATETIME       DEFAULT NULL,
    total_score     DECIMAL(6,2)   DEFAULT 0,
    ai_score        DECIMAL(6,2)   DEFAULT 0,
    manual_adjust   DECIMAL(6,2)   DEFAULT 0,
    feedback        TEXT           DEFAULT NULL,
    created_at      DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_attempt (paper_id, user_id),
    INDEX idx_attempt_user (user_id, status),
    FOREIGN KEY (paper_id) REFERENCES exam_paper(id),
    FOREIGN KEY (user_id) REFERENCES user_account(id)
) ENGINE=InnoDB COMMENT='考试参与记录';

CREATE TABLE exam_answer (
    id              BIGINT UNSIGNED PRIMARY KEY AUTO_INCREMENT,
    attempt_id      BIGINT UNSIGNED NOT NULL,
    question_id     BIGINT UNSIGNED NOT NULL,
    question_type   ENUM('SINGLE','MULTI','FILL','SHORT','DRAWING') NOT NULL,
    user_answer_json JSON          NOT NULL,
    ai_result_json  JSON           DEFAULT NULL COMMENT 'AI返回的判题细节',
    ai_score        DECIMAL(5,2)   DEFAULT 0,
    is_correct      TINYINT        DEFAULT NULL,
    final_score     DECIMAL(5,2)   DEFAULT 0,
    judge_source    ENUM('AI','MANUAL') DEFAULT 'AI',
    judge_reason    VARCHAR(255)   DEFAULT NULL,
    created_at      DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_answer (attempt_id, question_id),
    INDEX idx_answer_question (question_id),
    FOREIGN KEY (attempt_id) REFERENCES exam_attempt(id) ON DELETE CASCADE,
    FOREIGN KEY (question_id) REFERENCES question_bank(id)
) ENGINE=InnoDB COMMENT='考生作答以及判题结果';

CREATE TABLE exam_invigilate_log (
    id              BIGINT UNSIGNED PRIMARY KEY AUTO_INCREMENT,
    attempt_id      BIGINT UNSIGNED NOT NULL,
    event_type      VARCHAR(64)    NOT NULL COMMENT '如切屏、网络异常',
    event_detail    VARCHAR(255)   DEFAULT NULL,
    occurred_at     DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_invigilate_attempt (attempt_id, occurred_at),
    FOREIGN KEY (attempt_id) REFERENCES exam_attempt(id) ON DELETE CASCADE
) ENGINE=InnoDB COMMENT='考试监考事件';

-- 5. 个性化推荐与系统配置
CREATE TABLE recommendation_record (
    id              BIGINT UNSIGNED PRIMARY KEY AUTO_INCREMENT,
    user_id         BIGINT UNSIGNED NOT NULL,
    paper_id        BIGINT UNSIGNED NOT NULL,
    reason          VARCHAR(255)   DEFAULT NULL,
    created_at      DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_recommend_user (user_id, created_at DESC),
    FOREIGN KEY (user_id) REFERENCES user_account(id),
    FOREIGN KEY (paper_id) REFERENCES exam_paper(id)
) ENGINE=InnoDB COMMENT='推荐试卷记录';

CREATE TABLE system_config (
    config_key      VARCHAR(64) PRIMARY KEY,
    config_value    VARCHAR(512) NOT NULL,
    remark          VARCHAR(255) DEFAULT NULL,
    updated_at      DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB COMMENT='系统配置项';

-- 6. 常用视图（示例）
CREATE OR REPLACE VIEW v_exam_score_summary AS
SELECT ea.id AS attempt_id,
       ea.paper_id,
       ea.user_id,
       ea.total_score,
       ea.ai_score,
       (ea.ai_score + ea.manual_adjust) AS final_total,
       ep.title
FROM exam_attempt ea
JOIN exam_paper ep ON ea.paper_id = ep.id;

-- ========================
-- 初始化示例数据，便于联调
-- ========================
INSERT INTO user_account (id, username, password_hash, role, status, level)
VALUES
    (1, 'admin', '{noop}admin123', 'ADMIN', 1, NULL),
    (2, 'student01', '{noop}student123', 'STUDENT', 1, 'C1')
ON DUPLICATE KEY UPDATE username = VALUES(username);
INSERT INTO user_account (id, username, password_hash, role, status, level)
VALUES
    (3, 'admin01', '{noop}admin123', 'ADMIN', 1, NULL),
    (4, 'admin02', '{noop}admin123', 'ADMIN', 1, NULL),
    (5, 'admin03', '{noop}admin123', 'ADMIN', 1, NULL),
    (6, 'admin04', '{noop}admin123', 'ADMIN', 1, NULL)
ON DUPLICATE KEY UPDATE username = VALUES(username);
INSERT INTO user_account (id, username, password_hash, role, status, level)
VALUES
    (7, 'student02', '{noop}student123', 'STUDENT', 1, 'C1'),
    (8, 'student03', '{noop}student123', 'STUDENT', 1, 'C2'),
    (9, 'student04', '{noop}student123', 'STUDENT', 1, 'C3'),
    (10, 'student05', '{noop}student123', 'STUDENT', 1, 'C1')
ON DUPLICATE KEY UPDATE username = VALUES(username);

INSERT INTO student_profile (user_id, real_name, gender, grade)
VALUES (2, '张三', 1, '大三')
ON DUPLICATE KEY UPDATE real_name = VALUES(real_name);
INSERT INTO student_profile (user_id, real_name, gender, grade, avatar, preferences, stats_json)
VALUES
    (7, '李四', 1, '大二', 'https://example.com/path/to/avatar2.png',
     '{"theme": "light", "notifications": {"push": true, "email": true}}',
     '{"average_score": 85.2, "attendance_rate": 0.95, "last_active_date": "2025-12-18", "late_submissions": 3, "completed_courses": 10, "total_exams_taken": 22, "assignments_submitted": 50, "total_study_time_hours": 320}'),

    (8, '王五', 1, '大一', 'https://example.com/path/to/avatar3.png',
     '{"theme": "dark", "notifications": {"push": true, "email": false}}',
     '{"average_score": 90.1, "attendance_rate": 0.99, "last_active_date": "2025-12-20", "late_submissions": 1, "completed_courses": 5, "total_exams_taken": 15, "assignments_submitted": 40, "total_study_time_hours": 250}'),

    (9, '赵六', 1, '大四', 'https://example.com/path/to/avatar4.png',
     '{"theme": "light", "notifications": {"push": false, "email": false}}',
     '{"average_score": 82.5, "attendance_rate": 0.92, "last_active_date": "2025-12-17", "late_submissions": 5, "completed_courses": 15, "total_exams_taken": 30, "assignments_submitted": 65, "total_study_time_hours": 450}'),

    (10, '孙七', 1, '大三', 'https://example.com/path/to/avatar5.png',
     '{"theme": "dark", "notifications": {"push": true, "email": true}}',
     '{"average_score": 89.8, "attendance_rate": 0.97, "last_active_date": "2025-12-19", "late_submissions": 0, "completed_courses": 11, "total_exams_taken": 26, "assignments_submitted": 58, "total_study_time_hours": 380}');

INSERT INTO question_bank (id, category, difficulty, question_type, stem, options_json, answer_json, analysis, creator_id)
VALUES
    (1001, 'Java 基础', 'EASY', 'SINGLE', 'Java 语言的口号是？',
     '{"A": "Write Once, Run Anywhere", "B": "Learn Once, Code Everywhere", "C": "One JVM Per Device", "D": "Compile Once, Run Twice"}',
     '{"correct_answer": ["A"], "score": 2}',
     '强调跨平台能力。', 1),
    (1002, 'Java 集合', 'MEDIUM', 'MULTI', '以下哪些属于 Java 集合框架中的接口？',
     '{"A": "List", "B": "Map", "C": "Queue", "D": "Thread"}',
     '{"correct_answer": ["A", "B", "C"], "score": 3}',
     'List/Map/Queue 都是核心接口。', 1),
    (1003, '并发编程', 'HARD', 'SHORT', '简述 synchronized 关键字的两种常见使用方式。',
     NULL,
     '{"key_points": ["修饰代码块", "修饰方法"], "score": 5}',
     '考察对同步机制的理解。', 1),
    (1004, 'Java 基础', 'EASY', 'SINGLE', '下列哪个不是 Java 的基本数据类型？',
     '{"A": "int", "B": "float", "C": "String", "D": "char"}',
     '{"correct_answer": ["C"], "score": 2}',
     'String 是一个对象，而不是基本数据类型。', 1),
    (1005, 'Java 基础', 'EASY', 'FILL', 'Java 中用于定义常量的关键字是 ________。',
     NULL,
     '{"correct_answer": ["final"], "score": 2}',
     'final 关键字用于声明常量。', 1),
    (1006, 'Java 基础', 'MEDIUM', 'SHORT', '请解释 Java 中的 `==` 和 `equals()` 方法的区别。',
     NULL,
     '{"key_points": ["基本类型比较值", "引用类型比较地址", "equals默认比较地址", "equals可被重写"], "score": 5}',
     '这是 Java 面试中的经典问题，考察对对象和值的理解。', 1),
    (1007, 'Java 集合', 'MEDIUM', 'SINGLE', '关于 `ArrayList` 和 `LinkedList` 的说法，哪个是正确的？',
     '{"A": "ArrayList 查询快，增删慢", "B": "LinkedList 查询快，增删慢", "C": "两者查询和增删速度都差不多", "D": "ArrayList 基于链表实现"}',
     '{"correct_answer": ["A"], "score": 3}',
     'ArrayList 基于动态数组，适合随机访问；LinkedList 基于双向链表，适合频繁插入和删除。', 1),
    (1008, 'Java 集合', 'HARD', 'MULTI', '`HashMap` 在 JDK 1.8 中引入了哪些优化？',
     '{"A": "红黑树", "B": "尾插法", "C": "扩容机制优化", "D": "全部线程安全"}',
     '{"correct_answer": ["A", "B", "C"], "score": 4}',
     'JDK 1.8 对 HashMap 进行了重要性能优化，但它仍然是线程不安全的。', 1),
    (1009, '并发编程', 'MEDIUM', 'FILL', '在 Java 中，实现多线程可以通过继承 ________ 类或实现 ________ 接口。',
     NULL,
     '{"correct_answer": ["Thread", "Runnable"], "score": 3}',
     '这是实现 Java 多线程的两种基本方式。', 1),
    (1010, '并发编程', 'HARD', 'SHORT', '简述 `volatile` 关键字的作用。',
     NULL,
     '{"key_points": ["保证可见性", "禁止指令重排序"], "score": 5}',
     'volatile 是 Java 并发中一个非常重要的关键字。', 1),
    (1011, 'JVM', 'MEDIUM', 'SINGLE', 'Java 虚拟机内存模型中，哪个区域是线程私有的？',
     '{"A": "堆 (Heap)", "B": "方法区 (Method Area)", "C": "程序计数器 (PC Register)", "D": "运行时常量池"}',
     '{"correct_answer": ["C"], "score": 3}',
     '程序计数器、虚拟机栈和本地方法栈是线程私有的。', 1),
    (1012, 'JVM', 'HARD', 'SHORT', '请描述一下 JVM 的垃圾回收机制（GC）。',
     NULL,
     '{"key_points": ["分代回收", "标记-清除", "标记-整理", "复制算法", "GC Roots"], "score": 6}',
     '考察对 JVM 内存管理核心的理解。', 1),
    (1013, 'Spring 框架', 'EASY', 'SINGLE', 'Spring 框架的核心思想是？',
     '{"A": "AOP 和 MVC", "B": "IoC 和 AOP", "C": "ORM 和 JDBC", "D": "Servlet 和 JSP"}',
     '{"correct_answer": ["B"], "score": 2}',
     '控制反转（IoC）和面向切面编程（AOP）是 Spring 的两大核心。', 1),
    (1014, 'Spring 框架', 'MEDIUM', 'MULTI', '以下哪些是 Spring Boot 的核心特性？',
     '{"A": "自动配置", "B": "起步依赖 (Starters)", "C": "无需 XML 配置", "D": "内嵌服务器"}',
     '{"correct_answer": ["A", "B", "C", "D"], "score": 4}',
     '这些都是 Spring Boot 简化开发的关键特性。', 1),
    (1015, 'Spring 框架', 'HARD', 'SHORT', '简述 Spring MVC 的请求处理流程。',
     NULL,
     '{"key_points": ["DispatcherServlet", "HandlerMapping", "HandlerAdapter", "Controller", "ModelAndView", "ViewResolver"], "score": 6}',
     '考察对 Spring MVC 核心工作原理的掌握。', 1),
    (1016, '数据库', 'MEDIUM', 'FILL', 'SQL 中用于删除表中所有数据的命令是 `DELETE FROM table_name` 或 ________ `TABLE table_name`。',
     NULL,
     '{"correct_answer": ["TRUNCATE"], "score": 3}',
     'DELETE 是 DML，逐行删除，会触发表上定义的触发器；TRUNCATE 是 DDL，直接删除整个表的数据页，速度快且不触发触发器。', 1),
    (1017, '数据库', 'HARD', 'SHORT', '什么是数据库索引？使用索引有什么优点和缺点？',
     NULL,
     '{"key_points": ["提高查询速度", "降低写操作速度", "占用存储空间"], "score": 5}',
     '考察对数据库性能优化核心概念的理解。', 1),
    (1018, '设计模式', 'HARD', 'DRAWING', '请绘制一个经典的单例模式（Singleton Pattern）的 UML 类图。',
     NULL,
     '{"key_points": ["私有构造函数", "静态私有实例", "公有静态获取方法"], "score": 8}',
     '考察对基础设计模式的掌握和 UML 绘图能力。', 1),
    (1019, '系统架构', 'HARD', 'DRAWING', '请画出一个简单的 MVC 架构图，并标明 Model、View、Controller 之间的交互关系。',
     NULL,
     '{"key_points": ["Controller处理请求", "Model处理业务逻辑", "View渲染数据", "数据流向正确"], "score": 8}',
     '考察对经典 Web 架构的理解。', 1),
    (1020, 'Java 基础', 'EASY', 'MULTI', '下列哪些是 Java 中的访问控制符？',
     '{"A": "public", "B": "private", "C": "final", "D": "protected"}',
     '{"correct_answer": ["A", "B", "D"], "score": 3}',
     'final 不是访问控制符。', 1),
    (1021, 'Spring 框架', 'MEDIUM', 'FILL', '在 Spring 中，用于标识一个类为配置类的注解是 ________。',
     NULL,
     '{"correct_answer": ["@Configuration"], "score": 3}',
     '@Configuration 用于定义配置类。', 1),
    (1022, '并发编程', 'HARD', 'SINGLE', '`ThreadPoolExecutor` 的核心参数中，不包括哪个？',
     '{"A": "corePoolSize", "B": "maximumPoolSize", "C": "taskNamePrefix"}',
     '{"correct_answer": ["C"], "score": 4}',
     'taskNamePrefix 不是其核心构造参数。', 1),
    (1023, '数据库', 'MEDIUM', 'SHORT', '解释什么是数据库事务的 ACID 特性。',
     NULL,
     '{"key_points": ["原子性", "一致性", "隔离性", "持久性"], "score": 5}',
     'ACID 是关系型数据库事务处理的基石。', 1),
    (2001, 'Java 基础', 'EASY', 'SINGLE', '哪个关键字用于声明一个类不能被继承？',
     '{"A": "static", "B": "final", "C": "abstract"}',
     '{"correct_answer": ["B"], "score": 2}',
     'final修饰的类无法被继承。', 1),
    (2002, 'Java 基础', 'EASY', 'SINGLE', '`String str = "hello";` 创建了几个String对象？',
     '{"A": "0", "B": "1", "C": "2"}',
     '{"correct_answer": ["B"], "score": 2}',
     '字面量在字符串常量池中创建一个对象。', 1),
    (2003, 'Java 基础', 'EASY', 'FILL', '面向对象的三大特征是封装、继承和 ________。',
     NULL,
     '{"correct_answer": ["多态"], "score": 2}',
     '封装、继承、多态是面向对象编程的核心概念。', 1),
    (2004, 'Java 基础', 'EASY', 'SINGLE', '`Math.round(11.5)` 的返回值是多少？',
     '{"A": "11", "B": "12", "C": "11.0"}',
     '{"correct_answer": ["B"], "score": 2}',
     'Math.round()执行四舍五入。', 1),
    (2005, 'Java 基础', 'EASY', 'SINGLE', '在Java中，所有类的父类是哪个？',
     '{"A": "Object", "B": "Class", "C": "System"}',
     '{"correct_answer": ["A"], "score": 2}',
     'Object类是Java类层次结构的根。', 1),
    (2006, 'Java 基础', 'EASY', 'MULTI', '以下哪些是合法的Java标识符？',
     '{"A": "_name", "B": "$age", "C": "2class"}',
     '{"correct_answer": ["A", "B"], "score": 2}',
     '标识符不能以数字开头。', 1),
    (2007, 'Java 基础', 'EASY', 'FILL', '`try-catch-finally` 结构中，________ 代码块总会被执行。',
     NULL,
     '{"correct_answer": ["finally"], "score": 2}',
     'finally确保资源释放等操作总能被执行。', 1),
    (2008, 'Java 基础', 'EASY', 'SHORT', '什么是构造方法？它有什么特点？',
     NULL,
     '{"key_points": ["创建对象", "方法名与类名相同", "无返回值"], "score": 4}',
     '考察对构造方法基础知识的掌握。', 1),
    (2009, 'Java 基础', 'EASY', 'SINGLE', '`char`类型在内存中占多少位？',
     '{"A": "8", "B": "16", "C": "32"}',
     '{"correct_answer": ["B"], "score": 2}',
     'Java使用Unicode字符集，char占16位。', 1),
    (2010, 'Java 基础', 'EASY', 'FILL', '`break`关键字用于跳出当前的 ________ 或循环。',
     NULL,
     '{"correct_answer": ["switch"], "score": 2}',
     'break用于终止switch语句或循环语句。', 1),
    (2011, 'Spring 框架', 'MEDIUM', 'SINGLE', 'Spring中Bean的默认作用域是？',
     '{"A": "singleton", "B": "prototype", "C": "request"}',
     '{"correct_answer": ["A"], "score": 3}',
     '默认情况下，Spring容器只创建一个Bean实例。', 1),
    (2012, 'Spring 框架', 'MEDIUM', 'MULTI', '以下哪些是Spring支持的事务传播行为？',
     '{"A": "REQUIRED", "B": "SUPPORTS", "C": "MANDATORY"}',
     '{"correct_answer": ["A", "B", "C"], "score": 4}',
     '这是三种常见的事务传播行为。', 1),
    (2013, 'Spring 框架', 'MEDIUM', 'SHORT', '什么是依赖注入（DI）？请说明其好处。',
     NULL,
     '{"key_points": ["解耦", "容器管理依赖", "提高可测试性"], "score": 5}',
     'DI是IoC的具体实现方式。', 1),
    (2014, 'Spring 框架', 'MEDIUM', 'FILL', '在Spring Boot中，核心配置文件通常是`application.________`。',
     NULL,
     '{"correct_answer": ["properties或yml"], "score": 3}',
     'Spring Boot支持两种格式。', 1),
    (2015, 'Spring 框架', 'MEDIUM', 'SINGLE', '哪个注解用于开启Spring的声明式事务管理？',
     '{"A": "@Transactional", "B": "@EnableTransactionManagement"}',
     '{"correct_answer": ["B"], "score": 3}',
     '@EnableTransactionManagement用于启用事务支持。', 1),
    (2016, 'Spring 框架', 'MEDIUM', 'SHORT', 'Spring Bean的生命周期大致分为哪些阶段？',
     NULL,
     '{"key_points": ["实例化", "属性填充", "初始化", "销毁"], "score": 5}',
     '考察对Spring容器管理Bean过程的理解。', 1),
    (2017, 'Spring 框架', 'MEDIUM', 'SINGLE', 'Spring Data JPA是基于什么技术实现的？',
     '{"A": "JDBC", "B": "Mybatis", "C": "Hibernate"}',
     '{"correct_answer": ["C"], "score": 3}',
     'Spring Data JPA底层默认使用Hibernate。', 1),
    (2018, 'Spring 框架', 'MEDIUM', 'FILL', '`@RestController`注解是`@Controller`和 ________ 注解的组合。',
     NULL,
     '{"correct_answer": ["@ResponseBody"], "score": 3}',
     '它简化了编写RESTful API。', 1),
    (2019, 'Spring 框架', 'MEDIUM', 'DRAWING', '请绘制一个Spring IoC容器加载Bean的简化流程图。',
     NULL,
     '{"key_points": ["扫描Bean定义", "创建Bean实例", "依赖注入", "放入单例池"], "score": 6}',
     '考察对Spring核心工作流程的理解。', 1),
    (2020, 'Spring 框架', 'MEDIUM', 'MULTI', '以下关于Spring AOP的说法，正确的有？',
     '{"A": "AOP可以实现日志记录", "B": "AOP基于动态代理实现"}',
     '{"correct_answer": ["A", "B"], "score": 4}',
     'AOP无法增强final方法。', 1),
    (2021, '数据库', 'HARD', 'SHORT', '解释什么是数据库的第一范式（1NF）。',
     NULL,
     '{"key_points": ["字段原子性", "不可再分"], "score": 5}',
     '1NF是关系型数据库设计的基础。', 1),
    (2022, 'Java 集合', 'MEDIUM', 'SINGLE', '`HashSet`是如何保证元素唯一的？',
     '{"A": "equals()", "B": "hashCode()", "C": "equals()和hashCode()"}',
     '{"correct_answer": ["C"], "score": 3}',
     '先比较hashCode，再通过equals确认。', 1),
    (2023, 'JVM', 'HARD', 'MULTI', '哪些是常见的JVM垃圾回收器？',
     '{"A": "Serial", "B": "Parallel", "C": "CMS", "D": "G1"}',
     '{"correct_answer": ["A", "B", "C", "D"], "score": 4}',
     '这些都是非常经典的垃圾回收器。', 1)
ON DUPLICATE KEY UPDATE stem = VALUES(stem);

INSERT INTO exam_paper (id, title, description, total_score, duration_minutes, publish_status, creator_id)
VALUES (2001, 'Java 基础测验', '覆盖语法、集合与并发入门', 10, 30, 'PUBLISHED', 1)
ON DUPLICATE KEY UPDATE title = VALUES(title);

INSERT INTO exam_paper_question (id, paper_id, question_id, score, order_no)
VALUES
    (1, 2001, 1001, 2, 1),
    (2, 2001, 1002, 3, 2),
    (3, 2001, 1003, 5, 3)
ON DUPLICATE KEY UPDATE score = VALUES(score);

-- ========================
-- 补充更多题库数据
-- ========================
INSERT INTO question_bank (id, category, difficulty, question_type, stem, options_json, answer_json, analysis, creator_id)
VALUES
    -- Java 基础 (更多)
    (1004, 'Java 基础', 'EASY', 'SINGLE', '下列哪个不是 Java 的基本数据类型？', '["A. int", "B. float", "C. String", "D. char"]', '{"correct_answer": ["C"], "score": 2}', 'String 是一个对象，而不是基本数据类型。', 1),
    (1005, 'Java 基础', 'EASY', 'FILL', 'Java 中用于定义常量的关键字是 ________。', NULL, '{"correct_answer": ["final"], "score": 2}', 'final 关键字用于声明常量。', 1),
    (1006, 'Java 基础', 'MEDIUM', 'SHORT', '请解释 Java 中的 `==` 和 `equals()` 方法的区别。', NULL, '{"key_points": ["基本类型比较值", "引用类型比较地址", "equals默认比较地址", "equals可被重写"], "score": 5}', '这是 Java 面试中的经典问题，考察对对象和值的理解。', 1),

    -- Java 集合 (更多)
    (1007, 'Java 集合', 'MEDIUM', 'SINGLE', '关于 `ArrayList` 和 `LinkedList` 的说法，哪个是正确的？', '["A. ArrayList 查询快，增删慢", "B. LinkedList 查询快，增删慢", "C. 两者查询和增删速度都差不多", "D. ArrayList 基于链表实现"]', '{"correct_answer": ["A"], "score": 3}', 'ArrayList 基于动态数组，适合随机访问；LinkedList 基于双向链表，适合频繁插入和删除。', 1),
    (1008, 'Java 集合', 'HARD', 'MULTI', '`HashMap` 在 JDK 1.8 中引入了哪些优化？', '["A. 红黑树", "B. 尾插法", "C. 扩容机制优化", "D. 全部线程安全"]', '{"correct_answer": ["A", "B", "C"], "score": 4}', 'JDK 1.8 对 HashMap 进行了重要性能优化，但它仍然是线程不安全的。', 1),

    -- 并发编程 (更多)
    (1009, '并发编程', 'MEDIUM', 'FILL', '在 Java 中，实现多线程可以通过继承 ________ 类或实现 ________ 接口。', NULL, '{"correct_answer": ["Thread", "Runnable"], "score": 3}', '这是实现 Java 多线程的两种基本方式。', 1),
    (1010, '并发编程', 'HARD', 'SHORT', '简述 `volatile` 关键字的作用。', NULL, '{"key_points": ["保证可见性", "禁止指令重排序"], "score": 5}', 'volatile 是 Java 并发中一个非常重要的关键字。', 1),

    -- JVM
    (1011, 'JVM', 'MEDIUM', 'SINGLE', 'Java 虚拟机内存模型中，哪个区域是线程私有的？', '["A. 堆 (Heap)", "B. 方法区 (Method Area)", "C. 程序计数器 (PC Register)", "D. 运行时常量池"]', '{"correct_answer": ["C"], "score": 3}', '程序计数器、虚拟机栈和本地方法栈是线程私有的。', 1),
    (1012, 'JVM', 'HARD', 'SHORT', '请描述一下 JVM 的垃圾回收机制（GC）。', NULL, '{"key_points": ["分代回收", "标记-清除", "标记-整理", "复制算法", "GC Roots"], "score": 6}', '考察对 JVM 内存管理核心的理解。', 1),

    -- Spring 框架
    (1013, 'Spring 框架', 'EASY', 'SINGLE', 'Spring 框架的核心思想是？', '["A. AOP 和 MVC", "B. IoC 和 AOP", "C. ORM 和 JDBC", "D. Servlet 和 JSP"]', '{"correct_answer": ["B"], "score": 2}', '控制反转（IoC）和面向切面编程（AOP）是 Spring 的两大核心。', 1),
    (1014, 'Spring 框架', 'MEDIUM', 'MULTI', '以下哪些是 Spring Boot 的核心特性？', '["A. 自动配置", "B. 起步依赖 (Starters)", "C. 无需 XML 配置", "D. 内嵌服务器"]', '{"correct_answer": ["A", "B", "C", "D"], "score": 4}', '这些都是 Spring Boot 简化开发的关键特性。', 1),
    (1015, 'Spring 框架', 'HARD', 'SHORT', '简述 Spring MVC 的请求处理流程。', NULL, '{"key_points": ["DispatcherServlet", "HandlerMapping", "HandlerAdapter", "Controller", "ModelAndView", "ViewResolver"], "score": 6}', '考察对 Spring MVC 核心工作原理的掌握。', 1),

    -- 数据库
    (1016, '数据库', 'MEDIUM', 'FILL', 'SQL 中用于删除表中所有数据的命令是 `DELETE FROM table_name` 或 ________ `TABLE table_name`。', NULL, '{"correct_answer": ["TRUNCATE"], "score": 3}', 'DELETE 是 DML，逐行删除，会触发表上定义的触发器；TRUNCATE 是 DDL，直接删除整个表的数据页，速度快且不触发触发器。', 1),
    (1017, '数据库', 'HARD', 'SHORT', '什么是数据库索引？使用索引有什么优点和缺点？', NULL, '{"key_points": ["提高查询速度", "降低写操作速度", "占用存储空间"], "score": 5}', '考察对数据库性能优化核心概念的理解。', 1),

    -- 作图题 (示例)
    (1018, '设计模式', 'HARD', 'DRAWING', '请绘制一个经典的单例模式（Singleton Pattern）的 UML 类图。', NULL, '{"key_points": ["私有构造函数", "静态私有实例", "公有静态获取方法"], "score": 8}', '考察对基础设计模式的掌握和 UML 绘图能力。', 1),
    (1019, '系统架构', 'HARD', 'DRAWING', '请画出一个简单的 MVC 架构图，并标明 Model、View、Controller 之间的交互关系。', NULL, '{"key_points": ["Controller处理请求", "Model处理业务逻辑", "View渲染数据", "数据流向正确"], "score": 8}', '考察对经典 Web 架构的理解。', 1),

    -- 更多混合类型
    (1020, 'Java 基础', 'EASY', 'MULTI', '下列哪些是 Java 中的访问控制符？', '["A. public", "B. private", "C. final", "D. protected"]', '{"correct_answer": ["A", "B", "D"], "score": 3}', 'final 是关键字，但不是访问控制符。', 1),
    (1021, 'Spring 框架', 'MEDIUM', 'FILL', '在 Spring 中，用于标识一个类为配置类的注解是 ________。', NULL, '{"correct_answer": ["@Configuration"], "score": 3}', '@Configuration 用于定义配置类。', 1),
    (1022, '并发编程', 'HARD', 'SINGLE', '`ThreadPoolExecutor` 的核心参数中，不包括哪个？', '["A. corePoolSize", "B. maximumPoolSize", "C. keepAliveTime", "D. taskNamePrefix"]', '{"correct_answer": ["D"], "score": 4}', 'taskNamePrefix 不是其核心构造参数，通常是自定义线程池时添加的辅助属性。', 1),
    (1023, '数据库', 'MEDIUM', 'SHORT', '解释什么是数据库事务的 ACID 特性。', NULL, '{"key_points": ["原子性 (Atomicity)", "一致性 (Consistency)", "隔离性 (Isolation)", "持久性 (Durability)"], "score": 5}', 'ACID 是关系型数据库事务处理的基石。', 1)
ON DUPLICATE KEY UPDATE stem = VALUES(stem);

-- ========================
-- 第三批补充题库数据 (确保组卷成功)
-- ========================
INSERT INTO question_bank (id, category, difficulty, question_type, stem, options_json, answer_json, analysis, creator_id)
VALUES
    -- Java 基础 (EASY, 10道)
    (2001, 'Java 基础', 'EASY', 'SINGLE', '哪个关键字用于声明一个类不能被继承？', '["A. static", "B. final", "C. abstract", "D. private"]', '{"correct_answer": ["B"], "score": 2}', 'final修饰的类无法被继承。', 1),
    (2002, 'Java 基础', 'EASY', 'SINGLE', '`String str = "hello";` 创建了几个String对象？', '["A. 0", "B. 1", "C. 2", "D. 不确定"]', '{"correct_answer": ["B"], "score": 2}', '"hello"作为字面量，在字符串常量池中创建一个对象。', 1),
    (2003, 'Java 基础', 'EASY', 'FILL', '面向对象的三大特征是封装、继承和 ________。', NULL, '{"correct_answer": ["多态"], "score": 2}', '封装、继承、多态是面向对象编程的核心概念。', 1),
    (2004, 'Java 基础', 'EASY', 'SINGLE', '`Math.round(11.5)` 的返回值是多少？', '["A. 11", "B. 11.0", "C. 12", "D. 12.0"]', '{"correct_answer": ["C"], "score": 2}', 'Math.round()执行四舍五入。', 1),
    (2005, 'Java 基础', 'EASY', 'SINGLE', '在Java中，所有类的父类是哪个？', '["A. Object", "B. Class", "C. System", "D. Root"]', '{"correct_answer": ["A"], "score": 2}', 'Object类是Java类层次结构的根。', 1),
    (2006, 'Java 基础', 'EASY', 'MULTI', '以下哪些是合法的Java标识符？', '["A. _name", "B. $age", "C. 2class", "D. class"]', '{"correct_answer": ["A", "B"], "score": 2}', '标识符不能以数字开头，也不能是关键字。', 1),
    (2007, 'Java 基础', 'EASY', 'FILL', '`try-catch-finally` 结构中，________ 代码块总会被执行（除非JVM退出）。', NULL, '{"correct_answer": ["finally"], "score": 2}', 'finally确保资源释放等操作总能被执行。', 1),
    (2008, 'Java 基础', 'EASY', 'SHORT', '什么是构造方法？它有什么特点？', NULL, '{"key_points": ["创建对象", "方法名与类名相同", "没有返回值"], "score": 4}', '考察对构造方法基础知识的掌握。', 1),
    (2009, 'Java 基础', 'EASY', 'SINGLE', '`char`类型在内存中占多少位？', '["A. 8", "B. 16", "C. 32", "D. 64"]', '{"correct_answer": ["B"], "score": 2}', 'Java使用Unicode字符集，char占16位。', 1),
    (2010, 'Java 基础', 'EASY', 'FILL', '`break`关键字用于跳出当前的 ________ 或循环。', NULL, '{"correct_answer": ["switch"], "score": 2}', 'break用于终止switch语句或循环语句。', 1),

    -- Spring 框架 (MEDIUM, 10道)
    (2011, 'Spring 框架', 'MEDIUM', 'SINGLE', 'Spring中Bean的默认作用域是？', '["A. singleton", "B. prototype", "C. request", "D. session"]', '{"correct_answer": ["A"], "score": 3}', '默认情况下，Spring容器只创建一个Bean实例。', 1),
    (2012, 'Spring 框架', 'MEDIUM', 'MULTI', '以下哪些是Spring支持的事务传播行为？', '["A. REQUIRED", "B. SUPPORTS", "C. MANDATORY", "D. IGNORED"]', '{"correct_answer": ["A", "B", "C"], "score": 4}', 'IGNORED不是标准的事务传播行为。', 1),
    (2013, 'Spring 框架', 'MEDIUM', 'SHORT', '什么是依赖注入（DI）？请说明其好处。', NULL, '{"key_points": ["解耦", "由容器管理依赖", "提高可测试性"], "score": 5}', 'DI是IoC的具体实现方式。', 1),
    (2014, 'Spring 框架', 'MEDIUM', 'FILL', '在Spring Boot中，核心配置文件通常是`application.________`。', NULL, '{"correct_answer": ["properties或yml"], "score": 3}', 'Spring Boot支持properties和yml/yaml两种格式。', 1),
    (2015, 'Spring 框架', 'MEDIUM', 'SINGLE', '哪个注解用于开启Spring的声明式事务管理？', '["A. @Transactional", "B. @EnableTransactionManagement", "C. @EnableCaching", "D. @Service"]', '{"correct_answer": ["B"], "score": 3}', '@EnableTransactionManagement用于启用事务支持。', 1),
    (2016, 'Spring 框架', 'MEDIUM', 'SHORT', 'Spring Bean的生命周期大致分为哪些阶段？', NULL, '{"key_points": ["实例化", "属性填充", "初始化", "使用", "销毁"], "score": 5}', '考察对Spring容器管理Bean过程的理解。', 1),
    (2017, 'Spring 框架', 'MEDIUM', 'SINGLE', 'Spring Data JPA是基于什么技术实现的？', '["A. JDBC", "B. Mybatis", "C. Hibernate", "D. JNDI"]', '{"correct_answer": ["C"], "score": 3}', 'Spring Data JPA底层默认使用Hibernate作为ORM提供者。', 1),
    (2018, 'Spring 框架', 'MEDIUM', 'FILL', '`@RestController`注解是`@Controller`和 ________ 注解的组合。', NULL, '{"correct_answer": ["@ResponseBody"], "score": 3}', '它简化了编写RESTful API的控制器。', 1),
    (2019, 'Spring 框架', 'MEDIUM', 'DRAWING', '请绘制一个Spring IoC容器启动并加载一个Bean的简化流程图。', NULL, '{"key_points": ["启动容器", "扫描Bean定义", "创建Bean实例", "依赖注入", "放入单例池"], "score": 6}', '考察对Spring核心工作流程的理解。', 1),
    (2020, 'Spring 框架', 'MEDIUM', 'MULTI', '以下关于Spring AOP的说法，正确的有？', '["A. AOP可以实现日志记录", "B. AOP基于动态代理实现", "C. AOP能增强任何类的任何方法", "D. AOP是IoC的基础"]', '{"correct_answer": ["A", "B"], "score": 4}', 'AOP无法增强final方法；IoC和AOP是Spring两大核心，互为补充。', 1)
ON DUPLICATE KEY UPDATE stem = VALUES(stem);
-- Java 基础 - 多空填空题 (FILL) - 严格遵循您提供的最终正确格式

INSERT INTO `question_bank` (`id`, `category`, `difficulty`, `question_type`, `stem`, `options_json`, `answer_json`, `analysis`, `creator_id`) VALUES
                                                                                                                                                   (3018, 'Java 基础', 'MEDIUM', 'FILL', 'Java 集合框架的两个根接口是 ________ 和 ________。前者代表独立的元素序列，后者代表键值对映射。', NULL, '{"correct_answer": ["Collection", "Map"], "score": 4}', 'Collection是List、Set和Queue的父接口，而Map用于存储键值对数据。', 1),
                                                                                                                                                   (3019, 'Java 基础', 'MEDIUM', 'FILL', '在 `try-catch-finally` 语句块中，`try` 用于包裹可能抛出异常的代码，`catch` 用于 ________ 异常，而 `finally` 里的代码则 ________ 执行。', NULL, '{"correct_answer": ["捕获并处理", "总会"], "score": 4}', '这是Java异常处理的核心机制，确保了程序的健壮性和资源的正确释放。', 1),
                                                                                                                                                   (3020, 'Java 基础', 'HARD', 'FILL', '一个类的加载过程主要包括加载、________、准备、________ 和初始化五个阶段。', NULL, '{"correct_answer": ["验证", "解析"], "score": 5}', '这是JVM类加载机制的关键步骤，也称为连接（Linking）阶段，发生在加载之后，初始化之前。', 1),
                                                                                                                                                   (3021, 'Java 基础', 'MEDIUM', 'FILL', '`Object` 类中的 `wait()` 方法必须在 ________ 块中调用，并且在调用前当前线程必须持有该对象的 ________。', NULL, '{"correct_answer": ["synchronized", "监视器锁（monitor lock）"]}', '`wait()`, `notify()`, `notifyAll()` 都是用于线程间协作的方法，它们的操作都依赖于对象锁。', 1);
-- Java 基础 - 更多多空填空题 (FILL)

INSERT INTO `question_bank` (`id`, `category`, `difficulty`, `question_type`, `stem`, `options_json`, `answer_json`, `analysis`, `creator_id`) VALUES
                                                                                                                                                   (3022, 'Java 基础', 'MEDIUM', 'FILL', 'Java 提供了三个类来处理字符串：`String` 是 ________ 的；`StringBuilder` 适用于 ________ 环境，效率高；`StringBuffer` 适用于 ________ 环境，是线程安全的。', NULL, '{"correct_answer": ["不可变", "单线程", "多线程"], "score": 5}', 'String对象一旦创建就不能被修改。StringBuilder是非线程安全的，性能最好。StringBuffer是线程安全的，适用于多线程环境。', 1),
                                                                                                                                                   (3023, 'Java 基础', 'MEDIUM', 'FILL', '在Java中，接口（interface）中的方法在JDK 8之前默认是 ________ 和 ________ 的；而抽象类（abstract class）可以包含抽象方法和 ________ 方法。', NULL, '{"correct_answer": ["public", "abstract", "非抽象"], "score": 4}', '接口定义了行为规范，其方法默认是public abstract。抽象类可以提供部分实现，作为子类的模板。', 1),
                                                                                                                                                   (3024, 'Java 基础', 'HARD', 'FILL', 'Java中有三个容易混淆的关键字：`final` 用于修饰类、方法或变量；`finally` 是异常处理结构的一部分，用于定义 ________ 执行的代码块；`finalize` 是一个Object类的方法，在对象被 ________ 前由GC调用。', NULL, '{"correct_answer": ["总会", "垃圾回收"], "score": 5}', '`final`表示不可变。`finally`确保代码执行。`finalize`与垃圾回收相关，但其使用已不被推荐。', 1),
                                                                                                                                                   (3025, 'Java 基础', 'EASY', 'FILL', 'Java中的访问修饰符有四种，按访问权限从大到小排列分别是 ________、________、default（默认/包访问）和 ________。', NULL, '{"correct_answer": ["public", "protected", "private"], "score": 4}', '这是Java封装性的基础，控制着类、方法和变量的可见性范围。', 1),
                                                                                                                                                   (3026, 'Java 基础', 'MEDIUM', 'FILL', '`equals()` 和 `hashCode()` 这两个方法都定义在 ________ 类中。根据Java官方约定，如果两个对象通过 `equals()` 方法比较为true，那么它们的 `hashCode()` 方法 ________ 返回相同的值。', NULL, '{"correct_answer": ["Object", "必须"], "score": 4}', '这是正确使用哈希集合（如HashMap, HashSet）的关键契约。', 1);
-- Java 基础 - 更多 EASY 难度多空填空题 (FILL)

INSERT INTO `question_bank` (`id`, `category`, `difficulty`, `question_type`, `stem`, `options_json`, `answer_json`, `analysis`, `creator_id`) VALUES
                                                                                                                                                   (3027, 'Java 基础', 'EASY', 'FILL', 'Java 程序的入口方法是 `main` 方法，其完整定义为 `public static void ________(String[] ________)`。', NULL, '{"correct_answer": ["main", "args"], "score": 2}', '这是Java应用程序执行的起点，是每个Java开发者都必须记住的标准方法签名。', 1),
                                                                                                                                                   (3028, 'Java 基础', 'EASY', 'FILL', '在Java中，[//](cci:7://file:///:0:0-0:0) 用于表示 ________ 注释，而 `/* ... */` 用于表示 ________ 注释。', NULL, '{"correct_answer": ["单行", "多行"], "score": 2}', '单行注释从 [//](cci:7://file:///:0:0-0:0) 开始，直到行尾。多行注释（也叫块注释）以 `/*` 开始，以 `*/` 结束。', 1),
                                                                                                                                                   (3029, 'Java 基础', 'EASY', 'FILL', '`String` 类中，用于获取字符串长度的方法是 ________()，用于比较两个字符串内容是否相等的方法是 ________()。', NULL, '{"correct_answer": ["length", "equals"], "score": 3}', '`length()` 返回字符的数量。`equals()` 比较字符串的内容，而 `==` 比较的是对象的内存地址。', 1),
                                                                                                                                                   (3030, 'Java 基础', 'EASY', 'FILL', 'Java 提供了两种类型的循环来遍历数组或集合：传统的 `for` 循环和 JDK 5 引入的 ________ 循环，后者也称为 ________ 循环。', NULL, '{"correct_answer": ["for-each", "增强for"], "score": 3}', 'for-each循环简化了遍历集合和数组的代码，使其更易读，不易出错。', 1),
                                                                                                                                                   (3031, 'Java 基础', 'EASY', 'FILL', '创建一个 `ArrayList` 集合的语句是 `ArrayList<String> list = new ________<String>();`。向这个集合中添加一个元素 "hello" 的方法是 `list.________("hello");`。', NULL, '{"correct_answer": ["ArrayList", "add"], "score": 3}', '`ArrayList` 是Java集合框架中最常用的动态数组实现。`add()` 方法用于向列表末尾添加元素。', 1);



