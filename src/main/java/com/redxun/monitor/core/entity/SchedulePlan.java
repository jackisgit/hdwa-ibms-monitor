package com.redxun.monitor.core.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.redxun.common.base.entity.BaseExtEntity;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.util.Date;


@Setter
@Getter
@Accessors(chain = true)
@TableName(value = "w_schedule_plan")
public class SchedulePlan  extends BaseExtEntity<java.lang.String> {

    @JsonCreator
    public SchedulePlan() {
    }

    /***
     * id
     */
    @TableId(value = "id_",type = IdType.ASSIGN_ID)
	private Long id;

    /***
     * 项目id
     */
    @TableField(value = "project_id_")
    private String projectId;

    /***
     * 交接班班次主键
     */
    @TableField(value = "shift_type_")
    private String shiftType;

    /***
     * 万信账号
     */
    @TableField(value = "username_")
    private String username;

    /***
     * 姓名
     */
    @TableField(value = "employee_name_")
    private String employeeName;

    /***
     * 职位
     */
    @TableField(value = "job_name_")
    private String jobName;

    /***
     * 排班日期
     */
    @TableField(value = "schedule_date_")
    private Date scheduleDate;

    /***
     * 星期几
     */
    @TableField(value = "week_no_")
    private Integer weekNo;

    /***
     * 是否删除(0:否 1:是)
     */
    @TableField(value = "del_flag_")
    private Short delFlag;



    @Override
    public String getPkId() {
        return null;
    }

    @Override
    public void setPkId(String pkId) {
    }

}



