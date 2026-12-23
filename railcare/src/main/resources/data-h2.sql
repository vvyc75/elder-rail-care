INSERT INTO staff_user(username,password,real_name,station,role) VALUES
('admin','$2a$10$YV5rbzgroRrzQo3qLQ9rV.dvkpz4/TG7/ht4kDrw1oE9iUnYczzKa','系统管理员','广州南站','ADMIN');

INSERT INTO elder_profile(id,id_card,name,gender,birth_date,phone,medical_history,allergy,mobility,family_openid) VALUES
(1,'440101195001011234','李奶奶',0,'1950-01-01','13800001111','高血压，日常服药','青霉素','需搀扶','mock_a28bdd1761d3ee45'),
(2,'440101194805054321','王爷爷',1,'1948-05-05','13800002222','冠心病，随身携带硝酸甘油','无','轮椅','mock_a28bdd1761d3ee45');

INSERT INTO care_order(order_no,elder_id,family_openid,train_no,depart_station,arrive_station,travel_date,seat_no,contact_name,contact_phone,status) VALUES
('RC202612020001',1,'mock_a28bdd1761d3ee45','G1234','广州南','武汉','2026-12-20','8车12A','李小明','13900002222','PENDING_REVIEW'),
('RC202612022001',2,'mock_a28bdd1761d3ee45','G888','广州南','长沙南','2026-12-25','6车08C','王小明','13900001111','IN_TRIP');

INSERT INTO order_event(order_no,event_type,level,content,operator) VALUES
('RC202612020001','SUBMIT',0,'家属提交看护申请','家属'),
('RC202612022001','SUBMIT',0,'家属提交看护申请','家属'),
('RC202612022001','REVIEW_PASS',0,'审核通过，安排工作人员陈志强随行','系统管理员'),
('RC202612022001','CHECK_IN',0,'已在广州南站候车厅接到老人，轮椅已租用','陈志强'),
('RC202612022001','PATROL',0,'老人已上车，座位 6车08C，状态平稳','陈志强');

INSERT INTO message(receiver_openid,order_no,title,content,level,read_flag) VALUES
('mock_a28bdd1761d3ee45','RC202612022001','看护申请已受理','工作人员陈志强将在广州南站候车厅接老人，请保持电话畅通。',0,1),
('mock_a28bdd1761d3ee45','RC202612022001','老人已安全上车','老人已上车就座，状态平稳，后续每 30 分钟巡视一次。',0,0);

INSERT INTO sys_dict(dict_type,dict_code,dict_label,sort) VALUES
('ORDER_STATUS','PENDING_REVIEW','待审核',1),
('ORDER_STATUS','APPROVED','审核通过',2),
('ORDER_STATUS','IN_STATION','站内看护中',3),
('ORDER_STATUS','IN_TRIP','行程进行中',4),
('ORDER_STATUS','COMPLETED','行程完成',5),
('ORDER_STATUS','TERMINATED','异常终止',6),
('MOBILITY','SELF','可自理',1),
('MOBILITY','SUPPORT','需搀扶',2),
('MOBILITY','WHEELCHAIR','轮椅',3);

ALTER TABLE elder_profile ALTER COLUMN id RESTART WITH 3;
ALTER TABLE care_order ALTER COLUMN id RESTART WITH 3;
ALTER TABLE order_event ALTER COLUMN id RESTART WITH 6;
ALTER TABLE message ALTER COLUMN id RESTART WITH 3;
