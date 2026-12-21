-- ----------------------------------------------------------------------------
-- 高校实验室管理系统 —— 二期数据库脚本（补全需求文档 FR-2xx ~ FR-6xx）
-- 在 lab-mysql.sql 之后执行：mysql -uroot -p123456 jeecg-boot < lab-mysql-part2.sql
-- 新增：耗材台账/耗材流水、设备借用、巡检记录、隐患整改、安全准入、信用分记录
-- 说明：所有表均不需要 tenant_id（MybatisPlusSaasConfig.ignoreTable 对清单外表跳过租户逻辑）
-- ----------------------------------------------------------------------------
SET NAMES utf8mb4;

-- ============================ 1. 耗材台账（FR-204） ============================
DROP TABLE IF EXISTS `lab_consumable`;
CREATE TABLE `lab_consumable` (
  `id`                varchar(36)   NOT NULL           COMMENT '主键ID',
  `consumable_code`   varchar(50)   NOT NULL           COMMENT '耗材编号',
  `consumable_name`   varchar(100)  NOT NULL           COMMENT '耗材名称',
  `spec`              varchar(100)  DEFAULT NULL       COMMENT '规格型号',
  `unit`              varchar(20)   DEFAULT NULL       COMMENT '计量单位',
  `stock_num`         int           DEFAULT 0          COMMENT '当前库存',
  `safety_stock`      int           DEFAULT 0          COMMENT '安全库存（低于该值触发预警）',
  `unit_price`        decimal(12,2) DEFAULT NULL       COMMENT '单价（元）',
  `room_id`           varchar(36)   DEFAULT NULL       COMMENT '存放实验室ID',
  `room_name`         varchar(100)  DEFAULT NULL       COMMENT '存放实验室名称',
  `consumable_status` varchar(2)    DEFAULT '1'        COMMENT '状态（字典 lab_consumable_status）',
  `remark`            varchar(500)  DEFAULT NULL       COMMENT '备注',
  `create_by`         varchar(32)   DEFAULT NULL       COMMENT '创建人',
  `create_time`       datetime      DEFAULT NULL       COMMENT '创建时间',
  `update_by`         varchar(32)   DEFAULT NULL       COMMENT '更新人',
  `update_time`       datetime      DEFAULT NULL       COMMENT '更新时间',
  `sys_org_code`      varchar(64)   DEFAULT NULL       COMMENT '所属部门',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_lab_consumable_code` (`consumable_code`),
  KEY `idx_lab_consumable_room` (`room_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='耗材台账';

-- ============================ 2. 耗材出入库流水（FR-204/FR-402） ============================
DROP TABLE IF EXISTS `lab_consumable_record`;
CREATE TABLE `lab_consumable_record` (
  `id`              varchar(36)  NOT NULL      COMMENT '主键ID',
  `consumable_id`   varchar(36)  NOT NULL      COMMENT '耗材ID',
  `consumable_name` varchar(100) DEFAULT NULL  COMMENT '耗材名称（冗余）',
  `record_type`     varchar(2)   NOT NULL      COMMENT '类型（字典 lab_record_type：1入库 2领用 3报废）',
  `num`             int          NOT NULL      COMMENT '数量',
  `before_num`      int          DEFAULT NULL  COMMENT '操作前库存',
  `after_num`       int          DEFAULT NULL  COMMENT '操作后库存',
  `handler_id`      varchar(32)  DEFAULT NULL  COMMENT '经办人ID',
  `handler_name`    varchar(50)  DEFAULT NULL  COMMENT '经办人/领用人',
  `room_id`         varchar(36)  DEFAULT NULL  COMMENT '关联实验室ID',
  `room_name`       varchar(100) DEFAULT NULL  COMMENT '关联实验室名称',
  `record_time`     datetime     DEFAULT NULL  COMMENT '发生时间',
  `remark`          varchar(500) DEFAULT NULL  COMMENT '备注',
  `create_by`       varchar(32)  DEFAULT NULL  COMMENT '创建人',
  `create_time`     datetime     DEFAULT NULL  COMMENT '创建时间',
  `update_by`       varchar(32)  DEFAULT NULL  COMMENT '更新人',
  `update_time`     datetime     DEFAULT NULL  COMMENT '更新时间',
  `sys_org_code`    varchar(64)  DEFAULT NULL  COMMENT '所属部门',
  PRIMARY KEY (`id`),
  KEY `idx_lab_cr_consumable` (`consumable_id`),
  KEY `idx_lab_cr_time` (`record_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='耗材出入库流水';

-- ============================ 3. 设备借用单（FR-401/FR-403/FR-404/FR-405） ============================
DROP TABLE IF EXISTS `lab_borrow`;
CREATE TABLE `lab_borrow` (
  `id`               varchar(36)   NOT NULL       COMMENT '主键ID',
  `borrow_no`        varchar(50)   DEFAULT NULL   COMMENT '借用单号（自动生成）',
  `device_id`        varchar(36)   NOT NULL       COMMENT '设备ID',
  `device_name`      varchar(100)  DEFAULT NULL   COMMENT '设备名称（冗余）',
  `device_code`      varchar(50)   DEFAULT NULL   COMMENT '设备编号（冗余）',
  `borrower_id`      varchar(32)   DEFAULT NULL   COMMENT '借用人ID',
  `borrower_name`    varchar(50)   NOT NULL       COMMENT '借用人姓名',
  `contact_phone`    varchar(20)   DEFAULT NULL   COMMENT '联系电话',
  `room_id`          varchar(36)   DEFAULT NULL   COMMENT '所属实验室ID',
  `room_name`        varchar(100)  DEFAULT NULL   COMMENT '所属实验室名称',
  `borrow_time`      datetime      NOT NULL       COMMENT '借出时间',
  `due_time`         datetime      NOT NULL       COMMENT '应归还时间',
  `return_time`      datetime      DEFAULT NULL   COMMENT '实际归还时间',
  `borrow_status`    varchar(2)    DEFAULT '1'    COMMENT '状态（字典 lab_borrow_status：1借用中 2已归还 3已逾期 4损坏赔偿）',
  `purpose`          varchar(500)  DEFAULT NULL   COMMENT '借用用途',
  `device_condition` varchar(2)    DEFAULT NULL   COMMENT '归还完好性（字典 lab_device_condition：1完好 2损坏 3缺失）',
  `damage_remark`    varchar(500)  DEFAULT NULL   COMMENT '损坏/缺失说明',
  `compensation`     decimal(12,2) DEFAULT NULL   COMMENT '赔偿金额（元）',
  `credit_deduct`    int           DEFAULT 0      COMMENT '扣减信用分',
  `return_handler`   varchar(50)   DEFAULT NULL   COMMENT '归还验收人',
  `remark`           varchar(500)  DEFAULT NULL   COMMENT '备注',
  `create_by`        varchar(32)   DEFAULT NULL   COMMENT '创建人',
  `create_time`      datetime      DEFAULT NULL   COMMENT '创建时间',
  `update_by`        varchar(32)   DEFAULT NULL   COMMENT '更新人',
  `update_time`      datetime      DEFAULT NULL   COMMENT '更新时间',
  `sys_org_code`     varchar(64)   DEFAULT NULL   COMMENT '所属部门',
  PRIMARY KEY (`id`),
  KEY `idx_lab_borrow_device` (`device_id`),
  KEY `idx_lab_borrow_status` (`borrow_status`),
  KEY `idx_lab_borrow_due` (`due_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='设备借用单';

-- ============================ 4. 巡检记录（FR-503） ============================
DROP TABLE IF EXISTS `lab_inspection`;
CREATE TABLE `lab_inspection` (
  `id`             varchar(36)  NOT NULL      COMMENT '主键ID',
  `inspection_no`  varchar(50)  DEFAULT NULL  COMMENT '巡检单号（自动生成）',
  `room_id`        varchar(36)  NOT NULL      COMMENT '实验室ID',
  `room_name`      varchar(100) DEFAULT NULL  COMMENT '实验室名称（冗余）',
  `inspector_id`   varchar(32)  DEFAULT NULL  COMMENT '巡检人ID',
  `inspector_name` varchar(50)  DEFAULT NULL  COMMENT '巡检人姓名',
  `inspect_time`   datetime     NOT NULL      COMMENT '巡检时间',
  `inspect_result` varchar(2)   DEFAULT '1'   COMMENT '巡检结果（1正常 2发现隐患）',
  `hazard_count`   int          DEFAULT 0     COMMENT '发现隐患数量',
  `inspect_items`  varchar(500) DEFAULT NULL  COMMENT '巡检项摘要（用电/消防/卫生/设备/危化品）',
  `remark`         varchar(500) DEFAULT NULL  COMMENT '备注',
  `create_by`      varchar(32)  DEFAULT NULL  COMMENT '创建人',
  `create_time`    datetime     DEFAULT NULL  COMMENT '创建时间',
  `update_by`      varchar(32)  DEFAULT NULL  COMMENT '更新人',
  `update_time`    datetime     DEFAULT NULL  COMMENT '更新时间',
  `sys_org_code`   varchar(64)  DEFAULT NULL  COMMENT '所属部门',
  PRIMARY KEY (`id`),
  KEY `idx_lab_inspection_room` (`room_id`),
  KEY `idx_lab_inspection_time` (`inspect_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='实验室巡检记录';

-- ============================ 5. 隐患整改（FR-504） ============================
DROP TABLE IF EXISTS `lab_hazard`;
CREATE TABLE `lab_hazard` (
  `id`            varchar(36)  NOT NULL      COMMENT '主键ID',
  `hazard_no`     varchar(50)  DEFAULT NULL  COMMENT '隐患编号（自动生成）',
  `inspection_id` varchar(36)  DEFAULT NULL  COMMENT '来源巡检记录ID',
  `room_id`       varchar(36)  NOT NULL      COMMENT '实验室ID',
  `room_name`     varchar(100) DEFAULT NULL  COMMENT '实验室名称（冗余）',
  `hazard_desc`   varchar(500) NOT NULL      COMMENT '隐患描述',
  `hazard_level`  varchar(2)   DEFAULT '1'   COMMENT '隐患等级（字典 lab_hazard_level：1一般 2较大 3重大）',
  `hazard_status` varchar(2)   DEFAULT '1'   COMMENT '状态（字典 lab_hazard_status：1待整改 2整改中 3待复查 4已销号）',
  `duty_person`   varchar(50)  DEFAULT NULL  COMMENT '整改责任人',
  `deadline`      datetime     DEFAULT NULL  COMMENT '整改期限',
  `rectify_desc`  varchar(500) DEFAULT NULL  COMMENT '整改说明',
  `rectify_time`  datetime     DEFAULT NULL  COMMENT '整改完成时间',
  `review_person` varchar(50)  DEFAULT NULL  COMMENT '复查人',
  `review_time`   datetime     DEFAULT NULL  COMMENT '复查时间',
  `review_remark` varchar(500) DEFAULT NULL  COMMENT '复查意见',
  `overdue_flag`  varchar(2)   DEFAULT '0'   COMMENT '是否逾期（0否 1是）',
  `remark`        varchar(500) DEFAULT NULL  COMMENT '备注',
  `create_by`     varchar(32)  DEFAULT NULL  COMMENT '创建人',
  `create_time`   datetime     DEFAULT NULL  COMMENT '创建时间',
  `update_by`     varchar(32)  DEFAULT NULL  COMMENT '更新人',
  `update_time`   datetime     DEFAULT NULL  COMMENT '更新时间',
  `sys_org_code`  varchar(64)  DEFAULT NULL  COMMENT '所属部门',
  PRIMARY KEY (`id`),
  KEY `idx_lab_hazard_room` (`room_id`),
  KEY `idx_lab_hazard_status` (`hazard_status`),
  KEY `idx_lab_hazard_level` (`hazard_level`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='实验室隐患整改';

-- ============================ 6. 安全准入资格（FR-104/FR-501/FR-502） ============================
DROP TABLE IF EXISTS `lab_access`;
CREATE TABLE `lab_access` (
  `id`            varchar(36)  NOT NULL      COMMENT '主键ID',
  `user_id`       varchar(32)  DEFAULT NULL  COMMENT '用户ID',
  `user_name`     varchar(50)  NOT NULL      COMMENT '用户姓名',
  `room_id`       varchar(36)  DEFAULT NULL  COMMENT '适用实验室ID（为空表示全院通用）',
  `room_name`     varchar(100) DEFAULT NULL  COMMENT '适用实验室名称',
  `access_level`  varchar(2)   DEFAULT '1'   COMMENT '准入等级（字典 lab_access_level：1一级 2二级 3三级）',
  `exam_score`    int          DEFAULT NULL  COMMENT '安全考试成绩',
  `exam_time`     datetime     DEFAULT NULL  COMMENT '考试时间',
  `expire_time`   datetime     DEFAULT NULL  COMMENT '资格有效期至',
  `access_status` varchar(2)   DEFAULT '1'   COMMENT '状态（字典 lab_access_status：1有效 0失效）',
  `remark`        varchar(500) DEFAULT NULL  COMMENT '备注',
  `create_by`     varchar(32)  DEFAULT NULL  COMMENT '创建人',
  `create_time`   datetime     DEFAULT NULL  COMMENT '创建时间',
  `update_by`     varchar(32)  DEFAULT NULL  COMMENT '更新人',
  `update_time`   datetime     DEFAULT NULL  COMMENT '更新时间',
  `sys_org_code`  varchar(64)  DEFAULT NULL  COMMENT '所属部门',
  PRIMARY KEY (`id`),
  KEY `idx_lab_access_user` (`user_id`),
  KEY `idx_lab_access_status` (`access_status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='实验室安全准入资格';

-- ============================ 7. 信用分变动记录（FR-105/FR-403/FR-404/FR-505） ============================
DROP TABLE IF EXISTS `lab_credit_record`;
CREATE TABLE `lab_credit_record` (
  `id`           varchar(36)  NOT NULL     COMMENT '主键ID',
  `user_id`      varchar(32)  DEFAULT NULL COMMENT '用户ID',
  `user_name`    varchar(50)  NOT NULL     COMMENT '用户姓名',
  `change_score` int          NOT NULL     COMMENT '分值变动（正数为加分，负数为扣分）',
  `score_after`  int          DEFAULT NULL COMMENT '变动后信用分',
  `biz_type`     varchar(2)   DEFAULT '6'  COMMENT '业务类型（字典 lab_credit_biz）',
  `biz_id`       varchar(36)  DEFAULT NULL COMMENT '关联业务单据ID',
  `reason`       varchar(500) DEFAULT NULL COMMENT '变动原因',
  `record_time`  datetime     DEFAULT NULL COMMENT '发生时间',
  `create_by`    varchar(32)  DEFAULT NULL COMMENT '创建人',
  `create_time`  datetime     DEFAULT NULL COMMENT '创建时间',
  `update_by`    varchar(32)  DEFAULT NULL COMMENT '更新人',
  `update_time`  datetime     DEFAULT NULL COMMENT '更新时间',
  `sys_org_code` varchar(64)  DEFAULT NULL COMMENT '所属部门',
  PRIMARY KEY (`id`),
  KEY `idx_lab_credit_user` (`user_id`),
  KEY `idx_lab_credit_time` (`record_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户信用分变动记录';

-- ============================ 8. 追加数据字典 ============================
DELETE FROM `sys_dict_item` WHERE `dict_id` LIKE 'lab-dict-%' AND `dict_id` IN
 ('lab-dict-consumable-status','lab-dict-record-type','lab-dict-borrow-status','lab-dict-device-condition',
  'lab-dict-hazard-level','lab-dict-hazard-status','lab-dict-access-level','lab-dict-access-status','lab-dict-credit-biz');
DELETE FROM `sys_dict` WHERE `id` IN
 ('lab-dict-consumable-status','lab-dict-record-type','lab-dict-borrow-status','lab-dict-device-condition',
  'lab-dict-hazard-level','lab-dict-hazard-status','lab-dict-access-level','lab-dict-access-status','lab-dict-credit-biz');

INSERT INTO `sys_dict` (`id`,`dict_name`,`dict_code`,`description`,`del_flag`,`create_by`,`create_time`,`type`,`tenant_id`) VALUES
('lab-dict-consumable-status','耗材状态','lab_consumable_status','耗材台账-状态',0,'admin',NOW(),1,0),
('lab-dict-record-type','出入库类型','lab_record_type','耗材流水-业务类型',0,'admin',NOW(),1,0),
('lab-dict-borrow-status','借用状态','lab_borrow_status','设备借用-状态',0,'admin',NOW(),1,0),
('lab-dict-device-condition','归还完好性','lab_device_condition','设备借用-归还验收',0,'admin',NOW(),1,0),
('lab-dict-hazard-level','隐患等级','lab_hazard_level','隐患整改-等级',0,'admin',NOW(),1,0),
('lab-dict-hazard-status','隐患状态','lab_hazard_status','隐患整改-流转状态',0,'admin',NOW(),1,0),
('lab-dict-access-level','准入等级','lab_access_level','安全准入-等级',0,'admin',NOW(),1,0),
('lab-dict-access-status','准入状态','lab_access_status','安全准入-状态',0,'admin',NOW(),1,0),
('lab-dict-credit-biz','信用变动类型','lab_credit_biz','信用分-业务类型',0,'admin',NOW(),1,0);

INSERT INTO `sys_dict_item` (`id`,`dict_id`,`item_text`,`item_value`,`item_color`,`sort_order`,`status`,`create_by`,`create_time`) VALUES
('lab-di-cs-1','lab-dict-consumable-status','在库','1','#52c41a',1,1,'admin',NOW()),
('lab-di-cs-0','lab-dict-consumable-status','停用','0','#d9d9d9',2,1,'admin',NOW()),
('lab-di-rt-1','lab-dict-record-type','入库','1','#1890ff',1,1,'admin',NOW()),
('lab-di-rt-2','lab-dict-record-type','领用','2','#52c41a',2,1,'admin',NOW()),
('lab-di-rt-3','lab-dict-record-type','报废','3','#f5222d',3,1,'admin',NOW()),
('lab-di-brs-1','lab-dict-borrow-status','借用中','1','#1890ff',1,1,'admin',NOW()),
('lab-di-brs-2','lab-dict-borrow-status','已归还','2','#52c41a',2,1,'admin',NOW()),
('lab-di-brs-3','lab-dict-borrow-status','已逾期','3','#f5222d',3,1,'admin',NOW()),
('lab-di-brs-4','lab-dict-borrow-status','损坏赔偿','4','#faad14',4,1,'admin',NOW()),
('lab-di-dc-1','lab-dict-device-condition','完好','1','#52c41a',1,1,'admin',NOW()),
('lab-di-dc-2','lab-dict-device-condition','损坏','2','#f5222d',2,1,'admin',NOW()),
('lab-di-dc-3','lab-dict-device-condition','缺失','3','#faad14',3,1,'admin',NOW()),
('lab-di-hl-1','lab-dict-hazard-level','一般','1','#52c41a',1,1,'admin',NOW()),
('lab-di-hl-2','lab-dict-hazard-level','较大','2','#faad14',2,1,'admin',NOW()),
('lab-di-hl-3','lab-dict-hazard-level','重大','3','#f5222d',3,1,'admin',NOW()),
('lab-di-hs-1','lab-dict-hazard-status','待整改','1','#f5222d',1,1,'admin',NOW()),
('lab-di-hs-2','lab-dict-hazard-status','整改中','2','#faad14',2,1,'admin',NOW()),
('lab-di-hs-3','lab-dict-hazard-status','待复查','3','#1890ff',3,1,'admin',NOW()),
('lab-di-hs-4','lab-dict-hazard-status','已销号','4','#52c41a',4,1,'admin',NOW()),
('lab-di-al-1','lab-dict-access-level','一级（基础）','1','#52c41a',1,1,'admin',NOW()),
('lab-di-al-2','lab-dict-access-level','二级（进阶）','2','#faad14',2,1,'admin',NOW()),
('lab-di-al-3','lab-dict-access-level','三级（高危）','3','#f5222d',3,1,'admin',NOW()),
('lab-di-as-1','lab-dict-access-status','有效','1','#52c41a',1,1,'admin',NOW()),
('lab-di-as-0','lab-dict-access-status','失效','0','#d9d9d9',2,1,'admin',NOW()),
('lab-di-cb-1','lab-dict-credit-biz','逾期未还','1','#f5222d',1,1,'admin',NOW()),
('lab-di-cb-2','lab-dict-credit-biz','损坏赔偿','2','#faad14',2,1,'admin',NOW()),
('lab-di-cb-3','lab-dict-credit-biz','违规操作','3','#f5222d',3,1,'admin',NOW()),
('lab-di-cb-4','lab-dict-credit-biz','爽约未签到','4','#faad14',4,1,'admin',NOW()),
('lab-di-cb-5','lab-dict-credit-biz','按时归还','5','#52c41a',5,1,'admin',NOW()),
('lab-di-cb-6','lab-dict-credit-biz','其他','6',NULL,6,1,'admin',NOW());

-- ============================ 9. 追加菜单与按钮权限 ============================
DELETE FROM `sys_role_permission` WHERE `permission_id` LIKE 'lab-menu-%' OR `permission_id` LIKE 'lab-btn-%';
DELETE FROM `sys_permission` WHERE `id` LIKE 'lab-menu-%' OR `id` LIKE 'lab-btn-%';

-- 9.1 一级菜单（注意：parent_id 必须为空串，框架以此判定根节点）
INSERT INTO `sys_permission`
(`id`,`parent_id`,`name`,`url`,`component`,`is_route`,`component_name`,`redirect`,`menu_type`,`perms`,`perms_type`,`sort_no`,`always_show`,`icon`,`is_leaf`,`keep_alive`,`hidden`,`hide_tab`,`description`,`create_by`,`create_time`,`del_flag`,`rule_flag`,`status`,`internal_or_external`)
VALUES
('lab-menu-root','','实验室管理','/lab','layouts/default/index',1,NULL,NULL,0,NULL,'1',8.00,0,'ant-design:experiment-outlined',0,0,0,0,'实验室管理系统主菜单','admin',NOW(),0,0,'1',0);

-- 9.2 子菜单
INSERT INTO `sys_permission`
(`id`,`parent_id`,`name`,`url`,`component`,`is_route`,`component_name`,`redirect`,`menu_type`,`perms`,`perms_type`,`sort_no`,`always_show`,`icon`,`is_leaf`,`keep_alive`,`hidden`,`hide_tab`,`description`,`create_by`,`create_time`,`del_flag`,`rule_flag`,`status`,`internal_or_external`)
VALUES
('lab-menu-dashboard','lab-menu-root','数据看板','/lab/dashboard','lab/dashboard/index',1,'LabDashboard',NULL,1,NULL,'1',1.00,0,'ant-design:dashboard-outlined',1,0,0,0,'实验室运行数据看板','admin',NOW(),0,0,'1',0),
('lab-menu-room','lab-menu-root','实验室台账','/lab/room','lab/room/index',1,'LabRoom',NULL,1,NULL,'1',2.00,0,'ant-design:home-outlined',1,0,0,0,'实验室基础信息维护','admin',NOW(),0,0,'1',0),
('lab-menu-device','lab-menu-root','设备台账','/lab/device','lab/device/index',1,'LabDevice',NULL,1,NULL,'1',3.00,0,'ant-design:laptop-outlined',1,0,0,0,'设备基础信息维护','admin',NOW(),0,0,'1',0),
('lab-menu-consumable','lab-menu-root','耗材管理','/lab/consumable','lab/consumable/index',1,'LabConsumable',NULL,1,NULL,'1',4.00,0,'ant-design:gift-outlined',1,0,0,0,'耗材台账与出入库','admin',NOW(),0,0,'1',0),
('lab-menu-booking','lab-menu-root','预约管理','/lab/booking','lab/booking/index',1,'LabBooking',NULL,1,NULL,'1',5.00,0,'ant-design:schedule-outlined',1,0,0,0,'实验室预约申请与审批','admin',NOW(),0,0,'1',0),
('lab-menu-borrow','lab-menu-root','借用管理','/lab/borrow','lab/borrow/index',1,'LabBorrow',NULL,1,NULL,'1',6.00,0,'ant-design:swap-outlined',1,0,0,0,'设备借出与归还','admin',NOW(),0,0,'1',0),
('lab-menu-inspection','lab-menu-root','巡检记录','/lab/inspection','lab/inspection/index',1,'LabInspection',NULL,1,NULL,'1',7.00,0,'ant-design:safety-certificate-outlined',1,0,0,0,'实验室安全巡检','admin',NOW(),0,0,'1',0),
('lab-menu-hazard','lab-menu-root','隐患整改','/lab/hazard','lab/hazard/index',1,'LabHazard',NULL,1,NULL,'1',8.00,0,'ant-design:alert-outlined',1,0,0,0,'隐患登记与整改闭环','admin',NOW(),0,0,'1',0),
('lab-menu-access','lab-menu-root','安全准入','/lab/access','lab/access/index',1,'LabAccess',NULL,1,NULL,'1',9.00,0,'ant-design:idcard-outlined',1,0,0,0,'安全准入资格与考试','admin',NOW(),0,0,'1',0),
('lab-menu-credit','lab-menu-root','信用记录','/lab/credit','lab/credit/index',1,'LabCreditRecord',NULL,1,NULL,'1',10.00,0,'ant-design:star-outlined',1,0,0,0,'用户信用分与违规记录','admin',NOW(),0,0,'1',0);

-- 9.3 按钮权限
INSERT INTO `sys_permission`
(`id`,`parent_id`,`name`,`url`,`component`,`is_route`,`component_name`,`redirect`,`menu_type`,`perms`,`perms_type`,`sort_no`,`always_show`,`icon`,`is_leaf`,`keep_alive`,`hidden`,`hide_tab`,`description`,`create_by`,`create_time`,`del_flag`,`rule_flag`,`status`,`internal_or_external`)
VALUES
('lab-btn-room-add','lab-menu-room','新增','','',0,NULL,NULL,2,'lab:room:add','1',1.00,0,NULL,1,0,0,0,NULL,'admin',NOW(),0,0,'1',0),
('lab-btn-room-edit','lab-menu-room','编辑','','',0,NULL,NULL,2,'lab:room:edit','1',2.00,0,NULL,1,0,0,0,NULL,'admin',NOW(),0,0,'1',0),
('lab-btn-room-del','lab-menu-room','删除','','',0,NULL,NULL,2,'lab:room:delete','1',3.00,0,NULL,1,0,0,0,NULL,'admin',NOW(),0,0,'1',0),
('lab-btn-room-export','lab-menu-room','导出','','',0,NULL,NULL,2,'lab:room:exportXls','1',4.00,0,NULL,1,0,0,0,NULL,'admin',NOW(),0,0,'1',0),
('lab-btn-dev-add','lab-menu-device','新增','','',0,NULL,NULL,2,'lab:device:add','1',1.00,0,NULL,1,0,0,0,NULL,'admin',NOW(),0,0,'1',0),
('lab-btn-dev-edit','lab-menu-device','编辑','','',0,NULL,NULL,2,'lab:device:edit','1',2.00,0,NULL,1,0,0,0,NULL,'admin',NOW(),0,0,'1',0),
('lab-btn-dev-del','lab-menu-device','删除','','',0,NULL,NULL,2,'lab:device:delete','1',3.00,0,NULL,1,0,0,0,NULL,'admin',NOW(),0,0,'1',0),
('lab-btn-dev-export','lab-menu-device','导出','','',0,NULL,NULL,2,'lab:device:exportXls','1',4.00,0,NULL,1,0,0,0,NULL,'admin',NOW(),0,0,'1',0),
('lab-btn-cons-add','lab-menu-consumable','新增','','',0,NULL,NULL,2,'lab:consumable:add','1',1.00,0,NULL,1,0,0,0,NULL,'admin',NOW(),0,0,'1',0),
('lab-btn-cons-edit','lab-menu-consumable','编辑','','',0,NULL,NULL,2,'lab:consumable:edit','1',2.00,0,NULL,1,0,0,0,NULL,'admin',NOW(),0,0,'1',0),
('lab-btn-cons-del','lab-menu-consumable','删除','','',0,NULL,NULL,2,'lab:consumable:delete','1',3.00,0,NULL,1,0,0,0,NULL,'admin',NOW(),0,0,'1',0),
('lab-btn-cons-export','lab-menu-consumable','导出','','',0,NULL,NULL,2,'lab:consumable:exportXls','1',4.00,0,NULL,1,0,0,0,NULL,'admin',NOW(),0,0,'1',0),
('lab-btn-cons-in','lab-menu-consumable','入库','','',0,NULL,NULL,2,'lab:consumable:in','1',5.00,0,NULL,1,0,0,0,NULL,'admin',NOW(),0,0,'1',0),
('lab-btn-cons-out','lab-menu-consumable','领用','','',0,NULL,NULL,2,'lab:consumable:out','1',6.00,0,NULL,1,0,0,0,NULL,'admin',NOW(),0,0,'1',0),
('lab-btn-book-add','lab-menu-booking','新增预约','','',0,NULL,NULL,2,'lab:booking:add','1',1.00,0,NULL,1,0,0,0,NULL,'admin',NOW(),0,0,'1',0),
('lab-btn-book-edit','lab-menu-booking','编辑','','',0,NULL,NULL,2,'lab:booking:edit','1',2.00,0,NULL,1,0,0,0,NULL,'admin',NOW(),0,0,'1',0),
('lab-btn-book-del','lab-menu-booking','删除','','',0,NULL,NULL,2,'lab:booking:delete','1',3.00,0,NULL,1,0,0,0,NULL,'admin',NOW(),0,0,'1',0),
('lab-btn-book-audit','lab-menu-booking','审批','','',0,NULL,NULL,2,'lab:booking:audit','1',4.00,0,NULL,1,0,0,0,NULL,'admin',NOW(),0,0,'1',0),
('lab-btn-book-export','lab-menu-booking','导出','','',0,NULL,NULL,2,'lab:booking:exportXls','1',5.00,0,NULL,1,0,0,0,NULL,'admin',NOW(),0,0,'1',0),
('lab-btn-bor-add','lab-menu-borrow','新增借用','','',0,NULL,NULL,2,'lab:borrow:add','1',1.00,0,NULL,1,0,0,0,NULL,'admin',NOW(),0,0,'1',0),
('lab-btn-bor-edit','lab-menu-borrow','编辑','','',0,NULL,NULL,2,'lab:borrow:edit','1',2.00,0,NULL,1,0,0,0,NULL,'admin',NOW(),0,0,'1',0),
('lab-btn-bor-del','lab-menu-borrow','删除','','',0,NULL,NULL,2,'lab:borrow:delete','1',3.00,0,NULL,1,0,0,0,NULL,'admin',NOW(),0,0,'1',0),
('lab-btn-bor-return','lab-menu-borrow','归还','','',0,NULL,NULL,2,'lab:borrow:return','1',4.00,0,NULL,1,0,0,0,NULL,'admin',NOW(),0,0,'1',0),
('lab-btn-bor-export','lab-menu-borrow','导出','','',0,NULL,NULL,2,'lab:borrow:exportXls','1',5.00,0,NULL,1,0,0,0,NULL,'admin',NOW(),0,0,'1',0),
('lab-btn-ins-add','lab-menu-inspection','新增巡检','','',0,NULL,NULL,2,'lab:inspection:add','1',1.00,0,NULL,1,0,0,0,NULL,'admin',NOW(),0,0,'1',0),
('lab-btn-ins-edit','lab-menu-inspection','编辑','','',0,NULL,NULL,2,'lab:inspection:edit','1',2.00,0,NULL,1,0,0,0,NULL,'admin',NOW(),0,0,'1',0),
('lab-btn-ins-del','lab-menu-inspection','删除','','',0,NULL,NULL,2,'lab:inspection:delete','1',3.00,0,NULL,1,0,0,0,NULL,'admin',NOW(),0,0,'1',0),
('lab-btn-ins-export','lab-menu-inspection','导出','','',0,NULL,NULL,2,'lab:inspection:exportXls','1',4.00,0,NULL,1,0,0,0,NULL,'admin',NOW(),0,0,'1',0),
('lab-btn-haz-add','lab-menu-hazard','登记隐患','','',0,NULL,NULL,2,'lab:hazard:add','1',1.00,0,NULL,1,0,0,0,NULL,'admin',NOW(),0,0,'1',0),
('lab-btn-haz-edit','lab-menu-hazard','编辑','','',0,NULL,NULL,2,'lab:hazard:edit','1',2.00,0,NULL,1,0,0,0,NULL,'admin',NOW(),0,0,'1',0),
('lab-btn-haz-del','lab-menu-hazard','删除','','',0,NULL,NULL,2,'lab:hazard:delete','1',3.00,0,NULL,1,0,0,0,NULL,'admin',NOW(),0,0,'1',0),
('lab-btn-haz-rectify','lab-menu-hazard','整改','','',0,NULL,NULL,2,'lab:hazard:rectify','1',4.00,0,NULL,1,0,0,0,NULL,'admin',NOW(),0,0,'1',0),
('lab-btn-haz-review','lab-menu-hazard','复查','','',0,NULL,NULL,2,'lab:hazard:review','1',5.00,0,NULL,1,0,0,0,NULL,'admin',NOW(),0,0,'1',0),
('lab-btn-haz-export','lab-menu-hazard','导出','','',0,NULL,NULL,2,'lab:hazard:exportXls','1',6.00,0,NULL,1,0,0,0,NULL,'admin',NOW(),0,0,'1',0),
('lab-btn-acc-add','lab-menu-access','新增','','',0,NULL,NULL,2,'lab:access:add','1',1.00,0,NULL,1,0,0,0,NULL,'admin',NOW(),0,0,'1',0),
('lab-btn-acc-edit','lab-menu-access','编辑','','',0,NULL,NULL,2,'lab:access:edit','1',2.00,0,NULL,1,0,0,0,NULL,'admin',NOW(),0,0,'1',0),
('lab-btn-acc-del','lab-menu-access','删除','','',0,NULL,NULL,2,'lab:access:delete','1',3.00,0,NULL,1,0,0,0,NULL,'admin',NOW(),0,0,'1',0),
('lab-btn-acc-export','lab-menu-access','导出','','',0,NULL,NULL,2,'lab:access:exportXls','1',4.00,0,NULL,1,0,0,0,NULL,'admin',NOW(),0,0,'1',0),
('lab-btn-cred-add','lab-menu-credit','新增记录','','',0,NULL,NULL,2,'lab:credit:add','1',1.00,0,NULL,1,0,0,0,NULL,'admin',NOW(),0,0,'1',0),
('lab-btn-cred-del','lab-menu-credit','删除','','',0,NULL,NULL,2,'lab:credit:delete','1',2.00,0,NULL,1,0,0,0,NULL,'admin',NOW(),0,0,'1',0),
('lab-btn-cred-export','lab-menu-credit','导出','','',0,NULL,NULL,2,'lab:credit:exportXls','1',3.00,0,NULL,1,0,0,0,NULL,'admin',NOW(),0,0,'1',0);

-- 9.4 授权给管理员角色与 Vue3 全角色
INSERT INTO `sys_role_permission` (`id`,`role_id`,`permission_id`,`operate_date`)
SELECT REPLACE(UUID(),'-',''), r.role_id, p.id, NOW()
FROM (SELECT 'f6817f48af4fb3af11b9e8bf182f618b' AS role_id UNION ALL SELECT '1501570619841810433') r
CROSS JOIN (SELECT id FROM `sys_permission` WHERE id LIKE 'lab-menu-%' OR id LIKE 'lab-btn-%') p;

-- ============================ 10. 演示数据 ============================
-- 10.1 耗材
INSERT INTO `lab_consumable`
(`id`,`consumable_code`,`consumable_name`,`spec`,`unit`,`stock_num`,`safety_stock`,`unit_price`,`room_id`,`room_name`,`consumable_status`,`remark`,`create_by`,`create_time`,`sys_org_code`) VALUES
('lab-cons-001','CS-0001','网线','超六类 3米','根',42,20,12.50,'lab-room-002','网络与信息安全实验室','1',NULL,'admin',NOW(),'A01'),
('lab-cons-002','CS-0002','水晶头','RJ45 100个/盒','盒',6,10,35.00,'lab-room-002','网络与信息安全实验室','1','库存偏低，需补充','admin',NOW(),'A01'),
('lab-cons-003','CS-0003','打印纸','A4 70g 500张/包','包',28,15,22.00,'lab-room-001','大数据技术实验室','1',NULL,'admin',NOW(),'A01'),
('lab-cons-004','CS-0004','一次性手套','丁腈 M码 100只/盒','盒',12,8,28.00,'lab-room-003','人工智能创新实验室','1',NULL,'admin',NOW(),'A02'),
('lab-cons-005','CS-0005','无尘布','9寸 100片/包','包',3,5,45.00,'lab-room-003','人工智能创新实验室','1','库存偏低，需补充','admin',NOW(),'A02'),
('lab-cons-006','CS-0006','U盘','64G USB3.0','个',15,5,39.00,'lab-room-001','大数据技术实验室','1',NULL,'admin',NOW(),'A01');

-- 10.2 耗材流水
INSERT INTO `lab_consumable_record`
(`id`,`consumable_id`,`consumable_name`,`record_type`,`num`,`before_num`,`after_num`,`handler_id`,`handler_name`,`room_id`,`room_name`,`record_time`,`remark`,`create_by`,`create_time`) VALUES
('lab-cr-001','lab-cons-001','网线','1',50,0,50,'admin','管理员','lab-room-002','网络与信息安全实验室','2026-09-10 09:00:00','学期初采购入库','admin',NOW()),
('lab-cr-002','lab-cons-001','网线','2',8,50,42,'stu-001','陈晓东','lab-room-002','网络与信息安全实验室','2026-09-22 14:20:00','组网实验使用','admin',NOW()),
('lab-cr-003','lab-cons-002','水晶头','1',10,0,10,'admin','管理员','lab-room-002','网络与信息安全实验室','2026-09-10 09:05:00','学期初采购入库','admin',NOW()),
('lab-cr-004','lab-cons-002','水晶头','2',4,10,6,'stu-003','赵一鸣','lab-room-002','网络与信息安全实验室','2026-10-02 10:15:00','竞赛训练使用','admin',NOW()),
('lab-cr-005','lab-cons-005','无尘布','1',5,0,5,'admin','管理员','lab-room-003','人工智能创新实验室','2026-09-15 11:00:00','入库','admin',NOW()),
('lab-cr-006','lab-cons-005','无尘布','2',2,5,3,'stu-002','刘思远','lab-room-003','人工智能创新实验室','2026-09-28 16:40:00','GPU 服务器除尘','admin',NOW()),
('lab-cr-007','lab-cons-003','打印纸','1',30,0,30,'admin','管理员','lab-room-001','大数据技术实验室','2026-09-08 08:30:00','入库','admin',NOW()),
('lab-cr-008','lab-cons-003','打印纸','2',2,30,28,'stu-001','陈晓东','lab-room-001','大数据技术实验室','2026-10-06 15:10:00','实验报告打印','admin',NOW());

-- 10.3 设备借用单
INSERT INTO `lab_borrow`
(`id`,`borrow_no`,`device_id`,`device_name`,`device_code`,`borrower_id`,`borrower_name`,`contact_phone`,`room_id`,`room_name`,`borrow_time`,`due_time`,`return_time`,`borrow_status`,`purpose`,`device_condition`,`damage_remark`,`compensation`,`credit_deduct`,`return_handler`,`create_by`,`create_time`,`sys_org_code`) VALUES
('lab-bor-001','BR20260912001','lab-dev-007','深度学习工作站','DEV-0007','stu-002','刘思远','13900000002','lab-room-003','人工智能创新实验室','2026-09-12 09:00:00','2026-09-19 09:00:00','2026-09-18 16:30:00','2','毕业设计模型训练',  '1',NULL,NULL,0,'管理员','admin',NOW(),'A02'),
('lab-bor-002','BR20260925002','lab-dev-005','抓包分析工作站','DEV-0005','stu-003','赵一鸣','13900000003','lab-room-002','网络与信息安全实验室','2026-09-25 14:00:00','2026-10-02 14:00:00',NULL,'3','网络安全竞赛训练',NULL,NULL,NULL,5,NULL,'admin',NOW(),'A01'),
('lab-bor-003','BR20261005003','lab-dev-002','学生实验终端','DEV-0002','stu-001','陈晓东','13900000001','lab-room-001','大数据技术实验室','2026-10-05 10:00:00','2026-10-12 10:00:00',NULL,'1','课程设计开发环境搭建',NULL,NULL,NULL,0,NULL,'admin',NOW(),'A01'),
('lab-bor-004','BR20260918004','lab-dev-004','攻防靶场服务器','DEV-0004','stu-004','孙悦','13900000004','lab-room-002','网络与信息安全实验室','2026-09-18 08:30:00','2026-09-25 08:30:00','2026-09-24 17:00:00','4','渗透测试实训','2','网卡接口损坏，需更换',800.00,10,'管理员','admin',NOW(),'A01'),
('lab-bor-005','BR20261008005','lab-dev-008','高性能存储阵列','DEV-0008','stu-002','刘思远','13900000002','lab-room-003','人工智能创新实验室','2026-10-08 09:00:00','2026-10-15 09:00:00',NULL,'1','数据集存储与迁移',NULL,NULL,NULL,0,NULL,'admin',NOW(),'A02');

-- 10.4 巡检记录
INSERT INTO `lab_inspection`
(`id`,`inspection_no`,`room_id`,`room_name`,`inspector_id`,`inspector_name`,`inspect_time`,`inspect_result`,`hazard_count`,`inspect_items`,`remark`,`create_by`,`create_time`,`sys_org_code`) VALUES
('lab-ins-001','IN20260915001','lab-room-001','大数据技术实验室','admin','管理员','2026-09-15 10:00:00','1',0,'用电安全、消防设施、卫生状况、设备运行','一切正常','admin',NOW(),'A01'),
('lab-ins-002','IN20260922002','lab-room-002','网络与信息安全实验室','admin','管理员','2026-09-22 15:30:00','2',2,'用电安全、消防设施、卫生状况、设备运行、危化品','发现两处隐患','admin',NOW(),'A01'),
('lab-ins-003','IN20260930003','lab-room-003','人工智能创新实验室','admin','管理员','2026-09-30 09:20:00','2',1,'用电安全、消防设施、卫生状况、设备运行','发现一处隐患','admin',NOW(),'A02'),
('lab-ins-004','IN20261007004','lab-room-001','大数据技术实验室','admin','管理员','2026-10-07 14:00:00','1',0,'用电安全、消防设施、卫生状况、设备运行','一切正常','admin',NOW(),'A01');

-- 10.5 隐患整改
INSERT INTO `lab_hazard`
(`id`,`hazard_no`,`inspection_id`,`room_id`,`room_name`,`hazard_desc`,`hazard_level`,`hazard_status`,`duty_person`,`deadline`,`rectify_desc`,`rectify_time`,`review_person`,`review_time`,`review_remark`,`overdue_flag`,`create_by`,`create_time`,`sys_org_code`) VALUES
('lab-haz-001','HZ20260922001','lab-ins-002','lab-room-002','网络与信息安全实验室','配电箱前堆放纸箱，影响紧急断电操作','2','4','李海燕','2026-09-25 18:00:00','已清理配电箱周边物品并划定禁放区域','2026-09-24 16:00:00','管理员','2026-09-25 09:00:00','复查通过，予以销号','0','admin',NOW(),'A01'),
('lab-haz-002','HZ20260922002','lab-ins-002','lab-room-002','网络与信息安全实验室','2 号机柜接地线松动','1','4','李海燕','2026-09-26 18:00:00','已重新紧固接地线并测量接地电阻合格','2026-09-25 11:30:00','管理员','2026-09-26 09:30:00','复查通过，予以销号','0','admin',NOW(),'A01'),
('lab-haz-003','HZ20260930003','lab-ins-003','lab-room-003','人工智能创新实验室','GPU 服务器机房空调排水管渗水','3','1','王振宇','2026-10-03 18:00:00',NULL,NULL,NULL,NULL,NULL,'1','admin',NOW(),'A02'),
('lab-haz-004','HZ20261008004',NULL,'lab-room-001','大数据技术实验室','消防灭火器压力表指针进入红区','2','2','张建国','2026-10-12 18:00:00',NULL,NULL,NULL,NULL,NULL,'0','admin',NOW(),'A01'),
('lab-haz-005','HZ20261008005',NULL,'lab-room-003','人工智能创新实验室','实验台试剂瓶未贴标签','1','3','王振宇','2026-10-06 18:00:00','已全部补贴标签并登记台账','2026-10-05 17:00:00',NULL,NULL,NULL,'0','admin',NOW(),'A02');

-- 10.6 安全准入资格
INSERT INTO `lab_access`
(`id`,`user_id`,`user_name`,`room_id`,`room_name`,`access_level`,`exam_score`,`exam_time`,`expire_time`,`access_status`,`remark`,`create_by`,`create_time`,`sys_org_code`) VALUES
('lab-acc-001','stu-001','陈晓东','lab-room-001','大数据技术实验室','1',92,'2026-09-05 10:00:00','2027-09-05 23:59:59','1','一次性通过','admin',NOW(),'A01'),
('lab-acc-002','stu-002','刘思远','lab-room-003','人工智能创新实验室','3',88,'2026-09-06 14:00:00','2027-09-06 23:59:59','1','含 GPU 与高压设备操作资格','admin',NOW(),'A02'),
('lab-acc-003','stu-003','赵一鸣','lab-room-002','网络与信息安全实验室','2',85,'2026-09-07 09:30:00','2027-09-07 23:59:59','1',NULL,'admin',NOW(),'A01'),
('lab-acc-004','stu-004','孙悦',NULL,NULL,'1',76,'2025-09-20 10:00:00','2026-09-20 23:59:59','0','资格已到期，需重新考试','admin',NOW(),'A01'),
('lab-acc-005','stu-005','周敏','lab-room-001','大数据技术实验室','1',95,'2026-10-08 15:00:00','2027-10-08 23:59:59','1','成绩优秀','admin',NOW(),'A01');

-- 10.7 信用分记录
INSERT INTO `lab_credit_record`
(`id`,`user_id`,`user_name`,`change_score`,`score_after`,`biz_type`,`biz_id`,`reason`,`record_time`,`create_by`,`create_time`,`sys_org_code`) VALUES
('lab-cre-001','stu-001','陈晓东',100,100,'6',NULL,'初始信用分','2026-09-01 08:00:00','admin',NOW(),'A01'),
('lab-cre-002','stu-002','刘思远',100,100,'6',NULL,'初始信用分','2026-09-01 08:00:00','admin',NOW(),'A02'),
('lab-cre-003','stu-003','赵一鸣',100,100,'6',NULL,'初始信用分','2026-09-01 08:00:00','admin',NOW(),'A01'),
('lab-cre-004','stu-004','孙悦',100,100,'6',NULL,'初始信用分','2026-09-01 08:00:00','admin',NOW(),'A01'),
('lab-cre-005','stu-002','刘思远',5,105,'5','lab-bor-001','按时归还深度学习工作站','2026-09-18 16:30:00','admin',NOW(),'A02'),
('lab-cre-006','stu-003','赵一鸣',-5,95,'1','lab-bor-002','借用抓包分析工作站逾期未归还','2026-10-03 09:00:00','admin',NOW(),'A01'),
('lab-cre-007','stu-004','孙悦',-10,90,'2','lab-bor-004','归还攻防靶场服务器时造成网卡接口损坏','2026-09-24 17:00:00','admin',NOW(),'A01'),
('lab-cre-008','stu-001','陈晓东',-2,98,'4',NULL,'预约时段未签到（爽约）','2026-09-29 18:00:00','admin',NOW(),'A01');

-- 10.8 近 30 天预约数据（供数据看板趋势分析使用）
INSERT INTO `lab_booking`
(`id`,`booking_no`,`room_id`,`room_name`,`applicant_id`,`applicant_name`,`start_time`,`end_time`,`purpose`,`people_num`,`contact_phone`,`booking_status`,`auditor_id`,`auditor_name`,`audit_time`,`audit_remark`,`create_by`,`create_time`,`sys_org_code`) VALUES
('lab-hb-001','BK20260910001','lab-room-001','大数据技术实验室','stu-001','陈晓东','2026-09-12 08:00:00','2026-09-12 12:00:00','《数据挖掘》课程实验',45,'13900000001','4','admin','管理员','2026-09-10 10:00:00','同意','admin','2026-09-10 09:00:00','A01'),
('lab-hb-002','BK20260912002','lab-room-002','网络与信息安全实验室','stu-003','赵一鸣','2026-09-14 14:00:00','2026-09-14 18:00:00','网络安全攻防演练',30,'13900000003','4','admin','管理员','2026-09-12 11:00:00','同意','admin','2026-09-12 10:30:00','A01'),
('lab-hb-003','BK20260914003','lab-room-003','人工智能创新实验室','stu-002','刘思远','2026-09-16 09:00:00','2026-09-16 17:00:00','深度学习模型训练',6,'13900000002','4','admin','管理员','2026-09-14 15:00:00','同意','admin','2026-09-14 14:00:00','A02'),
('lab-hb-004','BK20260916004','lab-room-001','大数据技术实验室','stu-005','周敏','2026-09-18 08:00:00','2026-09-18 12:00:00','Hadoop 集群实验',40,'13900000005','4','admin','管理员','2026-09-16 09:30:00','同意','admin','2026-09-16 09:00:00','A01'),
('lab-hb-005','BK20260918005','lab-room-002','网络与信息安全实验室','stu-003','赵一鸣','2026-09-21 19:00:00','2026-09-21 21:30:00','渗透测试竞赛训练',8,'13900000003','4','admin','管理员','2026-09-18 16:00:00','同意','admin','2026-09-18 15:30:00','A01'),
('lab-hb-006','BK20260920006','lab-room-003','人工智能创新实验室','stu-002','刘思远','2026-09-23 09:00:00','2026-09-23 18:00:00','毕业设计：模型调优',4,'13900000002','4','admin','管理员','2026-09-20 10:00:00','同意','admin','2026-09-20 09:40:00','A02'),
('lab-hb-007','BK20260922007','lab-room-001','大数据技术实验室','stu-001','陈晓东','2026-09-25 13:30:00','2026-09-25 17:30:00','数据可视化课程实验',48,'13900000001','4','admin','管理员','2026-09-22 11:00:00','同意','admin','2026-09-22 10:30:00','A01'),
('lab-hb-008','BK20260924008','lab-room-002','网络与信息安全实验室','stu-004','孙悦','2026-09-28 08:30:00','2026-09-28 12:00:00','网络安全等级保护实验',35,'13900000004','4','admin','管理员','2026-09-24 14:00:00','同意','admin','2026-09-24 13:30:00','A01'),
('lab-hb-009','BK20260926009','lab-room-003','人工智能创新实验室','stu-005','周敏','2026-09-30 10:00:00','2026-09-30 16:00:00','计算机视觉课程设计',10,'13900000005','4','admin','管理员','2026-09-26 09:00:00','同意','admin','2026-09-26 08:40:00','A02'),
('lab-hb-010','BK20260928010','lab-room-001','大数据技术实验室','stu-001','陈晓东','2026-10-02 08:00:00','2026-10-02 12:00:00','Spark 流式计算实验',45,'13900000001','4','admin','管理员','2026-09-28 10:00:00','同意','admin','2026-09-28 09:30:00','A01'),
('lab-hb-011','BK20260930011','lab-room-002','网络与信息安全实验室','stu-003','赵一鸣','2026-10-04 14:00:00','2026-10-04 18:00:00','CTF 竞赛训练',12,'13900000003','4','admin','管理员','2026-09-30 15:00:00','同意','admin','2026-09-30 14:20:00','A01'),
('lab-hb-012','BK20261002012','lab-room-003','人工智能创新实验室','stu-002','刘思远','2026-10-06 09:00:00','2026-10-06 18:00:00','大模型微调实验',5,'13900000002','4','admin','管理员','2026-10-02 11:00:00','同意','admin','2026-10-02 10:30:00','A02'),
('lab-hb-013','BK20261004013','lab-room-001','大数据技术实验室','stu-005','周敏','2026-10-07 13:30:00','2026-10-07 17:30:00','数据仓库建模实验',42,'13900000005','4','admin','管理员','2026-10-04 09:00:00','同意','admin','2026-10-04 08:30:00','A01'),
('lab-hb-014','BK20261006014','lab-room-002','网络与信息安全实验室','stu-004','孙悦','2026-10-08 08:00:00','2026-10-08 12:00:00','安全设备配置实验',30,'13900000004','1','admin','管理员','2026-10-06 10:00:00','同意','admin','2026-10-06 09:30:00','A01'),
('lab-hb-015','BK20261008015','lab-room-003','人工智能创新实验室','stu-002','刘思远','2026-10-09 09:00:00','2026-10-09 17:00:00','GPU 集群性能测试',4,'13900000002','1','admin','管理员','2026-10-08 15:00:00','同意','admin','2026-10-08 14:20:00','A02'),
('lab-hb-016','BK20261008016','lab-room-001','大数据技术实验室','stu-001','陈晓东','2026-10-10 14:00:00','2026-10-10 17:00:00','《数据挖掘》上机实验',45,'13900000001','0',NULL,NULL,NULL,NULL,'admin','2026-10-08 16:40:00','A01'),
('lab-hb-017','BK20261009017','lab-room-002','网络与信息安全实验室','stu-003','赵一鸣','2026-10-11 19:00:00','2026-10-11 21:00:00','竞赛集训',8,'13900000003','0',NULL,NULL,NULL,NULL,'admin','2026-10-09 09:10:00','A01'),
('lab-hb-018','BK20261009018','lab-room-003','人工智能创新实验室','stu-005','周敏','2026-10-12 10:00:00','2026-10-12 16:00:00','计算机视觉实验',10,'13900000005','0',NULL,NULL,NULL,NULL,'admin','2026-10-09 10:20:00','A02');

SELECT '二期脚本执行完成' AS result;
