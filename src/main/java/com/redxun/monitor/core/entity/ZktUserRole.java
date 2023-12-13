package com.redxun.monitor.core.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Date;

/**
 * (ZktUserRole)实体类
 *
 * @author well jay
 * @since 2021-07-06 13:41:34
 */
@Data
@NoArgsConstructor
@Accessors(chain = true)
@TableName("zkt_user_role")
public class ZktUserRole extends Model<ZktUserRole> implements Serializable {
    private static final long serialVersionUID = -77916352126050410L;
    /**
     * 主键
     */
    @TableId(type = IdType.ASSIGN_ID)
    private String id;
    /**
     * 万达的人员id，他们那边用的int
     */
    private String employeeId;

    private String roleId;

    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private Date createTime;

    @TableField(value = "project_id")
    private String projectId;

    @TableField(value = "group_code")
    private String groupCode;

}
