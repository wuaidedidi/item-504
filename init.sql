-- 设置字符集
SET NAMES utf8mb4;
SET CHARACTER SET utf8mb4;

-- 创建数据库（如不存在）
CREATE DATABASE IF NOT EXISTS floorplan_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE floorplan_db;

-- =====================================================
-- 楼栋表
-- =====================================================
CREATE TABLE IF NOT EXISTS building (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '楼栋ID',
    name VARCHAR(100) NOT NULL COMMENT '楼栋名称',
    description VARCHAR(500) COMMENT '楼栋描述',
    address VARCHAR(200) COMMENT '楼栋地址',
    total_floors INT DEFAULT 1 COMMENT '楼层总数',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='楼栋表';

-- =====================================================
-- 楼层表
-- =====================================================
CREATE TABLE IF NOT EXISTS floor (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '楼层ID',
    building_id BIGINT NOT NULL COMMENT '所属楼栋ID',
    floor_number INT NOT NULL COMMENT '楼层编号',
    name VARCHAR(100) NOT NULL COMMENT '楼层名称',
    description VARCHAR(500) COMMENT '楼层描述',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    FOREIGN KEY (building_id) REFERENCES building(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='楼层表';

-- =====================================================
-- 房间表
-- =====================================================
CREATE TABLE IF NOT EXISTS room (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '房间ID',
    floor_id BIGINT NOT NULL COMMENT '所属楼层ID',
    room_number VARCHAR(50) NOT NULL COMMENT '房间编号',
    name VARCHAR(100) NOT NULL COMMENT '房间名称',
    type VARCHAR(50) DEFAULT '办公室' COMMENT '房间类型',
    area DECIMAL(10,2) COMMENT '房间面积（平方米）',
    x_position INT NOT NULL COMMENT 'SVG X坐标',
    y_position INT NOT NULL COMMENT 'SVG Y坐标',
    width INT NOT NULL COMMENT 'SVG 宽度',
    height INT NOT NULL COMMENT 'SVG 高度',
    color VARCHAR(20) COMMENT '房间颜色',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    FOREIGN KEY (floor_id) REFERENCES floor(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='房间表';

-- =====================================================
-- 人员表
-- =====================================================
CREATE TABLE IF NOT EXISTS person (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '人员ID',
    room_id BIGINT COMMENT '所属房间ID',
    name VARCHAR(100) NOT NULL COMMENT '姓名',
    department VARCHAR(100) COMMENT '部门',
    position VARCHAR(100) COMMENT '职位',
    phone VARCHAR(20) COMMENT '电话',
    email VARCHAR(100) COMMENT '邮箱',
    avatar VARCHAR(500) COMMENT '头像URL',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    FOREIGN KEY (room_id) REFERENCES room(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='人员表';

-- =====================================================
-- 初始化数据
-- =====================================================

-- 插入楼栋数据
INSERT INTO building (id, name, description, address, total_floors) VALUES
(1, '科技创新大厦', '公司总部办公楼，集研发、办公、会议于一体', '科技园区A座', 3),
(2, '行政服务中心', '行政办公与客户服务中心', '科技园区B座', 2);

-- 插入楼层数据
INSERT INTO floor (id, building_id, floor_number, name, description) VALUES
-- 科技创新大厦楼层
(1, 1, 1, '一楼 - 接待大厅', '前台接待、会议室'),
(2, 1, 2, '二楼 - 研发中心', '软件研发部门'),
(3, 1, 3, '三楼 - 管理层', '高管办公区'),
-- 行政服务中心楼层
(4, 2, 1, '一楼 - 服务大厅', '客户服务与咨询'),
(5, 2, 2, '二楼 - 行政部门', '人事、财务、行政');

-- 插入房间数据 - 科技创新大厦一楼
INSERT INTO room (floor_id, room_number, name, type, area, x_position, y_position, width, height, color) VALUES
(1, '101', '前台接待区', '办公室', 80.00, 20, 20, 180, 100, '#4CAF50'),
(1, '102', '大会议室', '会议室', 60.00, 220, 20, 150, 100, '#2196F3'),
(1, '103', '小会议室A', '会议室', 30.00, 390, 20, 80, 100, '#2196F3'),
(1, '104', '小会议室B', '会议室', 30.00, 490, 20, 80, 100, '#2196F3'),
(1, '105', '访客休息区', '休息室', 45.00, 20, 140, 120, 80, '#FF9800'),
(1, '106', '男卫生间', '卫生间', 20.00, 160, 140, 60, 80, '#9C27B0'),
(1, '107', '女卫生间', '卫生间', 20.00, 240, 140, 60, 80, '#9C27B0'),
(1, '108', '走廊', '走廊', 100.00, 320, 140, 250, 80, '#607D8B');

-- 插入房间数据 - 科技创新大厦二楼
INSERT INTO room (floor_id, room_number, name, type, area, x_position, y_position, width, height, color) VALUES
(2, '201', '研发一组', '办公室', 100.00, 20, 20, 200, 120, '#4CAF50'),
(2, '202', '研发二组', '办公室', 100.00, 240, 20, 200, 120, '#4CAF50'),
(2, '203', '研发三组', '办公室', 100.00, 460, 20, 200, 120, '#4CAF50'),
(2, '204', '技术架构室', '办公室', 60.00, 20, 160, 140, 100, '#4CAF50'),
(2, '205', '代码评审室', '会议室', 40.00, 180, 160, 100, 100, '#2196F3'),
(2, '206', '茶水间', '休息室', 25.00, 300, 160, 80, 100, '#FF9800'),
(2, '207', '卫生间', '卫生间', 30.00, 400, 160, 80, 100, '#9C27B0'),
(2, '208', '服务器机房', '其他', 50.00, 500, 160, 160, 100, '#78909C');

-- 插入房间数据 - 科技创新大厦三楼
INSERT INTO room (floor_id, room_number, name, type, area, x_position, y_position, width, height, color) VALUES
(3, '301', 'CEO办公室', '办公室', 80.00, 20, 20, 180, 120, '#4CAF50'),
(3, '302', 'CTO办公室', '办公室', 80.00, 220, 20, 180, 120, '#4CAF50'),
(3, '303', 'CFO办公室', '办公室', 80.00, 420, 20, 180, 120, '#4CAF50'),
(3, '304', '董事会会议室', '会议室', 100.00, 20, 160, 250, 100, '#2196F3'),
(3, '305', '行政秘书区', '办公室', 50.00, 290, 160, 130, 100, '#4CAF50'),
(3, '306', '贵宾室', '休息室', 60.00, 440, 160, 160, 100, '#FF9800');

-- 插入房间数据 - 行政服务中心一楼
INSERT INTO room (floor_id, room_number, name, type, area, x_position, y_position, width, height, color) VALUES
(4, 'A101', '服务窗口区', '办公室', 120.00, 20, 20, 250, 100, '#4CAF50'),
(4, 'A102', '等候区', '休息室', 80.00, 290, 20, 180, 100, '#FF9800'),
(4, 'A103', '咨询室', '会议室', 40.00, 490, 20, 100, 100, '#2196F3'),
(4, 'A104', '档案室', '其他', 50.00, 20, 140, 120, 80, '#78909C'),
(4, 'A105', '卫生间', '卫生间', 30.00, 160, 140, 80, 80, '#9C27B0');

-- 插入房间数据 - 行政服务中心二楼
INSERT INTO room (floor_id, room_number, name, type, area, x_position, y_position, width, height, color) VALUES
(5, 'A201', '人事部', '办公室', 80.00, 20, 20, 160, 100, '#4CAF50'),
(5, 'A202', '财务部', '办公室', 80.00, 200, 20, 160, 100, '#4CAF50'),
(5, 'A203', '行政部', '办公室', 80.00, 380, 20, 160, 100, '#4CAF50'),
(5, 'A204', '会议室', '会议室', 50.00, 20, 140, 120, 80, '#2196F3'),
(5, 'A205', '茶水间', '休息室', 30.00, 160, 140, 80, 80, '#FF9800'),
(5, 'A206', '卫生间', '卫生间', 25.00, 260, 140, 70, 80, '#9C27B0');

-- 插入人员数据
INSERT INTO person (room_id, name, department, position, phone, email) VALUES
-- 一楼前台
(1, '王小美', '行政部', '前台接待', '13800138001', 'wangxiaomei@company.com'),
(1, '李婷婷', '行政部', '前台接待', '13800138002', 'litingting@company.com'),

-- 二楼研发一组
(9, '张三', '研发部', '高级工程师', '13800138003', 'zhangsan@company.com'),
(9, '李四', '研发部', '中级工程师', '13800138004', 'lisi@company.com'),
(9, '王五', '研发部', '初级工程师', '13800138005', 'wangwu@company.com'),

-- 二楼研发二组
(10, '赵六', '研发部', '技术组长', '13800138006', 'zhaoliu@company.com'),
(10, '钱七', '研发部', '高级工程师', '13800138007', 'qianqi@company.com'),
(10, '孙八', '研发部', '中级工程师', '13800138008', 'sunba@company.com'),

-- 二楼研发三组
(11, '周九', '研发部', '技术组长', '13800138009', 'zhoujiu@company.com'),
(11, '吴十', '研发部', '高级工程师', '13800138010', 'wushi@company.com'),

-- 二楼技术架构室
(12, '郑伟', '研发部', '架构师', '13800138011', 'zhengwei@company.com'),
(12, '刘洋', '研发部', '高级架构师', '13800138012', 'liuyang@company.com'),

-- 三楼CEO办公室
(17, '陈总', '管理层', 'CEO', '13800138100', 'ceo@company.com'),
(17, '助理小张', '管理层', 'CEO助理', '13800138101', 'zhuli@company.com'),

-- 三楼CTO办公室
(18, '技术王总', '管理层', 'CTO', '13800138102', 'cto@company.com'),

-- 三楼CFO办公室
(19, '财务李总', '管理层', 'CFO', '13800138103', 'cfo@company.com'),

-- 三楼行政秘书区
(21, '秘书小刘', '管理层', '行政秘书', '13800138104', 'mishu@company.com'),

-- 行政服务中心人事部
(28, '人事张主管', '人事部', '人事主管', '13800138200', 'hr_zhang@company.com'),
(28, '人事李专员', '人事部', '人事专员', '13800138201', 'hr_li@company.com'),

-- 行政服务中心财务部
(29, '财务王主管', '财务部', '财务主管', '13800138202', 'finance_wang@company.com'),
(29, '会计小赵', '财务部', '会计', '13800138203', 'finance_zhao@company.com'),

-- 行政服务中心行政部
(30, '行政刘主管', '行政部', '行政主管', '13800138204', 'admin_liu@company.com');
