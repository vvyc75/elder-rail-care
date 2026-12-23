-- 高铁独自出行老年旅客看护服务系统 数据库初始化脚本
-- 用法：Navicat 连接 MySQL -> 新建数据库 railcare(utf8mb4) -> 打开该库的查询窗口 -> 粘贴本文件全部内容 -> 运行

CREATE TABLE IF NOT EXISTS elder_profile (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  id_card VARCHAR(18) NOT NULL UNIQUE COMMENT '身份证号，一证一档',
  name VARCHAR(30) NOT NULL,
  gender TINYINT DEFAULT 0 COMMENT '0女 1男',
  birth_date DATE,
  phone VARCHAR(20),
  medical_history VARCHAR(500) COMMENT '病史',
  allergy VARCHAR(255) COMMENT '过敏史',
  mobility VARCHAR(50) COMMENT '可自理/需搀扶/轮椅',
  family_openid VARCHAR(64),
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP
) COMMENT '老人档案表';

CREATE TABLE IF NOT EXISTS care_order (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  order_no VARCHAR(32) NOT NULL UNIQUE COMMENT '工单号，页面跳转唯一凭据',
  elder_id BIGINT NOT NULL,
  family_openid VARCHAR(64) NOT NULL,
  train_no VARCHAR(16) NOT NULL,
  depart_station VARCHAR(32),
  arrive_station VARCHAR(32),
  travel_date DATE,
  seat_no VARCHAR(16),
  contact_name VARCHAR(30),
  contact_phone VARCHAR(20),
  status VARCHAR(20) NOT NULL DEFAULT 'PENDING_REVIEW',
  reject_reason VARCHAR(255),
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) COMMENT '看护工单表';

CREATE TABLE IF NOT EXISTS order_event (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  order_no VARCHAR(32) NOT NULL,
  event_type VARCHAR(32) NOT NULL COMMENT 'SUBMIT/REVIEW_PASS/REVIEW_REJECT/CHECK_IN/PATROL/ABNORMAL/HANDOVER/TERMINATE',
  level TINYINT DEFAULT 0 COMMENT '0普通 1紧急',
  content VARCHAR(500),
  operator VARCHAR(50),
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  KEY idx_order (order_no)
) COMMENT '工单事件时间线';

CREATE TABLE IF NOT EXISTS staff_user (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  username VARCHAR(50) NOT NULL UNIQUE,
  password VARCHAR(100) NOT NULL COMMENT 'BCrypt 密文',
  real_name VARCHAR(30),
  station VARCHAR(50),
  role VARCHAR(20) DEFAULT 'STATION' COMMENT 'STATION/CREW/ADMIN',
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP
) COMMENT '工作人员账号';

CREATE TABLE IF NOT EXISTS message (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  receiver_openid VARCHAR(64) NOT NULL,
  order_no VARCHAR(32),
  title VARCHAR(100),
  content VARCHAR(500),
  level TINYINT DEFAULT 0,
  read_flag TINYINT DEFAULT 0,
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP
) COMMENT '家属消息通知';

CREATE TABLE IF NOT EXISTS sys_dict (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  dict_type VARCHAR(50) NOT NULL,
  dict_code VARCHAR(50) NOT NULL,
  dict_label VARCHAR(100) NOT NULL,
  sort INT DEFAULT 0
) COMMENT '数据字典（两端状态口径唯一来源）';

-- 字典数据：状态
INSERT INTO sys_dict(dict_type,dict_code,dict_label,sort) VALUES
('ORDER_STATUS','PENDING_REVIEW','待审核',1),
('ORDER_STATUS','APPROVED','审核通过',2),
('ORDER_STATUS','IN_STATION','站内看护中',3),
('ORDER_STATUS','IN_TRIP','行程进行中',4),
('ORDER_STATUS','COMPLETED','行程完成',5),
('ORDER_STATUS','TERMINATED','异常终止',6)
ON DUPLICATE KEY UPDATE dict_label=VALUES(dict_label);

-- 测试工单：插入一条待审核数据，方便前端一开始就有东西可看
INSERT INTO elder_profile(id_card,name,gender,birth_date,phone,medical_history,allergy,mobility,family_openid)
VALUES('440101195001011234','李奶奶',0,'1950-01-01','13800001111','高血压，日常服药','青霉素','需搀扶','test_openid_001')
ON DUPLICATE KEY UPDATE name=VALUES(name);

INSERT INTO care_order(order_no,elder_id,family_openid,train_no,depart_station,arrive_station,travel_date,seat_no,contact_name,contact_phone,status)
VALUES('RC202612020001',
       (SELECT id FROM elder_profile WHERE id_card='440101195001011234'),
       'test_openid_001','G1234','广州南','武汉','2026-12-20','8车12A','李小明','13900002222','PENDING_REVIEW')
ON DUPLICATE KEY UPDATE updated_at=NOW();
