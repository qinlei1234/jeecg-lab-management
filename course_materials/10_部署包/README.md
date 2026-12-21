# 部署包说明

本目录提供实验室管理系统所需的基础设施 Docker 配置（MySQL 8 + Redis 7），用于课程演示和本地部署。JeecgBoot 后端与 Vue3 前端仍需使用主工程构建和启动，完整步骤见 `docs/部署说明.md` 和 `integration/README.md`。

## 1. 启动数据库与 Redis

在 `course_materials/10_部署包` 目录执行：

```bash
docker compose up -d
```

首次启动且 `mysql_data` 为空时，MySQL 会自动执行：

- `../../sql/lab-mysql.sql`
- `../../sql/lab-mysql-part2.sql`

执行顺序由挂载文件名 `00-`、`01-` 保证。

如果之前已经启动过并初始化了数据库，修改 SQL 后不会自动重新执行；需要手动执行 SQL 或删除数据卷重新初始化。删除数据卷会丢失数据，操作前先备份：

```bash
docker compose down
docker volume rm jeecg-lab_mysql_data
```

## 2. 配置

可以创建 `.env` 文件覆盖默认值：

```dotenv
MYSQL_ROOT_PASSWORD=root
MYSQL_DATABASE=jeecg-boot
MYSQL_PORT=3306
REDIS_PORT=6379
```

并在 JeecgBoot 主工程的 `application.yml` 中配置对应的数据库地址、用户名和密码。

## 3. 启动后端和前端

```bash
# 后端
cd <主工程>\jeecg-boot
mvn -pl jeecg-module-system/jeecg-system-start -am -DskipTests package
# 运行生成的 jar

# 前端
cd <主工程>\jeecgboot-vue3
pnpm install
pnpm dev
```

访问 `http://localhost:3100`，默认账号 `admin / 123456`。

## 4. 说明

- 本目录没有包含完整 JeecgBoot 后端镜像和前端镜像，因为本项目仓库只包含实验室业务模块。
- 如需完整容器化，建议在完整主工程中分别为后端和前端编写 Dockerfile，再在本 compose 文件中增加 backend/frontend 服务。
- 不要将数据库密码、Redis 密码提交到公开仓库。
