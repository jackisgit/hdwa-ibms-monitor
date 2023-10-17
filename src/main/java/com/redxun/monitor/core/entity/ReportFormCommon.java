package com.redxun.monitor.core.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import java.util.List;

@Setter
@Getter
@Accessors(chain = true)
@TableName(value = "w_report_form_common",autoResultMap = true)
public class ReportFormCommon  {

    @JsonCreator
    public ReportFormCommon() {
    }

    /***
     * 主键，自增
     */
    @TableId(value = "id_",type = IdType.INPUT)
	private Long id;

    /***
     * 集团编码
     */
    @TableField(value = "group_code_")
    private String groupCode;

    /***
     * 项目id
     */
    @TableField(value = "project_id_")
    private String projectId;

    /***
     * 模板名称
     */
    @TableField(value = "template_name_")
    private String templateName;

    /***
     * 对象设备类
     */
    @TableField(value = "class_code_", typeHandler = JacksonTypeHandler.class)
    @JsonProperty("classAbbrCode")
    private List<String> classCode;

    /***
     * ibms系统模块code
     */
    @TableField(value = "ibms_scene_code_")
    private String ibmsSceneCode;

    /***
     * ibms类型模块code
     */
    @TableField(value = "ibms_class_code_")
    private String ibmsClassCode;

}



