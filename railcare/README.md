# 高铁独自出行老年旅客看护服务系统 · 后端

Spring Boot 3.2 + MyBatis-Plus + MySQL 8 + JWT + Knife4j。

## 运行前只改一处

打开 `src/main/resources/application.yml`，把这一行的默认密码改成你自己的 MySQL 密码：

```yaml
password: ${MYSQL_PASSWORD:123456}
```

## 启动

```bash
cd ~/Desktop/railcare
mvn spring-boot:run
```

或在 IDEA 里打开工程后点 `RailcareApplication` 旁边的绿色 ▶。

启动成功后：

- 接口文档：http://localhost:8081/doc.html
- 管理员账号：`admin / 123456`（首次启动自动创建）

## 接口清单

| 方法 | 路径 | 说明 |
|---|---|---|
| POST | /api/auth/staff/login | 工作人员登录 |
| POST | /api/auth/family/login | 家属登录（code 或 phone，自动 mock openid） |
| GET | /api/elders | 老人档案列表 |
| POST | /api/elders | 新建/修改老人档案 |
| POST | /api/orders | 提交看护申请 |
| GET | /api/orders?openid=&status= | 我的看护订单 |
| GET | /api/orders/{orderNo} | 工单详情 + 时间线 |
| GET | /api/admin/orders | 审核列表（车次/身份证/状态筛选） |
| GET | /api/admin/dashboard | 首页统计 + 紧急告警 |
| POST | /api/admin/orders/{orderNo}/review | 审核通过 / 驳回 |
| POST | /api/admin/orders/{orderNo}/events | 进站/巡视/异常/交接 |
| GET | /api/messages?openid= | 家属消息 |
| GET | /api/dict/{type} | 数据字典 |

## 状态流转

PENDING_REVIEW → APPROVED → IN_STATION → IN_TRIP → COMPLETED，任意未完成状态可 → TERMINATED。
所有变更只能走 `OrderService.transfer`，绕过会被拒绝。
