
/**
 * <pre>
 *
 * 描述：数据分析-模版信息实体类定义
 * 表:template_info
 * 作者：hejunbao
 * 邮箱:
 * 日期:2025-11-26 15:50:34
 * 版权：万达
 * </pre>
 */
package com.redxun.monitor.core.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.redxun.common.base.entity.BaseExtEntity;
import com.redxun.monitor.core.dto.TemplateAnalyseDataDTO;
import com.redxun.monitor.core.dto.TemplateObjectDTO;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.util.List;


@Setter
@Getter
@Accessors(chain = true)
@TableName(value = "w_template_info", autoResultMap = true)
public class TemplateInfo extends BaseExtEntity<java.lang.String> {

    @JsonCreator
    public TemplateInfo() {
    }

    /**
     * 主键ID
     */
    @TableId(value = "ID_", type = IdType.AUTO)
    private String id;

    /**
     * 分析参数list
     */
    @TableField(value = "ANALYSE_PARAMS_", typeHandler = JacksonTypeHandler.class)
    private List<TemplateObjectDTO> analyseParams;

    /**
     * 默认视图
     */
    @TableField(value = "DEFAULT_VIEW_", typeHandler = JacksonTypeHandler.class)
    private TemplateAnalyseDataDTO defaultView;

    /**
     * 分组id
     */
    @TableField(value = "GROUP_ID_")
    private Integer groupId;

    /**
     * 模版名称
     */
    @TableField(value = "NAME_")
    private String name;

    /**
     * 项目id
     */
    @TableField(value = "PROJECT_ID_")
    private String projectId;

    /**
     * 排序号
     */
    @TableField(value = "SORT_")
    private Integer sort;

    /**
     * 模版类型 0 项目模版 1 个人模版
     */
    @TableField(value = "TYPE_")
    private Integer type;

    /**
     * 有效状态
     */
    @TableField(value = "VALID_")
    private Short valid;


    @Override
    public String getPkId() {
        return id;
    }

    @Override
    public void setPkId(String pkId) {
        this.id = pkId;
    }


}



