-- ============================================
-- Spring Cloud 微服务项目数据库初始化脚本
-- 数据库: PostgreSQL
-- ============================================

-- 创建用户表（SSH服务使用）
DROP TABLE IF EXISTS t_user CASCADE;
CREATE TABLE t_user (
    id BIGSERIAL PRIMARY KEY,                    -- 主键，自增
    username VARCHAR(50) NOT NULL UNIQUE,        -- 用户名，唯一
    email VARCHAR(100),                          -- 邮箱
    phone VARCHAR(20),                           -- 手机号
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,  -- 创建时间
    CONSTRAINT uk_username UNIQUE (username)
);

-- 用户表注释
COMMENT ON TABLE t_user IS '用户表 - SSH服务使用';
COMMENT ON COLUMN t_user.id IS '用户ID';
COMMENT ON COLUMN t_user.username IS '用户名';
COMMENT ON COLUMN t_user.email IS '邮箱地址';
COMMENT ON COLUMN t_user.phone IS '手机号码';
COMMENT ON COLUMN t_user.create_time IS '创建时间';

-- 创建订单表（SSM服务使用）
DROP TABLE IF EXISTS t_order CASCADE;
CREATE TABLE t_order (
    id BIGSERIAL PRIMARY KEY,                    -- 主键，自增
    order_no VARCHAR(50) NOT NULL UNIQUE,        -- 订单号，唯一
    user_id BIGINT NOT NULL,                     -- 用户ID（关联t_user表）
    amount DECIMAL(10, 2) NOT NULL,              -- 订单金额
    status VARCHAR(20) DEFAULT 'PENDING',        -- 订单状态：PENDING/PAID/CANCELLED
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,  -- 创建时间
    CONSTRAINT uk_order_no UNIQUE (order_no)
);

-- 订单表注释
COMMENT ON TABLE t_order IS '订单表 - SSM服务使用';
COMMENT ON COLUMN t_order.id IS '订单ID';
COMMENT ON COLUMN t_order.order_no IS '订单编号';
COMMENT ON COLUMN t_order.user_id IS '用户ID';
COMMENT ON COLUMN t_order.amount IS '订单金额';
COMMENT ON COLUMN t_order.status IS '订单状态';
COMMENT ON COLUMN t_order.create_time IS '创建时间';

-- 插入测试数据
INSERT INTO t_user (username, email, phone) VALUES
('zhangsan', 'zhangsan@example.com', '13800138000'),
('lisi', 'lisi@example.com', '13900139000'),
('wangwu', 'wangwu@example.com', '13700137000');

INSERT INTO t_order (order_no, user_id, amount, status) VALUES
('ORD20260402001', 1, 199.99, 'PAID'),
('ORD20260402002', 2, 299.50, 'PENDING'),
('ORD20260402003', 1, 89.00, 'PAID');

-- 查询验证
SELECT * FROM t_user;
SELECT * FROM t_order;
