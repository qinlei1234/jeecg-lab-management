-- ----------------------------------------------------------------------------
-- 高校实验室管理系统 —— 数据库脚本 (JeecgBoot 3.9.5 / MySQL 8)
-- 模块：实验室台账 / 设备台账 / 预约管理（含设备明细子表）
-- 说明：所有表均不含 tenant_id —— MybatisPlusSaasConfig.ignoreTable 对未列入
--       TENANT_TABLE 的表直接跳过租户逻辑，故无需租户字段。
-- 执行：mysql -uroot -p123456 jeecg-boot < lab-mysql.sql
-- ----------------------------------------------------------------------------
SET NAMES utf8mb4;

-- ============================ 1. 实验室台账 ============================
DROP TABLE IF EXISTS `lab_room`;
CREATE TABLE `lab_room` (
  `id`              varchar(36)  NOT NULL                COMMENT '主键ID',
  `room_code`       varchar(50)  NOT NULL                COMMENT '实验室编号',
  `room_name`       varchar(100) NOT NULL                COMMENT '实验室名称',
  `location`        varchar(200) DEFAULT NULL            COMMENT '位置（楼栋/房间号）',
  `capacity`        int          DEFAULT NULL            COMMENT '容纳人数',
  `open_start_time` varchar(10)  DEFAULT '08:00'         COMMENT '每日开放开始时间',
  `open_end_time`   varchar(10)  DEFAULT '22:00'         COMMENT '每日开放结束时间',
  `safety_level`    varchar(2)   DEFAULT '1'             COMMENT '安全等级（字典 lab_safety_level）',
  `room_status`     varchar(2)   DEFAULT '1'             COMMENT '状态（字典 lab_room_status）',
  `manager_name`    varchar(50)  DEFAULT NULL            COMMENT '责任人',
  `manager_phone`   varchar(20)  DEFAULT NULL            COMMENT '联系电话',
  `remark`          varchar(500) DEFAULT NULL            COMMENT '备注',
  `create_by`       varchar(32)  DEFAULT NULL            COMMENT '创建人',
  `create_time`     datetime     DEFAULT NULL            COMMENT '创建时间',
  `update_by`       varchar(32)  DEFAULT NULL            COMMENT '更新人',
  `update_time`     datetime     DEFAULT NULL            COMMENT '更新时间',
  `sys_org_code`    varchar(64)  DEFAULT NULL            COMMENT '所属部门',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_lab_room_code` (`room_code`),
  KEY `idx_lab_room_status` (`room_status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='实验室台账';

-- ============================ 2. 设备台账 ============================
DROP TABLE IF EXISTS `lab_device`;
CREATE TABLE `lab_device` (
  `id`            varchar(36)   NOT NULL              COMMENT '主键ID',
  `device_code`   varchar(50)   NOT NULL              COMMENT '设备编号',
  `device_name`   varchar(100)  NOT NULL              COMMENT '设备名称',
  `device_model`  varchar(100)  DEFAULT NULL          COMMENT '规格型号',
  `device_type`   varchar(2)    DEFAULT '1'           COMMENT '设备类型（字典 lab_device_type）',
  `room_id`       varchar(36)   DEFAULT NULL          COMMENT '所属实验室ID',
  `room_name`     varchar(100)  DEFAULT NULL          COMMENT '所属实验室名称（冗余，保存时后端自动回填）',
  `price`         decimal(12,2) DEFAULT NULL          COMMENT '设备原值（元）',
  `purchase_date` date          DEFAULT NULL          COMMENT '购置日期',
  `device_status` varchar(2)    DEFAULT '1'           COMMENT '设备状态（字典 lab_device_status）',
  `remark`        varchar(500)  DEFAULT NULL          COMMENT '备注',
  `create_by`     varchar(32)   DEFAULT NULL          COMMENT '创建人',
  `create_time`   datetime      DEFAULT NULL          COMMENT '创建时间',
  `update_by`     varchar(32)   DEFAULT NULL          COMMENT '更新人',
  `update_time`   datetime      DEFAULT NULL          COMMENT '更新时间',
  `sys_org_code`  varchar(64)   DEFAULT NULL          COMMENT '所属部门',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_lab_device_code` (`device_code`),
  KEY `idx_lab_device_room` (`room_id`),
  KEY `idx_lab_device_status` (`device_status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='设备台账';

-- ============================ 3. 预约单（主表） ============================
DROP TABLE IF EXISTS `lab_booking`;
CREATE TABLE `lab_booking` (
  `id`             varchar(36)  NOT NULL              COMMENT '主键ID',
  `booking_no`     varchar(50)  DEFAULT NULL          COMMENT '预约单号（自动生成）',
  `room_id`        varchar(36)  NOT NULL              COMMENT '实验室ID',
  `room_name`      varchar(100) DEFAULT NULL          COMMENT '实验室名称（冗余，后端自动回填）',
  `applicant_id`   varchar(32)  DEFAULT NULL          COMMENT '申请人ID',
  `applicant_name` varchar(50)  DEFAULT NULL          COMMENT '申请人姓名',
  `start_time`     datetime     NOT NULL              COMMENT '使用开始时间',
  `end_time`       datetime     NOT NULL              COMMENT '使用结束时间',
  `purpose`        varchar(500) DEFAULT NULL          COMMENT '使用用途',
  `people_num`     int          DEFAULT NULL          COMMENT '使用人数',
  `contact_phone`  varchar(20)  DEFAULT NULL          COMMENT '联系电话',
  `booking_status` varchar(2)   DEFAULT '0'           COMMENT '状态（字典 lab_booking_status：0待审核 1已通过 2已驳回 3已取消 4已完成）',
  `auditor_id`     varchar(32)  DEFAULT NULL          COMMENT '审批人ID',
  `auditor_name`   varchar(50)  DEFAULT NULL          COMMENT '审批人姓名',
  `audit_time`     datetime     DEFAULT NULL          COMMENT '审批时间',
  `audit_remark`   varchar(500) DEFAULT NULL          COMMENT '审批意见',
  `remark`         varchar(500) DEFAULT NULL          COMMENT '备注',
  `create_by`      varchar(32)  DEFAULT NULL          COMMENT '创建人',
  `create_time`    datetime     DEFAULT NULL          COMMENT '创建时间',
  `update_by`      varchar(32)  DEFAULT NULL          COMMENT '更新人',
  `update_time`    datetime     DEFAULT NULL          COMMENT '更新时间',
  `sys_org_code`   varchar(64)  DEFAULT NULL          COMMENT '所属部门',
  PRIMARY KEY (`id`),
  KEY `idx_lab_booking_room_time` (`room_id`, `start_time`, `end_time`),
  KEY `idx_lab_booking_applicant` (`applicant_id`),
  KEY `idx_lab_booking_status` (`booking_status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='实验室预约单';

-- ============================ 4. 预约设备明细（子表） ============================
DROP TABLE IF EXISTS `lab_booking_device`;
CREATE TABLE `lab_booking_device` (
  `id`          varchar(36)  NOT NULL     COMMENT '主键ID',
  `booking_id`  varchar(36)  NOT NULL     COMMENT '预约单ID',
  `device_id`   varchar(36)  DEFAULT NULL COMMENT '设备ID',
  `device_name` varchar(100) DEFAULT NULL COMMENT '设备名称',
  `num`         int          DEFAULT 1    COMMENT '使用数量',
  `remark`      varchar(255) DEFAULT NULL COMMENT '备注',
  `create_by`   varchar(32)  DEFAULT NULL COMMENT '创建人',
  `create_time` datetime     DEFAULT NULL COMMENT '创建时间',
  `update_by`   varchar(32)  DEFAULT NULL COMMENT '更新人',
  `update_time` datetime     DEFAULT NULL COMMENT '更新时间',
  `sys_org_code` varchar(64) DEFAULT NULL COMMENT '所属部门',
  PRIMARY KEY (`id`),
  KEY `idx_lab_booking_device_bid` (`booking_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='预约设备明细';

-- ============================ 5. 数据字典 ============================
DELETE FROM `sys_dict_item` WHERE `dict_id` IN ('lab-dict-room-status','lab-dict-safety-level','lab-dict-device-status','lab-dict-device-type','lab-dict-booking-status');
DELETE FROM `sys_dict` WHERE `id` IN ('lab-dict-room-status','lab-dict-safety-level','lab-dict-device-status','lab-dict-device-type','lab-dict-booking-status');

INSERT INTO `sys_dict` (`id`,`dict_name`,`dict_code`,`description`,`del_flag`,`create_by`,`create_time`,`type`,`tenant_id`) VALUES
('lab-dict-room-status',    '实验室状态',   'lab_room_status',    '实验室台账-启用状态', 0, 'admin', NOW(), 1, 0),
('lab-dict-safety-level',   '实验室安全等级','lab_safety_level',   '实验室台账-安全等级', 0, 'admin', NOW(), 1, 0),
('lab-dict-device-status',  '设备状态',     'lab_device_status',  '设备台账-运行状态',   0, 'admin', NOW(), 1, 0),
('lab-dict-device-type',    '设备类型',     'lab_device_type',    '设备台账-设备分类',   0, 'admin', NOW(), 1, 0),
('lab-dict-booking-status', '预约单状态',   'lab_booking_status', '预约管理-单据状态',   0, 'admin', NOW(), 1, 0);

INSERT INTO `sys_dict_item` (`id`,`dict_id`,`item_text`,`item_value`,`item_color`,`sort_order`,`status`,`create_by`,`create_time`) VALUES
('lab-di-rs-1','lab-dict-room-status','启用','1','#52c41a',1,1,'admin',NOW()),
('lab-di-rs-0','lab-dict-room-status','停用','0','#d9d9d9',2,1,'admin',NOW()),
('lab-di-sl-1','lab-dict-safety-level','一般','1','#52c41a',1,1,'admin',NOW()),
('lab-di-sl-2','lab-dict-safety-level','较高','2','#faad14',2,1,'admin',NOW()),
('lab-di-sl-3','lab-dict-safety-level','高（涉危化品/高压）','3','#f5222d',3,1,'admin',NOW()),
('lab-di-ds-1','lab-dict-device-status','正常','1','#52c41a',1,1,'admin',NOW()),
('lab-di-ds-2','lab-dict-device-status','维修中','2','#faad14',2,1,'admin',NOW()),
('lab-di-ds-3','lab-dict-device-status','已报废','3','#d9d9d9',3,1,'admin',NOW()),
('lab-di-dt-1','lab-dict-device-type','服务器','1',NULL,1,1,'admin',NOW()),
('lab-di-dt-2','lab-dict-device-type','计算机终端','2',NULL,2,1,'admin',NOW()),
('lab-di-dt-3','lab-dict-device-type','网络设备','3',NULL,3,1,'admin',NOW()),
('lab-di-dt-4','lab-dict-device-type','实验仪器','4',NULL,4,1,'admin',NOW()),
('lab-di-bs-0','lab-dict-booking-status','待审核','0','#faad14',1,1,'admin',NOW()),
('lab-di-bs-1','lab-dict-booking-status','已通过','1','#52c41a',2,1,'admin',NOW()),
('lab-di-bs-2','lab-dict-booking-status','已驳回','2','#f5222d',3,1,'admin',NOW()),
('lab-di-bs-3','lab-dict-booking-status','已取消','3','#d9d9d9',4,1,'admin',NOW()),
('lab-di-bs-4','lab-dict-booking-status','已完成','4','#1890ff',5,1,'admin',NOW());

-- ============================ 6. 菜单与按钮权限 ============================
DELETE FROM `sys_role_permission` WHERE `permission_id` LIKE 'lab-menu-%' OR `permission_id` LIKE 'lab-btn-%';
DELETE FROM `sys_permission` WHERE `id` LIKE 'lab-menu-%' OR `id` LIKE 'lab-btn-%';

-- 6.1 一级菜单
INSERT INTO `sys_permission`
(`id`,`parent_id`,`name`,`url`,`component`,`is_route`,`component_name`,`redirect`,`menu_type`,`perms`,`perms_type`,`sort_no`,`always_show`,`icon`,`is_leaf`,`keep_alive`,`hidden`,`hide_tab`,`description`,`create_by`,`create_time`,`del_flag`,`rule_flag`,`status`,`internal_or_external`)
VALUES
-- 注意：JeecgBoot 判定"一级菜单"的条件是 parent_id 为空串（SysPermissionController.getPermissionJsonArray
--       中为 oConvertUtils.isEmpty(tempPid)），写 '0' 会导致菜单在树中被丢弃、前端不显示。
('lab-menu-root','','实验室管理','/lab','layouts/default/index',1,NULL,NULL,0,NULL,'1',8.00,0,'ant-design:experiment-outlined',0,0,0,0,'实验室管理系统主菜单','admin',NOW(),0,0,'1',0);

-- 6.2 子菜单
INSERT INTO `sys_permission`
(`id`,`parent_id`,`name`,`url`,`component`,`is_route`,`component_name`,`redirect`,`menu_type`,`perms`,`perms_type`,`sort_no`,`always_show`,`icon`,`is_leaf`,`keep_alive`,`hidden`,`hide_tab`,`description`,`create_by`,`create_time`,`del_flag`,`rule_flag`,`status`,`internal_or_external`)
VALUES
('lab-menu-room','lab-menu-root','实验室台账','/lab/room','lab/room/index',1,'LabRoom',NULL,1,NULL,'1',1.00,0,'ant-design:home-outlined',1,0,0,0,'实验室基础信息维护','admin',NOW(),0,0,'1',0),
('lab-menu-device','lab-menu-root','设备台账','/lab/device','lab/device/index',1,'LabDevice',NULL,1,NULL,'1',2.00,0,'ant-design:laptop-outlined',1,0,0,0,'设备基础信息维护','admin',NOW(),0,0,'1',0),
('lab-menu-booking','lab-menu-root','预约管理','/lab/booking','lab/booking/index',1,'LabBooking',NULL,1,NULL,'1',3.00,0,'ant-design:schedule-outlined',1,0,0,0,'实验室预约申请与审批','admin',NOW(),0,0,'1',0);

-- 6.3 按钮权限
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
('lab-btn-book-add','lab-menu-booking','新增预约','','',0,NULL,NULL,2,'lab:booking:add','1',1.00,0,NULL,1,0,0,0,NULL,'admin',NOW(),0,0,'1',0),
('lab-btn-book-edit','lab-menu-booking','编辑','','',0,NULL,NULL,2,'lab:booking:edit','1',2.00,0,NULL,1,0,0,0,NULL,'admin',NOW(),0,0,'1',0),
('lab-btn-book-del','lab-menu-booking','删除','','',0,NULL,NULL,2,'lab:booking:delete','1',3.00,0,NULL,1,0,0,0,NULL,'admin',NOW(),0,0,'1',0),
('lab-btn-book-audit','lab-menu-booking','审批','','',0,NULL,NULL,2,'lab:booking:audit','1',4.00,0,NULL,1,0,0,0,NULL,'admin',NOW(),0,0,'1',0),
('lab-btn-book-export','lab-menu-booking','导出','','',0,NULL,NULL,2,'lab:booking:exportXls','1',5.00,0,NULL,1,0,0,0,NULL,'admin',NOW(),0,0,'1',0);

-- 6.4 授权给管理员角色与 Vue3 全角色
INSERT INTO `sys_role_permission` (`id`,`role_id`,`permission_id`,`operate_date`)
SELECT REPLACE(UUID(),'-',''), r.role_id, p.id, NOW()
FROM (SELECT 'f6817f48af4fb3af11b9e8bf182f618b' AS role_id UNION ALL SELECT '1501570619841810433') r
CROSS JOIN (SELECT id FROM `sys_permission` WHERE id LIKE 'lab-menu-%' OR id LIKE 'lab-btn-%') p;

-- ============================ 7. 演示数据 ============================
INSERT INTO `lab_room`
(`id`,`room_code`,`room_name`,`location`,`capacity`,`open_start_time`,`open_end_time`,`safety_level`,`room_status`,`manager_name`,`manager_phone`,`remark`,`create_by`,`create_time`,`sys_org_code`) VALUES
('lab-room-001','LAB-101','大数据技术实验室','实验楼A 101',60,'08:00','22:00','1','1','张建国','13800000001','配备大数据实验集群（12 节点）','admin',NOW(),'A01'),
('lab-room-002','LAB-102','网络与信息安全实验室','实验楼A 102',40,'08:00','21:30','2','1','李海燕','13800000002','含攻防演练靶场环境','admin',NOW(),'A01'),
('lab-room-003','LAB-201','人工智能创新实验室','实验楼B 201',30,'08:30','20:00','3','1','王振宇','13800000003','含 GPU 服务器与高压设备，需二级准入','admin',NOW(),'A02');

INSERT INTO `lab_device`
(`id`,`device_code`,`device_name`,`device_model`,`device_type`,`room_id`,`room_name`,`price`,`purchase_date`,`device_status`,`remark`,`create_by`,`create_time`,`sys_org_code`) VALUES
('lab-dev-001','DEV-0001','大数据实验服务器','Dell PowerEdge R750','1','lab-room-001','大数据技术实验室',86000.00,'2023-09-01','1',NULL,'admin',NOW(),'A01'),
('lab-dev-002','DEV-0002','学生实验终端','联想 ThinkCentre M760t','2','lab-room-001','大数据技术实验室',5400.00,'2023-09-01','1',NULL,'admin',NOW(),'A01'),
('lab-dev-003','DEV-0003','核心交换机','华为 S5731-H48T4XC','3','lab-room-001','大数据技术实验室',12800.00,'2023-09-01','1',NULL,'admin',NOW(),'A01'),
('lab-dev-004','DEV-0004','攻防靶场服务器','浪潮 NF5280M6','1','lab-room-002','网络与信息安全实验室',92000.00,'2024-03-15','1',NULL,'admin',NOW(),'A01'),
('lab-dev-005','DEV-0005','抓包分析工作站','联想 ThinkStation P360','2','lab-room-002','网络与信息安全实验室',15600.00,'2024-03-15','2','网卡故障维修中','admin',NOW(),'A01'),
('lab-dev-006','DEV-0006','GPU 计算服务器','浪潮 NF5468M6 (A100×2)','1','lab-room-003','人工智能创新实验室',268000.00,'2024-06-20','1','需二级安全准入','admin',NOW(),'A02'),
('lab-dev-007','DEV-0007','深度学习工作站','联想 ThinkStation P620','2','lab-room-003','人工智能创新实验室',42000.00,'2024-06-20','1',NULL,'admin',NOW(),'A02'),
('lab-dev-008','DEV-0008','高性能存储阵列','华为 OceanStor 5310','4','lab-room-003','人工智能创新实验室',135000.00,'2024-06-20','3','已到报废年限','admin',NOW(),'A02');

INSERT INTO `lab_booking`
(`id`,`booking_no`,`room_id`,`room_name`,`applicant_id`,`applicant_name`,`start_time`,`end_time`,`purpose`,`people_num`,`contact_phone`,`booking_status`,`auditor_id`,`auditor_name`,`audit_time`,`audit_remark`,`create_by`,`create_time`,`sys_org_code`) VALUES
('lab-book-001','BK20260301001','lab-room-001','大数据技术实验室','stu-001','陈晓东','2026-03-05 14:00:00','2026-03-05 17:00:00','《数据挖掘》课程实验：关联规则挖掘',45,'13900000001','1','admin','管理员','2026-03-01 10:20:00','同意，请保持实验室卫生','admin','2026-03-01 09:30:00','A01'),
('lab-book-002','BK20260302002','lab-room-003','人工智能创新实验室','stu-002','刘思远','2026-03-08 09:00:00','2026-03-08 12:00:00','毕业设计：模型训练（需 GPU 服务器）',6,'13900000002','0',NULL,NULL,NULL,NULL,'admin','2026-03-02 16:40:00','A02'),
('lab-book-003','BK20260303003','lab-room-002','网络与信息安全实验室','stu-003','赵一鸣','2026-03-06 19:00:00','2026-03-06 21:00:00','学科竞赛：渗透测试训练',8,'13900000003','1','admin','管理员','2026-03-03 08:15:00','同意，注意遵守靶场使用规范','admin','2026-03-02 21:05:00','A01');

INSERT INTO `lab_booking_device` (`id`,`booking_id`,`device_id`,`device_name`,`num`,`create_by`,`create_time`) VALUES
('lab-bd-001','lab-book-002','lab-dev-006','GPU 计算服务器',1,'admin',NOW()),
('lab-bd-002','lab-book-002','lab-dev-007','深度学习工作站',2,'admin',NOW()),
('lab-bd-003','lab-book-003','lab-dev-004','攻防靶场服务器',1,'admin',NOW());

SELECT '实验室管理系统数据库脚本执行完成' AS result;
