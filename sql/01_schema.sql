-- =====================================================================
-- 大学成绩管理系统 数据库建表脚本
-- 数据库：grade_system    字符集：utf8mb4    引擎：InnoDB
-- 兼容 MySQL 5.7 / 8.0
-- =====================================================================
SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

CREATE DATABASE IF NOT EXISTS grade_system DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE grade_system;

DROP TABLE IF EXISTS operation_log;
DROP TABLE IF EXISTS sys_notice;
DROP TABLE IF EXISTS grade;
DROP TABLE IF EXISTS enrollment;
DROP TABLE IF EXISTS course_offering;
DROP TABLE IF EXISTS course;
DROP TABLE IF EXISTS semester;
DROP TABLE IF EXISTS teacher;
DROP TABLE IF EXISTS student;
DROP TABLE IF EXISTS class_info;
DROP TABLE IF EXISTS major;
DROP TABLE IF EXISTS department;
DROP TABLE IF EXISTS sys_user;

-- ---------------------------------------------------------------------
-- 1. 系统用户表：存放管理员、教师、学生的登录账号与身份信息
-- ---------------------------------------------------------------------
CREATE TABLE sys_user (
    id              BIGINT       NOT NULL AUTO_INCREMENT COMMENT '用户ID',
    username        VARCHAR(50)  NOT NULL                COMMENT '登录账号（管理员账号/教师工号/学生学号）',
    password        VARCHAR(100) NOT NULL                COMMENT '登录密码（BCrypt 加密存储）',
    real_name       VARCHAR(50)  NOT NULL                COMMENT '真实姓名',
    role            VARCHAR(20)  NOT NULL                COMMENT '角色：ADMIN-教务管理员，TEACHER-教师，STUDENT-学生',
    phone           VARCHAR(20)  DEFAULT NULL            COMMENT '手机号码',
    email           VARCHAR(100) DEFAULT NULL            COMMENT '电子邮箱',
    status          TINYINT      NOT NULL DEFAULT 1      COMMENT '账号状态：1-启用，0-禁用',
    last_login_time DATETIME     DEFAULT NULL            COMMENT '最近登录时间',
    create_time     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_user_username (username),
    KEY idx_user_role (role)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '系统用户表';

-- ---------------------------------------------------------------------
-- 2. 学院表
-- ---------------------------------------------------------------------
CREATE TABLE department (
    id           BIGINT       NOT NULL AUTO_INCREMENT COMMENT '学院ID',
    dept_code    VARCHAR(20)  NOT NULL                COMMENT '学院编码',
    dept_name    VARCHAR(50)  NOT NULL                COMMENT '学院名称',
    dean_name    VARCHAR(50)  DEFAULT NULL            COMMENT '院长姓名',
    office_phone VARCHAR(20)  DEFAULT NULL            COMMENT '办公电话',
    description  VARCHAR(255) DEFAULT NULL            COMMENT '学院简介',
    create_time  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_dept_code (dept_code)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '学院表';

-- ---------------------------------------------------------------------
-- 3. 专业表
-- ---------------------------------------------------------------------
CREATE TABLE major (
    id          BIGINT      NOT NULL AUTO_INCREMENT COMMENT '专业ID',
    major_code  VARCHAR(20) NOT NULL                COMMENT '专业编码',
    major_name  VARCHAR(50) NOT NULL                COMMENT '专业名称',
    dept_id     BIGINT      NOT NULL                COMMENT '所属学院ID',
    duration    INT         NOT NULL DEFAULT 4      COMMENT '学制（年）',
    degree      VARCHAR(30) DEFAULT '工学学士'       COMMENT '授予学位',
    create_time DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_major_code (major_code),
    KEY idx_major_dept (dept_id),
    CONSTRAINT fk_major_dept FOREIGN KEY (dept_id) REFERENCES department (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '专业表';

-- ---------------------------------------------------------------------
-- 4. 班级表
-- ---------------------------------------------------------------------
CREATE TABLE class_info (
    id          BIGINT      NOT NULL AUTO_INCREMENT COMMENT '班级ID',
    class_code  VARCHAR(20) NOT NULL                COMMENT '班级编码',
    class_name  VARCHAR(50) NOT NULL                COMMENT '班级名称',
    major_id    BIGINT      NOT NULL                COMMENT '所属专业ID',
    grade       INT         NOT NULL                COMMENT '年级（入学年份，如2024）',
    counselor   VARCHAR(50) DEFAULT NULL            COMMENT '辅导员姓名',
    create_time DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_class_code (class_code),
    KEY idx_class_major (major_id),
    CONSTRAINT fk_class_major FOREIGN KEY (major_id) REFERENCES major (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '班级表';

-- ---------------------------------------------------------------------
-- 5. 学生表
-- ---------------------------------------------------------------------
CREATE TABLE student (
    id              BIGINT      NOT NULL AUTO_INCREMENT COMMENT '学生ID',
    user_id         BIGINT      NOT NULL                COMMENT '关联用户ID',
    student_no      VARCHAR(20) NOT NULL                COMMENT '学号',
    name            VARCHAR(50) NOT NULL                COMMENT '姓名',
    gender          VARCHAR(4)  DEFAULT '男'             COMMENT '性别',
    class_id        BIGINT      NOT NULL                COMMENT '所属班级ID',
    enrollment_year INT         NOT NULL                COMMENT '入学年份',
    phone           VARCHAR(20) DEFAULT NULL            COMMENT '手机号码',
    email           VARCHAR(100) DEFAULT NULL           COMMENT '电子邮箱',
    status          VARCHAR(10) NOT NULL DEFAULT '在读'  COMMENT '学籍状态：在读/休学/毕业',
    create_time     DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_student_user (user_id),
    UNIQUE KEY uk_student_no (student_no),
    KEY idx_student_class (class_id),
    CONSTRAINT fk_student_user FOREIGN KEY (user_id) REFERENCES sys_user (id),
    CONSTRAINT fk_student_class FOREIGN KEY (class_id) REFERENCES class_info (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '学生表';

-- ---------------------------------------------------------------------
-- 6. 教师表
-- ---------------------------------------------------------------------
CREATE TABLE teacher (
    id          BIGINT      NOT NULL AUTO_INCREMENT COMMENT '教师ID',
    user_id     BIGINT      NOT NULL                COMMENT '关联用户ID',
    teacher_no  VARCHAR(20) NOT NULL                COMMENT '教师工号',
    name        VARCHAR(50) NOT NULL                COMMENT '姓名',
    gender      VARCHAR(4)  DEFAULT '男'             COMMENT '性别',
    dept_id     BIGINT      NOT NULL                COMMENT '所属学院ID',
    title       VARCHAR(20) DEFAULT '讲师'           COMMENT '职称：教授/副教授/讲师/助教',
    phone       VARCHAR(20) DEFAULT NULL            COMMENT '手机号码',
    email       VARCHAR(100) DEFAULT NULL           COMMENT '电子邮箱',
    create_time DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_teacher_user (user_id),
    UNIQUE KEY uk_teacher_no (teacher_no),
    KEY idx_teacher_dept (dept_id),
    CONSTRAINT fk_teacher_user FOREIGN KEY (user_id) REFERENCES sys_user (id),
    CONSTRAINT fk_teacher_dept FOREIGN KEY (dept_id) REFERENCES department (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '教师表';

-- ---------------------------------------------------------------------
-- 7. 学期表
-- ---------------------------------------------------------------------
CREATE TABLE semester (
    id            BIGINT      NOT NULL AUTO_INCREMENT COMMENT '学期ID',
    semester_code VARCHAR(20) NOT NULL                COMMENT '学期编码，如2026-2027-1',
    name          VARCHAR(50) NOT NULL                COMMENT '学期名称',
    start_date    DATE        NOT NULL                COMMENT '开始日期',
    end_date      DATE        NOT NULL                COMMENT '结束日期',
    is_current    TINYINT     NOT NULL DEFAULT 0      COMMENT '是否当前学期：1-是，0-否',
    create_time   DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_semester_code (semester_code)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '学期表';

-- ---------------------------------------------------------------------
-- 8. 课程表
-- ---------------------------------------------------------------------
CREATE TABLE course (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '课程ID',
    course_code VARCHAR(20)  NOT NULL                COMMENT '课程编码',
    course_name VARCHAR(80)  NOT NULL                COMMENT '课程名称',
    dept_id     BIGINT       NOT NULL                COMMENT '开课学院ID',
    credit      DECIMAL(3,1) NOT NULL                COMMENT '学分',
    usual_ratio DECIMAL(5,2) NOT NULL DEFAULT 30.00  COMMENT '平时成绩占比（%）',
    exam_ratio  DECIMAL(5,2) NOT NULL DEFAULT 70.00  COMMENT '期末成绩占比（%）',
    hours       INT          NOT NULL DEFAULT 48     COMMENT '学时',
    course_type VARCHAR(10)  NOT NULL DEFAULT '必修'  COMMENT '课程性质：必修/选修',
    description VARCHAR(255) DEFAULT NULL            COMMENT '课程简介',
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_course_code (course_code),
    KEY idx_course_dept (dept_id),
    CONSTRAINT fk_course_dept FOREIGN KEY (dept_id) REFERENCES department (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '课程表';

-- ---------------------------------------------------------------------
-- 9. 开课表（教学班）：某学期由某教师讲授某门课程
-- ---------------------------------------------------------------------
CREATE TABLE course_offering (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '开课ID（教学班ID）',
    course_id   BIGINT       NOT NULL                COMMENT '课程ID',
    teacher_id  BIGINT       NOT NULL                COMMENT '授课教师ID',
    semester_id BIGINT       NOT NULL                COMMENT '学期ID',
    capacity    INT          NOT NULL DEFAULT 60     COMMENT '教学班容量',
    location    VARCHAR(100) DEFAULT NULL            COMMENT '上课地点',
    schedule    VARCHAR(100) DEFAULT NULL            COMMENT '上课时间，如：周三 3-4节',
    status      TINYINT      NOT NULL DEFAULT 1      COMMENT '状态：1-正常，0-停开',
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    KEY idx_offering_course (course_id),
    KEY idx_offering_teacher (teacher_id),
    KEY idx_offering_semester (semester_id),
    CONSTRAINT fk_offering_course FOREIGN KEY (course_id) REFERENCES course (id),
    CONSTRAINT fk_offering_teacher FOREIGN KEY (teacher_id) REFERENCES teacher (id),
    CONSTRAINT fk_offering_semester FOREIGN KEY (semester_id) REFERENCES semester (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '开课表（教学班）';

-- ---------------------------------------------------------------------
-- 10. 选课表（教学班学生名单）
-- ---------------------------------------------------------------------
CREATE TABLE enrollment (
    id          BIGINT   NOT NULL AUTO_INCREMENT COMMENT '选课记录ID',
    offering_id BIGINT   NOT NULL                COMMENT '开课ID',
    student_id  BIGINT   NOT NULL                COMMENT '学生ID',
    enroll_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '选课时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_enrollment (offering_id, student_id),
    KEY idx_enrollment_student (student_id),
    CONSTRAINT fk_enrollment_offering FOREIGN KEY (offering_id) REFERENCES course_offering (id),
    CONSTRAINT fk_enrollment_student FOREIGN KEY (student_id) REFERENCES student (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '选课表（教学班名单）';

-- ---------------------------------------------------------------------
-- 11. 成绩表：每条记录对应一个学生在某个教学班的成绩
--     status: DRAFT-草稿(未提交) / SUBMITTED-待审核 / PUBLISHED-已发布 / REJECTED-已驳回
-- ---------------------------------------------------------------------
CREATE TABLE grade (
    id             BIGINT       NOT NULL AUTO_INCREMENT COMMENT '成绩ID',
    offering_id    BIGINT       NOT NULL                COMMENT '开课ID',
    student_id     BIGINT       NOT NULL                COMMENT '学生ID',
    usual_score    DECIMAL(5,1) DEFAULT NULL            COMMENT '平时成绩（0-100）',
    exam_score     DECIMAL(5,1) DEFAULT NULL            COMMENT '期末成绩（0-100）',
    total_score    DECIMAL(5,1) DEFAULT NULL            COMMENT '总评成绩 = 平时×平时比例 + 期末×期末比例',
    grade_point    DECIMAL(3,2) DEFAULT NULL            COMMENT '绩点（4.0制）',
    grade_level    VARCHAR(10)  DEFAULT NULL            COMMENT '等级：优秀/良好/中等/及格/不及格',
    status         VARCHAR(12)  NOT NULL DEFAULT 'DRAFT' COMMENT '状态：DRAFT/SUBMITTED/PUBLISHED/REJECTED',
    submit_time    DATETIME     DEFAULT NULL            COMMENT '提交审核时间',
    review_time    DATETIME     DEFAULT NULL            COMMENT '审核时间',
    reviewer_id    BIGINT       DEFAULT NULL            COMMENT '审核人（管理员）ID',
    review_comment VARCHAR(255) DEFAULT NULL            COMMENT '审核意见/驳回原因',
    update_by      BIGINT       DEFAULT NULL            COMMENT '最后修改人ID',
    create_time    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_grade_offering_student (offering_id, student_id),
    KEY idx_grade_student (student_id),
    KEY idx_grade_status (status),
    CONSTRAINT fk_grade_offering FOREIGN KEY (offering_id) REFERENCES course_offering (id),
    CONSTRAINT fk_grade_student FOREIGN KEY (student_id) REFERENCES student (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '成绩表';

-- ---------------------------------------------------------------------
-- 12. 系统公告表
-- ---------------------------------------------------------------------
CREATE TABLE sys_notice (
    id             BIGINT      NOT NULL AUTO_INCREMENT COMMENT '公告ID',
    title          VARCHAR(120) NOT NULL               COMMENT '公告标题',
    content        TEXT        NOT NULL                COMMENT '公告内容',
    target_role    VARCHAR(12) NOT NULL DEFAULT 'ALL'  COMMENT '可见范围：ALL/TEACHER/STUDENT',
    publisher_name VARCHAR(50) DEFAULT NULL            COMMENT '发布人',
    is_top         TINYINT     NOT NULL DEFAULT 0      COMMENT '是否置顶：1-是，0-否',
    create_time    DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '发布时间',
    PRIMARY KEY (id),
    KEY idx_notice_role (target_role)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '系统公告表';

-- ---------------------------------------------------------------------
-- 13. 操作日志表
-- ---------------------------------------------------------------------
CREATE TABLE operation_log (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '日志ID',
    user_id     BIGINT       DEFAULT NULL            COMMENT '操作用户ID',
    username    VARCHAR(50)  DEFAULT NULL            COMMENT '操作用户账号',
    real_name   VARCHAR(50)  DEFAULT NULL            COMMENT '操作用户姓名',
    role        VARCHAR(20)  DEFAULT NULL            COMMENT '操作角色',
    module      VARCHAR(30)  NOT NULL                COMMENT '操作模块',
    action      VARCHAR(50)  NOT NULL                COMMENT '操作动作',
    detail      VARCHAR(500) DEFAULT NULL            COMMENT '操作详情',
    ip          VARCHAR(64)  DEFAULT NULL            COMMENT '客户端IP',
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
    PRIMARY KEY (id),
    KEY idx_log_time (create_time),
    KEY idx_log_user (user_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '操作日志表';

SET FOREIGN_KEY_CHECKS = 1;