# 内河航道典型场景声光学多模态数据库管理系统 - 后端

## 技术栈
- **框架**: Spring Boot 2.7 + Spring Security
- **数据层**: MyBatis + MySQL 8.0
- **认证**: JWT Token
- **分页**: PageHelper
- **文件下载**: ZipOutputStream

## 项目结构
```
src/main/java/com/waterway/
├── InlandWaterwayApplication.java     # 启动类
├── config/
│   ├── SecurityConfig.java            # Security + JWT过滤器
│   └── GlobalExceptionHandler.java    # 全局异常处理
├── controller/
│   ├── AuthController.java            # 登录/注册
│   ├── UserController.java            # 用户管理（管理员）
│   ├── SceneController.java           # 场景管理
│   ├── OpticalDataController.java     # 光学数据
│   ├── AcousticDataController.java    # 声学数据
│   ├── AnalysisResultController.java  # 分析结果 + 仪表盘
│   └── FileController.java            # 文件预览
├── dto/
│   ├── Result.java                    # 统一返回
│   ├── PageResult.java                # 分页结果
│   ├── LoginRequest.java              # 登录请求
│   └── DataQueryDTO.java              # 查询参数
├── entity/
│   ├── User.java
│   ├── Scene.java
│   ├── OpticalData.java
│   ├── AcousticData.java
│   └── AnalysisResult.java
├── mapper/
│   ├── UserMapper.java
│   ├── SceneMapper.java
│   ├── OpticalDataMapper.java
│   ├── AcousticDataMapper.java
│   └── AnalysisResultMapper.java
├── service/
│   ├── AuthService.java
│   ├── OpticalDataService.java
│   ├── AcousticDataService.java
│   └── impl/
│       ├── AuthServiceImpl.java
│       ├── OpticalDataServiceImpl.java
│       └── AcousticDataServiceImpl.java
└── utils/
    └── JwtUtils.java

src/main/resources/
├── application.yml                    # 配置文件
├── db_init.sql                        # 数据库初始化SQL
└── mapper/
    ├── OpticalDataMapper.xml          # 动态查询SQL
    └── AcousticDataMapper.xml
```

## 快速启动

### 1. 初始化数据库
```sql
mysql -u root -p < src/main/resources/db_init.sql
```

### 2. 修改配置
编辑 `src/main/resources/application.yml`，修改数据库密码：
```yaml
spring:
  datasource:
    password: your_password   # 改为你的MySQL密码
```

### 3. 启动
```bash
mvn spring-boot:run
```
服务启动在 `http://localhost:8080/api`

## 主要接口

| 接口 | 方法 | 说明 |
|------|------|------|
| /auth/login | POST | 登录（返回JWT） |
| /auth/register | POST | 注册 |
| /scenes | GET | 获取场景列表 |
| /optical | GET | 分页查询光学数据 |
| /optical/upload | POST | 上传光学数据 |
| /optical/download | POST | 批量下载ZIP |
| /acoustic | GET | 分页查询声学数据 |
| /acoustic/upload | POST | 上传声学数据 |
| /analysis/dashboard | GET | 首页统计数据 |
| /admin/users | GET | 用户列表（管理员） |

## 默认管理员账号
- 用户名: `admin`
- 密码: `admin123`
