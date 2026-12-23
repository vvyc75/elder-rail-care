CREATE TABLE IF NOT EXISTS elder_profile (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  id_card VARCHAR(18) NOT NULL UNIQUE,
  name VARCHAR(30) NOT NULL,
  gender TINYINT DEFAULT 0,
  birth_date DATE,
  phone VARCHAR(20),
  medical_history VARCHAR(500),
  allergy VARCHAR(255),
  mobility VARCHAR(50),
  family_openid VARCHAR(64),
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS care_order (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  order_no VARCHAR(32) NOT NULL UNIQUE,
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
  updated_at DATETIME DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS order_event (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  order_no VARCHAR(32) NOT NULL,
  event_type VARCHAR(32) NOT NULL,
  level TINYINT DEFAULT 0,
  content VARCHAR(500),
  operator VARCHAR(50),
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS staff_user (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  username VARCHAR(50) NOT NULL UNIQUE,
  password VARCHAR(100) NOT NULL,
  real_name VARCHAR(30),
  station VARCHAR(50),
  role VARCHAR(20) DEFAULT 'STATION',
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS message (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  receiver_openid VARCHAR(64) NOT NULL,
  order_no VARCHAR(32),
  title VARCHAR(100),
  content VARCHAR(500),
  level TINYINT DEFAULT 0,
  read_flag TINYINT DEFAULT 0,
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS sys_dict (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  dict_type VARCHAR(50) NOT NULL,
  dict_code VARCHAR(50) NOT NULL,
  dict_label VARCHAR(100) NOT NULL,
  sort INT DEFAULT 0
);

CREATE INDEX IF NOT EXISTS idx_event_order ON order_event(order_no);
CREATE INDEX IF NOT EXISTS idx_message_openid ON message(receiver_openid);
CREATE INDEX IF NOT EXISTS idx_order_status ON care_order(status);
