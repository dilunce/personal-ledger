# 个人记账系统（personal-ledger）

> 《JavaWeb 后端开发技术》期中个人项目
> 技术栈：Java 21 + Spring Boot 3.2.5 + MyBatis-Plus 3.5.7 + MySQL 8 + JWT + Knife4j

## 1. 项目简介

个人记账系统用于记录日常收入与支出：用户注册登录后维护自己的收支分类，按分类记账，并按月查看收入、支出、结余以及各分类的占比。

全部数据为模拟数据，密码使用 BCrypt 存储，JWT 密钥通过环境变量注入。

## 2. 功能

- 注册 / 登录 / 当前用户（JWT）
- 收支分类：新增、修改、删除、按类型查询
- 账单：记一笔、条件分页、修改、删除
- 统计：月度收入/支出/结余/笔数、分类金额与占比
- 操作日志（AOP 写入 `sys_operation_log`）
- 健康检查 `/api/health`

## 3. 数据库（4 张表）

| 表 | 说明 |
|---|---|
| `sys_user` | 用户（BCrypt 密码） |
| `ledger_category` | 收支分类（INCOME / EXPENSE） |
| `ledger_bill` | 账单（金额、日期、备注） |
| `sys_operation_log` | 操作日志 |

初始化：

```bash
mysql -u root -p < database/schema.sql
mysql -u root -p personal_ledger < database/seed.sql
```

## 4. 接口（14 个）

| 分组 | 接口 |
|---|---|
| 认证 3 | POST /api/auth/register、POST /api/auth/login、GET /api/auth/me |
| 分类 4 | GET/POST /api/categories、PUT/DELETE /api/categories/{id} |
| 账单 4 | POST/GET /api/bills、PUT/DELETE /api/bills/{id} |
| 统计 2 | GET /api/stats/monthly、GET /api/stats/categories |
| 健康 1 | GET /api/health |

统一响应：`{code, message, data, timestamp}`。

## 5. 启动

```cmd
build.cmd clean package
build.cmd spring-boot:run
```

- 健康检查：<http://localhost:8080/api/health>
- 接口文档：<http://localhost:8080/doc.html>

## 6. 环境变量

| 变量 | 说明 |
|---|---|
| `DB_URL` / `DB_USERNAME` / `DB_PASSWORD` | 数据库连接 |
| `JWT_SECRET` | 签名密钥（≥32 字节） |
| `JWT_EXPIRE_MINUTES` | Token 有效期 |

## 7. 演示账号

| 账号 | 密码 |
|---|---|
| demo | 123456 |
