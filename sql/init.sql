-- calendar_model，日历与模式绑定关系表
ALTER TABLE `hdwa_ibms_monitor`.`logical_grouping`
CHANGE COLUMN `logical_grouping_id` `logical_grouping_id_` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '主键id' FIRST,
CHANGE COLUMN `group_code` `group_code_` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '集团编码' AFTER `logical_grouping_id_`,
CHANGE COLUMN `project_id` `project_id_` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '项目Id' AFTER `group_code_`,
CHANGE COLUMN `parent_id` `parent_id_` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '0' COMMENT '父编组id,默认为\"0\"，0代表顶层' AFTER `project_id_`,
CHANGE COLUMN `ibms_scene_code` `ibms_scene_code_` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '场景' AFTER `parent_id_`,
CHANGE COLUMN `ibms_class_code` `ibms_class_code_` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '中控对象类code' AFTER `ibms_scene_code_`,
CHANGE COLUMN `logical_grouping_name` `logical_grouping_name_` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '编组名称' AFTER `ibms_class_code_`,
CHANGE COLUMN `remark` `remark_` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '描述' AFTER `logical_grouping_name_`,
CHANGE COLUMN `first_code` `first_code_` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '一级代码' AFTER `remark_`,
CHANGE COLUMN `second_code` `second_code_` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '二级代码' AFTER `first_code_`,
CHANGE COLUMN `sequence` `sequence_` smallint(0) NULL COMMENT '展示顺序' AFTER `second_code_`,
CHANGE COLUMN `obj_num` `obj_num_` int(0) NULL DEFAULT 0 COMMENT '编组下对象数量' AFTER `sequence_`,
CHANGE COLUMN `create_time` `create_time_` datetime(0) NULL DEFAULT NULL COMMENT '创建时间:时间格式为yyyyMMddHHmmss' AFTER `obj_num_`,
CHANGE COLUMN `update_time` `update_time_` datetime(0) NULL DEFAULT NULL COMMENT '更新时间:时间格式为yyyyMMddHHmmss' AFTER `create_time_`,
CHANGE COLUMN `valid` `valid_` tinyint(1) NULL DEFAULT 1 COMMENT '有效状态(1-有效；0-无效)' AFTER `update_time_`,
CHANGE COLUMN `group_extra` `group_extra_` json NULL COMMENT '编组扩展字段' AFTER `valid_`,
CHANGE COLUMN `img_path` `img_path_` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '图片路径' AFTER `floor_sequence_id`,
MODIFY COLUMN `floor_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci GENERATED ALWAYS AS (json_unquote(json_extract(`group_extra_`,_utf8mb4'$.floorId'))) VIRTUAL COMMENT '楼层id' NULL AFTER `group_extra_`,
MODIFY COLUMN `floor_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci GENERATED ALWAYS AS (json_unquote(json_extract(`group_extra_`,_utf8mb4'$.floorName'))) VIRTUAL COMMENT '楼层名称' NULL AFTER `floor_id`,
MODIFY COLUMN `floor_sequence_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci GENERATED ALWAYS AS (json_unquote(json_extract(`group_extra_`,_utf8mb4'$.floorSequenceID'))) VIRTUAL COMMENT '楼层序列号' NULL AFTER `floor_name`,
ADD COLUMN `TENANT_ID_` varchar(20) NULL AFTER `img_path_`,
ADD COLUMN `COMPANY_ID_` varchar(20) NULL AFTER `TENANT_ID_`,
ADD COLUMN `CREATE_BY_` varchar(20) NULL AFTER `COMPANY_ID_`,
ADD COLUMN `CREATE_DEP_ID_` varchar(20) NULL AFTER `CREATE_BY_`,
ADD COLUMN `DELETED_` tinyint(1) NOT NULL COMMENT '状态' AFTER `CREATE_DEP_ID_`,
ADD COLUMN `UPDATE_BY_` varchar(20) NULL AFTER `DELETED_`,
DROP PRIMARY KEY,
ADD PRIMARY KEY (`logical_grouping_id_`) USING BTREE;

rename table `hdwa_ibms_monitor`.`logical_grouping` to w_logical_grouping ;

ALTER TABLE `hdwa_ibms_monitor`.`w_logical_grouping`
CHANGE COLUMN `floor_id` `floor_id_` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci GENERATED ALWAYS AS (json_unquote(json_extract(`group_extra_`,_utf8mb4'$.floorId'))) VIRTUAL COMMENT '楼层id' NULL AFTER `group_extra_`,
CHANGE COLUMN `floor_name` `floor_name_` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci GENERATED ALWAYS AS (json_unquote(json_extract(`group_extra_`,_utf8mb4'$.floorName'))) VIRTUAL COMMENT '楼层名称' NULL AFTER `floor_id_`,
CHANGE COLUMN `floor_sequence_id` `floor_sequence_id_` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci GENERATED ALWAYS AS (json_unquote(json_extract(`group_extra_`,_utf8mb4'$.floorSequenceID'))) VIRTUAL COMMENT '楼层序列号' NULL AFTER `floor_name_`;



-------------------------------------------------------------------------------------------------------------------------------------------------------------------

rename table hdwa_ibms_monitor.energy_rated_data to w_energy_quota_data ;
ALTER TABLE hdwa_ibms_monitor.w_energy_quota_data
CHANGE COLUMN id id_ bigint NOT NULL AUTO_INCREMENT FIRST,
CHANGE COLUMN ratedValue ratedValue_ double NULL DEFAULT NULL AFTER id_,
CHANGE COLUMN time time_ datetime NULL DEFAULT NULL AFTER ratedValue_,
CHANGE COLUMN projectId project_id_ varchar(20) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL AFTER time_,
DROP PRIMARY KEY,
ADD PRIMARY KEY (id_) USING BTREE;

ALTER TABLE hdwa_ibms_monitor.w_energy_quota_data
MODIFY COLUMN id_ bigint(0) NOT NULL AUTO_INCREMENT COMMENT '定额ID' FIRST,
MODIFY COLUMN ratedValue_ double NULL DEFAULT NULL COMMENT '定额值' AFTER id_,
MODIFY COLUMN time_ datetime(0) NULL DEFAULT NULL COMMENT '时间' AFTER ratedValue_,
MODIFY COLUMN project_id_ varchar(20) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '项目ID' AFTER time_,
ADD COLUMN TENANT_ID_ varchar(255) NULL AFTER project_id_,
ADD COLUMN COMPANY_ID_ varchar(255) NULL AFTER TENANT_ID_,
ADD COLUMN CREATE_BY_ varchar(255) NULL AFTER COMPANY_ID_,
ADD COLUMN UPDATE_BY_ varchar(255) NULL AFTER CREATE_BY_,
ADD COLUMN CREATE_DEP_ID_ varchar(255) NULL AFTER UPDATE_BY_,
ADD COLUMN CREATE_TIME_ datetime(0) NULL AFTER CREATE_DEP_ID_,
ADD COLUMN UPDATE_TIME_ datetime(0) NULL AFTER CREATE_TIME_;

-------------------------------------------------------------------------------------------------------------------------------------------------------------------

rename table handover_shift to w_shift_handover_record;

ALTER TABLE hdwa_ibms_monitor.w_shift_handover_record
CHANGE COLUMN handover_shift_id HANDOVER_SHIFT_ID_ varchar(42) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '交接班记录唯一标识' FIRST,
CHANGE COLUMN project_id PROJECT_ID_ varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '项目ID' AFTER HANDOVER_SHIFT_ID_,
CHANGE COLUMN handover_person_id HANDOVER_PERSON_ID_ varchar(42) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '交班人id' AFTER PROJECT_ID_,
CHANGE COLUMN handover_person_name HANDOVER_PERSON_NAME_ varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '交班人名称' AFTER HANDOVER_PERSON_ID_,
CHANGE COLUMN shift_type SHIFT_TYPE_ varchar(42) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '班次' AFTER HANDOVER_PERSON_NAME_,
CHANGE COLUMN handover_postion_id HANDOVER_POSTION_ID_ varchar(42) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '交接岗位id' AFTER SHIFT_TYPE_,
CHANGE COLUMN handover_postion_name HANDOVER_POSTION_NAME_ varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '交接岗位名称' AFTER HANDOVER_POSTION_ID_,
CHANGE COLUMN handover_content HANDOVER_CONTENT_ varchar(2000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '交班工作内容' AFTER HANDOVER_POSTION_NAME_,
CHANGE COLUMN handover_alarm HANDOVER_ALARM_ varchar(2000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '报警处理交接内容' AFTER HANDOVER_CONTENT_,
CHANGE COLUMN handover_time HANDOVER_TIME_ datetime(0) NULL DEFAULT NULL COMMENT '交班时间:时间格式为yyyyMMddHHmmss' AFTER HANDOVER_ALARM_,
CHANGE COLUMN recipient_id RECIPIENT_ID_ varchar(42) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '接班人Id' AFTER HANDOVER_TIME_,
CHANGE COLUMN recipient_name RECIPIENT_NAME_ varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '接班人名称' AFTER RECIPIENT_ID_,
CHANGE COLUMN recipient_time RECIPIENT_TIME_ datetime(0) NULL DEFAULT NULL COMMENT '接班时间:时间格式为yyyyMMddHHmmss' AFTER RECIPIENT_NAME_,
CHANGE COLUMN remark REMARK_ varchar(2000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '备注' AFTER RECIPIENT_TIME_,
CHANGE COLUMN comments COMMENTS_ json NULL COMMENT '批注' AFTER REMARK_,
CHANGE COLUMN handover_state HANDOVER_STATE_ varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '交接班状态:0-待接班；1-已接班' AFTER COMMENTS_,
CHANGE COLUMN version VERSION_ smallint(0) NULL DEFAULT NULL COMMENT '版本号,从0开始' AFTER HANDOVER_STATE_,
CHANGE COLUMN create_time CREATE_TIME_ datetime(0) NOT NULL COMMENT '创建时间:时间格式为yyyyMMddHHmmss' AFTER VERSION_,
CHANGE COLUMN update_time UPDATE_TIME_ datetime(0) NULL DEFAULT NULL COMMENT '更新时间:时间格式为yyyyMMddHHmmss' AFTER CREATE_TIME_,
CHANGE COLUMN valid VALID_ tinyint(0) NULL DEFAULT 1 COMMENT '有效状态' AFTER UPDATE_TIME_,
ADD COLUMN TENANT_ID_ varchar(255) NULL AFTER VALID_,
ADD COLUMN COMPANY_ID_ varchar(255) NULL AFTER TENANT_ID_,
ADD COLUMN CREATE_BY_ varchar(255) NULL AFTER COMPANY_ID_,
ADD COLUMN UPDATE_BY_ varchar(255) NULL AFTER CREATE_BY_,
ADD COLUMN CREATE_DEP_ID_ varchar(255) NULL AFTER UPDATE_BY_,
DROP PRIMARY KEY,
ADD PRIMARY KEY (HANDOVER_SHIFT_ID_) USING BTREE;

rename table w_shift_handover_record to w_handover_record;

-------------------------------------------------------------------------------------------------------------------------------------------------------------------

ALTER TABLE hdwa_ibms_monitor.schedule_plan
CHANGE COLUMN id id_ bigint NOT NULL COMMENT 'id' FIRST,
CHANGE COLUMN project_id project_id_ varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '项目id' AFTER id_,
CHANGE COLUMN shift_type shift_type_ varchar(42) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '交接班班次主键' AFTER project_id_,
CHANGE COLUMN username username_ varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '万信账号' AFTER shift_type_,
CHANGE COLUMN employee_name employee_name_ varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '姓名' AFTER username_,
CHANGE COLUMN job_name job_name_ varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '' COMMENT '职位' AFTER employee_name_,
CHANGE COLUMN schedule_date schedule_date_ date NOT NULL COMMENT '排班日期' AFTER job_name_,
CHANGE COLUMN week_no week_no_ int NOT NULL COMMENT '星期几' AFTER schedule_date_,
CHANGE COLUMN create_time create_time_ datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间' AFTER week_no_,
CHANGE COLUMN update_time update_time_ datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间' AFTER create_time_,
CHANGE COLUMN del_flag del_flag_ tinyint(1) NULL DEFAULT 0 COMMENT '是否删除(0:否 1:是)' AFTER update_time_,
DROP PRIMARY KEY,
ADD PRIMARY KEY (id_) USING BTREE;

rename table schedule_plan to w_schedule_plan;

ALTER TABLE hdwa_ibms_monitor.w_schedule_plan
ADD COLUMN TENANT_ID_ varchar(255) NULL AFTER del_flag_,
ADD COLUMN COMPANY_ID_ varchar(255) NULL AFTER TENANT_ID_,
ADD COLUMN CREATE_BY_ varchar(255) NULL AFTER COMPANY_ID_,
ADD COLUMN UPDATE_BY_  varchar(255) NULL AFTER CREATE_BY_,
ADD COLUMN CREATE_DEP_ID_ varchar(255) NULL AFTER UPDATE_BY_;

ALTER TABLE hdwa_ibms_monitor.w_schedule_plan
CHANGE COLUMN id_ ID_ bigint(0) NOT NULL COMMENT 'id' FIRST,
CHANGE COLUMN project_id_ PROJECT_ID_ varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '项目id' AFTER ID_,
CHANGE COLUMN shift_type_ SHIFT_TYPE_ varchar(42) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '交接班班次主键' AFTER PROJECT_ID_,
CHANGE COLUMN username_ USERNAME_ varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '万信账号' AFTER SHIFT_TYPE_,
CHANGE COLUMN employee_name_ EMPLOYEE_NAME_ varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '姓名' AFTER USERNAME_,
CHANGE COLUMN job_name_ JOB_NAME_ varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '' COMMENT '职位' AFTER EMPLOYEE_NAME_,
CHANGE COLUMN schedule_date_ SCHEDULE_DATE_ date NOT NULL COMMENT '排班日期' AFTER JOB_NAME_,
CHANGE COLUMN week_no_ WEEK_NO_ int(0) NOT NULL COMMENT '星期几' AFTER SCHEDULE_DATE_,
CHANGE COLUMN create_time_ CREATE_TIME_ datetime(0) NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间' AFTER WEEK_NO_,
CHANGE COLUMN update_time_ UPDATE_TIME_ datetime(0) NULL DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间' AFTER CREATE_TIME_,
CHANGE COLUMN del_flag_ DEL_FLAG_ tinyint(1) NULL DEFAULT 0 COMMENT '是否删除(0:否 1:是)' AFTER UPDATE_TIME_,
DROP PRIMARY KEY,
ADD PRIMARY KEY (ID_) USING BTREE;









