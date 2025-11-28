
/**
 * <pre>
 *
 * 描述：数据分析-模版分组实体类定义
 * 表:template_group
 * 作者：hejunbao
 * 邮箱:
 * 日期:2025-11-26 10:39:07
 * 版权：万达
 * </pre>
 */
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

import java.util.List;


@Setter
@Getter
@Accessors(chain = true)
@TableName(value = "w_template_group")
public class TemplateGroup extends BaseExtEntity<java.lang.Integer> {

    @JsonCreator
    public TemplateGroup() {
    }

    //主键ID
    @TableId(value = "ID_", type = IdType.AUTO)
    private Integer id;

    //分组名称
    @TableField(value = "NAME_")
    private String name;
    //项目id
    @TableField(value = "PROJECT_ID_")
    private String projectId;
    //排序号
    @TableField(value = "SORT_")
    private Integer sort;
    //有效状态
    @TableField(value = "VALID_")
    private Short valid;

    @TableField(exist = false)
    private List<TemplateInfo> templateInfoList;


    @Override
    public Integer getPkId() {
        return id;
    }

    @Override
    public void setPkId(Integer pkId) {
        this.id = pkId;
    }

}



