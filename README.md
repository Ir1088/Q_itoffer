# Q_ITOffer 锐聘网站

Q_ITOffer 是一个面向 IT 人才招聘场景的管理系统，主要包含企业与职位管理、求职者与简历管理、职位申请、后台管理、招聘流程、人才库、批量投递、职位筛选和简历 PDF 导出等功能。

本文档用于说明项目结构、运行方式、数据库初始化流程以及小组成员的开发范围。当前项目采用分层目录结构，同一业务模块的代码会分布在 `entity`、`mapper`、`service`、`service/impl`、`controller`、`templates`、`static` 和 Mapper XML 中，因此修改代码时应根据“文件归属”判断影响范围。

## 一、当前项目结构

```text
Q_itoffer/
├── pom.xml                              # Maven 依赖与构建配置
├── mvnw / mvnw.cmd                      # Maven Wrapper
├── database/                            # 数据库增量脚本
├── sql/                                 # 基础数据库脚本
├── scripts/                             # 构建、测试和辅助脚本
├── src/main/java/com/edu/
│   ├── QItofferApplication.java         # Spring Boot 启动类
│   ├── common/                          # 公共配置、工具类、RBAC、拦截器
│   ├── config/                          # Web MVC 配置
│   ├── controller/                      # 前台、求职者和通用控制器
│   ├── controller/admin/                # 后台管理控制器
│   ├── dto/                             # 请求对象和表单对象
│   ├── entity/                          # 数据库实体类
│   ├── enums/                           # 枚举类
│   ├── mapper/                          # MyBatis-Plus Mapper 接口
│   ├── service/                         # 业务接口
│   ├── service/impl/                    # 业务实现
│   └── vo/                              # 页面展示对象和接口返回对象
├── src/main/resources/
│   ├── application.yml                  # 公共配置
│   ├── application-dev.yml              # 开发环境配置
│   ├── com/edu/mapper/                  # Mapper XML
│   ├── templates/                       # Thymeleaf 页面模板
│   └── static/                          # CSS、JavaScript、图片等静态资源
└── src/test/                            # 测试代码
```

当前仓库实际使用 Java 21、Spring Boot 3.5.15、Thymeleaf、MyBatis-Plus 3.5.17 和 MySQL。开发与运行时以仓库中的 `pom.xml`、`application.yml` 和 `application-dev.yml` 为准。

## 二、运行环境与启动方式

### 1. 环境要求

- JDK 21
- MySQL 8.x 或兼容版本
- Maven Wrapper，Windows 使用 `mvnw.cmd`，macOS/Linux 使用 `./mvnw`

### 2. 配置说明

默认开发配置位于 `src/main/resources/application-dev.yml`：

- 服务端口：`8081`
- 数据库名：`itoffer`
- Mapper 路径：`classpath:mapper/*.xml`、`classpath:com/edu/mapper/*.xml`

可选环境变量：

| 变量名 | 说明 | 默认值 |
| --- | --- | --- |
| `DB_USERNAME` | MySQL 用户名 | `root` |
| `DB_PASSWORD` | MySQL 密码 | `123456` |
| `DB_URL` | MySQL JDBC 连接地址 | 本机 `itoffer` 数据库 |
| `RESUME_AI_ENDPOINT` | 简历 AI 接口地址 | DeepSeek Chat Completions 地址 |
| `RESUME_AI_API_KEY` | 简历 AI 接口密钥 | 空 |
| `RESUME_AI_MODEL` | 简历 AI 模型名称 | `deepseek-v4-pro` |

首次运行前请根据本机环境修改数据库连接信息。真实数据库密码、API Key 和测试账号隐私数据不要提交到仓库。

### 3. 数据库初始化

1. 创建数据库：

   ```sql
   CREATE DATABASE itoffer DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
   ```

2. 导入基础脚本：

   ```powershell
   mysql -u root -p itoffer < sql/itoffer.sql
   ```

3. 继续按文件名时间顺序执行 `database/` 下的 SQL 脚本。该目录保存了项目后续新增的字段、权限、测试数据、招聘流程、人才库、职位筛选、批量投递等增量变更，不能省略。

   Windows PowerShell 可在项目根目录执行：

   ```powershell
   Get-ChildItem database -Filter *.sql |
       Where-Object { $_.Name -notmatch '\(\d+\)\.sql$' } |
       Sort-Object Name |
       ForEach-Object {
           cmd /c "mysql -u root -p itoffer < ""$($_.FullName)"""
       }
   ```

   如果看到 `20260728_seed_frontend_job_type_jobs(2).sql`、`20260728_seed_test_companies(3).sql` 这类带括号的重复副本，请不要重复执行。

如果本地已有数据库，请先备份数据，再执行 `database/` 下的增量脚本。

### 4. 启动项目

Windows：

```powershell
mvnw.cmd spring-boot:run
```

macOS/Linux：

```bash
./mvnw spring-boot:run
```

启动成功后访问：

- 门户首页：`http://localhost:8081/`






## 三、当前集成注意事项

- 当前 Java 包名为 `com.edu`，启动类为 `com.edu.QItofferApplication`，Mapper 扫描路径为 `com.edu.mapper`。
- `application-dev.yml` 中的 Mapper 路径已包含 `classpath:com/edu/mapper/*.xml`，实体别名包为 `com.edu.entity`。
- 数据库初始化需要先执行 `sql/itoffer.sql`，再执行 `database/` 下增量脚本。
- `database/20260728_seed_frontend_job_type_jobs(2).sql` 和 `database/20260728_seed_test_companies(3).sql` 是重复副本，初始化时不要重复执行。
- `target/`、`out/`、`maven-build-output/`、`maven-test-output-*`、根目录 jar、源码 zip 和 IDE 配置不应提交。
- 如需使用简历 AI 功能，请通过 `RESUME_AI_API_KEY` 等环境变量配置密钥。

---

- 项目周期：2026 年 7 月 20 日至 2026 年 7 月 29 日
- 小组名称：银河系
- 指导老师：万老师
