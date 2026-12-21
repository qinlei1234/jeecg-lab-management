# 接入 JeecgBoot 3.9.5

本仓库只包含实验室业务模块，不是完整 JeecgBoot 工程。接入步骤如下。

## 1. 后端模块

把 `backend/jeecg-module-lab` 复制到主工程：

```text
jeecg-boot/jeecg-boot-module/jeecg-module-lab
```

在 `jeecg-boot/jeecg-boot-module/pom.xml` 的 `<modules>` 中加入：

```xml
<module>jeecg-module-lab</module>
```

在 `jeecg-boot/jeecg-module-system/jeecg-system-start/pom.xml` 中加入：

```xml
<dependency>
    <groupId>org.jeecgframework.boot3</groupId>
    <artifactId>jeecg-module-lab</artifactId>
    <version>${jeecgboot.version}</version>
</dependency>
```

Mapper 扫描由主工程已有的 `@MapperScan({"org.jeecg.**.mapper*"})` 覆盖，不需要额外配置。

## 2. 数据库

在 JeecgBoot 数据库（默认 `jeecg-boot`）上依次执行：

```bash
mysql -u root -p jeecg-boot < sql/lab-mysql.sql
mysql -u root -p jeecg-boot < sql/lab-mysql-part2.sql
```

脚本会创建 11 张业务表、字典、菜单和按钮权限。脚本中包含 `DROP TABLE IF EXISTS`，不要在有正式数据的库上直接跑；已有数据时请先备份或改成增量脚本。

## 3. 前端页面

把 `frontend/views/lab` 复制到：

```text
jeecgboot-vue3/src/views/lab
```

页面使用 JeecgBoot 的 `BasicTable`、`BasicForm`、`useTable`、`useModal`、`v-auth` 和 `JDictSelectTag`，必须放在 JeecgBoot Vue3 工程中使用。

## 4. 菜单与权限

菜单和按钮权限由 SQL 写入 `sys_permission`，不需要手工建路由。重新登录后台或清掉菜单缓存后，左侧会出现“实验室管理”。

- 一级菜单：`/lab`
- 二期 10 个子菜单：数据看板、实验室台账、设备台账、耗材管理、预约管理、借用管理、巡检记录、隐患整改、安全准入、信用记录
- 按钮权限：一期 13 个，二期扩展到 41 个

注意：JeecgBoot 判断一级菜单时 `parent_id` 必须是空串 `''`，不能写 `'0'`，否则菜单查询出来也不会挂到树上。

## 5. 验证

后端编译（先停掉占用 jar 的服务）：

```powershell
$env:JAVA_HOME='C:\Program Files\Java\jdk-17'
$env:PATH="$env:JAVA_HOME\bin;$env:PATH"
cd <主工程>\jeecg-boot
mvn -pl jeecg-module-system/jeecg-system-start -am -DskipTests package
```

前端：

```bash
cd <主工程>\jeecgboot-vue3
pnpm install
pnpm dev
```

默认前端地址 `http://localhost:3100`，后端 `8080`，默认账号 `admin / 123456`。

首次登录后建议先确认：

1. 左侧出现“实验室管理”；
2. 数据看板能请求 `/lab/analytics/dashboard`；
3. 实验室、设备、预约列表能正常分页；
4. 预约冲突检测和审批按钮权限正常。

## 6. 常见问题

- **前端 404**：确认页面复制到了 `src/views/lab`，且菜单组件路径为 `lab/xxx/index`。
- **菜单不显示**：先重新登录；再检查 `sys_permission.parent_id` 是否为空串。
- **后端启动找不到 Mapper**：确认 `jeecg-module-lab` 已作为 Maven module 加入，并被 start 模块依赖。
- **JDK 版本错误**：JeecgBoot 3.9.5 需要 JDK 17，不是 JDK 8。
- **Redis/MySQL 连接失败**：本仓库不提供数据库密码，使用主工程自己的配置文件。
