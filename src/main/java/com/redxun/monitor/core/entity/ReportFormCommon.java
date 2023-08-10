
/**
 * <pre>
 *
 * 描述：常用报表实体类定义
 * 表:w_report_form_common
 * 作者：liurs
 * 邮箱: 
 * 日期:2023-07-27 11:24:05
 * 版权：万达
 * </pre>
 */
package com.redxun.monitor.core.entity;

import com.alibaba.fastjson.JSONArray;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.FastjsonTypeHandler;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import com.fasterxml.jackson.annotation.JsonCreator;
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

    //主键，自增
    @TableId(value = "id_",type = IdType.INPUT)
	private Long id;

    //集团编码
    @TableField(value = "group_code_")
    private String groupCode;
    //项目id
    @TableField(value = "project_id_")
    private String projectId;
    //模板名称
    @TableField(value = "template_name_")
    private String templateName;
    //对象设备类
    @TableField(value = "class_code_", typeHandler = JacksonTypeHandler.class)
    private List<String> classCode;
    //ibms系统模块code
    @TableField(value = "ibms_scene_code_")
    private String ibmsSceneCode;
    //ibms类型模块code
    @TableField(value = "ibms_class_code_")
    private String ibmsClassCode;


    /**
    生成子表属性的Array List
    */

}



