# 高校实验室管理系统（JeecgBoot 实验室模块）

基于 **JeecgBoot 3.9.5** 的高校实验室管理系统业务模块，覆盖实验室台账、设备、耗材、预约、借用、巡检、隐患整改、安全准入、信用记录和数据看板。

这个仓库不是把整份 JeecgBoot 框架重新上传，而是把实验室业务模块单独整理出来，方便阅读、复用和二次开发。仓库包含：

- 后端业务模块 `jeecg-module-lab`（10 个业务包）
- 前端页面 `views/lab`（10 个页面目录，40 个文件）
- MySQL 初始化脚本（11 张业务表 + 字典 + 菜单权限）
- 需求分析、PRD、开发过程、部署说明、测试记录和用户手册
- 需求分析、流程图、泳道图、架构图和开发甘特图

## 功能模块

| 模块 | 主要功能 |
|---|---|
| 数据看板 | 实验室使用率、设备资产、预约趋势、借用逾期、隐患、低库存、准入到期与闲置设备 |
| 实验室台账 | 实验室编号唯一、开放时段、安全等级、责任人、启停状态 |
| 设备台账 | 设备编号唯一、类型、原值、状态、所属实验室、按实验室查询 |
| 耗材管理 | 耗材台账、库存、安全库存、入库、领用、报废、流水和低库存预警 |
| 预约管理 | 时段冲突检测、预约设备明细、审批/驳回/取消、主表与子表一致性 |
| 借用管理 | 借出、归还验收、逾期刷新、损坏赔偿、信用分联动 |
| 巡检记录 | 巡检项、巡检结果、隐患数量、巡检单号自动生成 |
| 隐患整改 | 待整改 → 整改中 → 待复查 → 已销号；复查不通过退回整改中 |
| 安全准入 | 准入等级、考试成绩、有效期、资格校验、到期提醒 |
| 信用记录 | 加分/扣分、业务类型、关联单据、个人分数与排行 |

## 技术栈

- 后端：Spring Boot 3、MyBatis-Plus、Shiro、JDK 17
- 前端：Vue 3、Vite、Ant Design Vue、pnpm、ECharts
- 数据库：MySQL 8
- 缓存：Redis
- 框架：JeecgBoot 3.9.5

## 仓库结构

```text
jeecg-lab-management/
├── backend/
│   └── jeecg-module-lab/          # Maven 业务模块
│       ├── pom.xml
│       └── src/main/java/org/jeecg/modules/lab/
│           ├── room/              # 实验室
│           ├── device/            # 设备
│           ├── booking/           # 预约
│           ├── consumable/        # 耗材与流水
│           ├── borrow/            # 借用
│           ├── inspection/        # 巡检
│           ├── hazard/            # 隐患
│           ├── access/            # 安全准入
│           ├── credit/            # 信用
│           └── analytics/         # 数据看板
├── frontend/
│   └── views/lab/                 # 10 个 Vue3 页面目录
├── sql/
│   ├── lab-mysql.sql              # 一期：实验室/设备/预约
│   └── lab-mysql-part2.sql        # 二期：耗材/借用/巡检/隐患/准入/信用
├── docs/
│   ├── 开发说明.md
│   ├── 需求分析说明书.docx
│   ├── 产品需求文档_PRD_V1.2.docx
│   ├── 产品需求文档_PRD_V1.2.pdf
│   ├── 开发过程文档_V1.0.docx
│   ├── 开发过程文档_V1.0.pdf
│   ├── 部署说明.md
│   ├── 测试报告.md
│   ├── 用户手册.md
│   └── figures/                   # 结构图、业务流程图、泳道图、架构图、甘特图
├── integration/
│   └── README.md                  # 接入 JeecgBoot 的改造点
└── README.md
```

## 快速接入 JeecgBoot 3.9.5

> 这是“业务模块”，运行前需要有一个可用的 JeecgBoot 3.9.5 工程。

1. 把 `backend/jeecg-module-lab` 复制到主工程：
   `jeecg-boot/jeecg-boot-module/jeecg-module-lab`

2. 在 `jeecg-boot/jeecg-boot-module/pom.xml` 的 `<modules>` 中加入：

   ```xml
   <module>jeecg-module-lab</module>
   ```

3. 在 `jeecg-boot/jeecg-module-system/jeecg-system-start/pom.xml` 中加入依赖：

   ```xml
   <dependency>
       <groupId>org.jeecgframework.boot3</groupId>
       <artifactId>jeecg-module-lab</artifactId>
       <version>${jeecgboot.version}</version>
   </dependency>
   ```

4. 依次执行数据库脚本：

   ```bash
   mysql -u root -p jeecg-boot < sql/lab-mysql.sql
   mysql -u root -p jeecg-boot < sql/lab-mysql-part2.sql
   ```

5. 把 `frontend/views/lab` 复制到：
   `jeecgboot-vue3/src/views/lab`

6. 重新登录系统，前端会从菜单表读取实验室管理菜单。默认账号 `admin / 123456`。

更细的步骤见 [`integration/README.md`](integration/README.md) 和 [`docs/部署说明.md`](docs/部署说明.md)。

## 数据库对象

共 11 张业务表：

`lab_room`、`lab_device`、`lab_booking`、`lab_booking_device`、`lab_consumable`、`lab_consumable_record`、`lab_borrow`、`lab_inspection`、`lab_hazard`、`lab_access`、`lab_credit_record`。

一期字典 5 个/17 项，二期新增 9 个字典/30 项；菜单从 3 个子菜单扩展到 10 个子菜单 + 41 个按钮权限。

## 核心设计

- **预约时段冲突**：用“开始时间 < 本次结束 且 结束时间 > 本次开始”的区间相交判断，提交时校验、审批前二次校验，编辑时排除自身。
- **预约审批状态机**：待审核 → 已通过/已驳回；待审核/已通过 → 已取消；驳回必须填写意见；审批人和时间由后端从登录用户获取。
- **主子表一致性**：预约主表与设备明细在一个事务内维护；编辑时子表先删后插，删除主表级联清理明细。
- **耗材库存**：入库/领用后更新库存并写流水，库存不足时拒绝领用；低库存清单用于看板预警。
- **借用信用联动**：归还验收按完好/损坏分别处理，逾期自动刷新并联动信用分。
- **隐患闭环**：登记 → 提交整改 → 复查；复查不通过退回整改中，复查人由后端自动填充。
- **准入校验**：按人员、实验室查有效准入资格，返回通过/拒绝原因；30 天内到期清单用于提醒。
- **数据看板**：一次聚合接口返回 12 个数据块，减少前端多次请求。

## 科创任务考核材料

按 `科创任务考核-学生.xlsx` 整理的课程材料放在 [`course_materials/`](course_materials/README.md)，包括项目计划、15 周周报、考勤、分工/个人贡献、测试用例、部署包、项目报告、答辩 PPT、互评表、成果佐证说明和答辩质询准备。演示视频按用户要求不提交。

## 文档

- [开发说明](docs/开发说明.md)
- [需求分析说明书](docs/需求分析说明书.docx)
- [产品需求文档 PRD V1.2](docs/产品需求文档_PRD_V1.2.pdf)
- [开发过程文档 V1.0](docs/开发过程文档_V1.0.pdf)
- [部署说明](docs/部署说明.md)
- [测试报告](docs/测试报告.md)
- [用户手册](docs/用户手册.md)

## 图示

![实验室管理系统功能结构](docs/figures/fig01_功能结构图_业务管理.png)

![总体业务流程图](docs/figures/fig03_总体业务流程图.png)

![产品架构图](docs/figures/fig15_产品架构图.png)

## 说明

- 本仓库只包含实验室业务模块，不包含 JeecgBoot 框架完整源码。
- 前端页面依赖 JeecgBoot 的 `BasicTable`、`BasicForm`、`useTable`、`useModal`、`v-auth` 和字典组件。
- 数据库连接、Redis、账号密码等配置仍使用主工程的 `application.yml`，本仓库不提交敏感配置。
- 运行环境以主工程说明为准，推荐 JDK 17 + Node 18+ + pnpm + MySQL 8 + Redis。

## 作者

- 秦磊
- 学号：2303280144
- 泉州信息工程学院 · 数据科学与大数据技术
