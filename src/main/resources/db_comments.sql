-- Users Table
COMMENT ON TABLE users IS '用户表。存储所有系统用户的登录凭证、角色权限、考勤规则设置及个人资料';
COMMENT ON COLUMN users.id IS '用户主键。系统内部唯一标识，关联考勤记录等所有从表';
COMMENT ON COLUMN users.username IS '用户名。登录账号，注册时需唯一';
COMMENT ON COLUMN users.password IS '密码。当前存储明文，用于登录时的凭据验证';
COMMENT ON COLUMN users.role IS '角色 (USER/ADMIN)。ADMIN 角色拥有进入管理面板 (/admin) 的权限';
COMMENT ON COLUMN users.created_at IS '账户创建时间。用于审计用户注册时间';
COMMENT ON COLUMN users.work_start_time IS '规定上班时间 (如 09:00)。每日打卡时，若签到晚于此时间+缓冲期，则判定为迟到';
COMMENT ON COLUMN users.work_end_time IS '规定下班时间 (如 17:30)。每日打卡时，若签退早于此时间，判定为早退；晚于此时间一定幅度，判定为加班';
COMMENT ON COLUMN users.monthly_work_time_limit IS '月度工时目标 (小时)。用于统计月度报表时计算是否达标或加班时长';
COMMENT ON COLUMN users.rest_start_time IS '午休开始时间。计算日工时时，会扣除该时段与工作时段的重叠部分';
COMMENT ON COLUMN users.rest_end_time IS '午休结束时间。计算日工时时，会扣除该时段与工作时段的重叠部分';
COMMENT ON COLUMN users.full_name IS '全名。显示在个人资料页和管理员的用户列表中';
COMMENT ON COLUMN users.avatar_url IS '头像URL。显示在侧边栏顶部和个人资料页';
COMMENT ON COLUMN users.department IS '部门。用于管理员区分用户所属组织';
COMMENT ON COLUMN users.position IS '职位。用于管理员查看用户职级';
COMMENT ON COLUMN users.email IS '邮箱。用于接收系统通知（预留功能）及资料展示';
COMMENT ON COLUMN users.phone IS '电话。个人资料展示';
COMMENT ON COLUMN users.bio IS '个人简介。个人资料页的自我介绍';

-- SysPage Table
COMMENT ON TABLE sys_pages IS '系统页面权限定义表。定义系统中受权限控制的页面资源';
COMMENT ON COLUMN sys_pages.id IS '权限ID';
COMMENT ON COLUMN sys_pages.code IS '权限代码 (如 home, admin)。前端路由守卫 (router guard) 使用此代码判断用户是否有权访问对应路由';
COMMENT ON COLUMN sys_pages.name IS '权限名称。展示用途';
COMMENT ON COLUMN sys_pages.description IS '权限描述';

-- UserPagePermission Table
COMMENT ON TABLE user_page_permissions IS '用户-页面权限关联表。多对多关系，决定用户能访问哪些页面';
COMMENT ON COLUMN user_page_permissions.user_id IS '关联用户ID';
COMMENT ON COLUMN user_page_permissions.page_id IS '关联页面权限ID';

-- DailyAttendance Table
COMMENT ON TABLE daily_attendance IS '每日考勤汇总表。以“人+天”为维度，聚合当天的打卡流水，是考勤统计和展示的核心表';
COMMENT ON COLUMN daily_attendance.id IS '每日考勤主键';
COMMENT ON COLUMN daily_attendance.user_id IS '关联用户';
COMMENT ON COLUMN daily_attendance.date IS '考勤日期。查询历史记录、月度日历渲染时的主要索引字段';
COMMENT ON COLUMN daily_attendance.check_in IS '最早签到时间。取自当日最早的一条 IN 类型流水，用于计算迟到';
COMMENT ON COLUMN daily_attendance.check_out IS '最晚签退时间。取自当日最晚的一条 OUT 类型流水，用于计算早退和工时';
COMMENT ON COLUMN daily_attendance.status IS '考勤状态 (Normal, Late, Early, Absent, Leave, Holiday)。用于在日历上显示不同颜色的状态点';
COMMENT ON COLUMN daily_attendance.work_time_minutes IS '当日有效工时 (分钟)。扣除休息时间后的实际工作时长，用于月度统计';
COMMENT ON COLUMN daily_attendance.is_modified IS '修正标记。若为 true，表示该记录由补卡或管理员修改产生，而非原始打卡自动生成';
COMMENT ON COLUMN daily_attendance.correction_reason IS '修正/缺勤原因。展示在详情中，说明为何状态异常或为何修改';

-- AttendanceRecord Table
COMMENT ON TABLE attendance_records IS '原始打卡流水表。记录每一次打卡操作，作为不可篡改的审计依据';
COMMENT ON COLUMN attendance_records.id IS '流水主键';
COMMENT ON COLUMN attendance_records.user_id IS '打卡用户';
COMMENT ON COLUMN attendance_records.timestamp IS '打卡时间戳。使用服务器接收请求的时间，防止客户端修改系统时间作弊';
COMMENT ON COLUMN attendance_records.type IS '打卡类型 (IN/OUT)。IN 为上班签到，OUT 为下班签退';
COMMENT ON COLUMN attendance_records.source IS '打卡来源 (WEB/MOBILE)。预留字段，用于区分打卡设备';

-- AttendanceCorrection Table
COMMENT ON TABLE attendance_corrections IS '补卡/修正记录表。记录对 DailyAttendance 的每一次修改操作历史';
COMMENT ON COLUMN attendance_corrections.id IS '补卡记录主键';
COMMENT ON COLUMN attendance_corrections.daily_attendance_id IS '关联的每日考勤记录';
COMMENT ON COLUMN attendance_corrections.original_check_in IS '修改前的签到时间。用于审计对比';
COMMENT ON COLUMN attendance_corrections.new_check_in IS '修改后的签到时间。生效的新时间';
COMMENT ON COLUMN attendance_corrections.original_check_out IS '修改前的签退时间';
COMMENT ON COLUMN attendance_corrections.new_check_out IS '修改后的签退时间';
COMMENT ON COLUMN attendance_corrections.reason IS '修改原因。用户提交补卡申请或管理员修改时填写的说明';
COMMENT ON COLUMN attendance_corrections.operator_id IS '操作人ID。记录是谁执行了修改（用户自己或管理员）';

-- LeaveApplication Table
COMMENT ON TABLE leave_applications IS '请假申请表。存储用户的请假请求及审批状态';
COMMENT ON COLUMN leave_applications.id IS '申请主键';
COMMENT ON COLUMN leave_applications.user_id IS '申请人';
COMMENT ON COLUMN leave_applications.date IS '请假日期。系统会在审批通过后，将对应日期的 DailyAttendance 状态改为 Leave';
COMMENT ON COLUMN leave_applications.type IS '请假类型 (sick, annual, personal 等)。展示在申请列表';
COMMENT ON COLUMN leave_applications.reason IS '请假理由';
COMMENT ON COLUMN leave_applications.status IS '审批状态 (PENDING, APPROVED, REJECTED, CANCELLED)。管理员审批的依据';
COMMENT ON COLUMN leave_applications.created_at IS '申请提交时间';
COMMENT ON COLUMN leave_applications.reviewed_at IS '审批操作时间';

-- JapanHoliday Table
COMMENT ON TABLE japan_holidays IS '节假日配置表。存储免除考勤日期的清单';
COMMENT ON COLUMN japan_holidays.date IS '节假日日期。每日考勤计算状态时，若当日为此日期且用户未打卡，状态记为 Holiday 而非 Absent';
COMMENT ON COLUMN japan_holidays.name IS '节日名称。展示在日历上';

-- SystemConfig Table
COMMENT ON TABLE system_config IS '系统配置表。存储全局键值对配置';
COMMENT ON COLUMN system_config.config_key IS '配置键 (如 app_version)';
COMMENT ON COLUMN system_config.config_value IS '配置值。前端初始化时会获取 app_version 校验版本';

-- SystemNotification Table
COMMENT ON TABLE system_notifications IS '系统通知表。存储发送给用户的站内信';
COMMENT ON COLUMN system_notifications.id IS '通知主键';
COMMENT ON COLUMN system_notifications.user_id IS '接收用户';
COMMENT ON COLUMN system_notifications.content IS '通知内容。展示在首页走马灯或通知列表中';
COMMENT ON COLUMN system_notifications.type IS '通知类型。决定通知图标样式 (如 success, warning)';
COMMENT ON COLUMN system_notifications.created_at IS '创建时间';
COMMENT ON COLUMN system_notifications.is_read IS '已读状态。为 true 时不再出现在未读列表或走马灯中';
