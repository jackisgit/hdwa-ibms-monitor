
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


/**
 * <pre>
 *
 * 描述：合规报表-报表分组实体类定义
 * 表：w_spreadsheet_group
 * 作者：hejunbao
 * 日期:2025-12-17 10:18:48
 * 版权：惠达万安
 * </pre>
 */
@Setter
@Getter
@Accessors(chain = true)
@TableName(value = "w_spreadsheet_group")
public class SpreadsheetGroup extends BaseExtEntity<java.lang.String> {

    @JsonCreator
    public SpreadsheetGroup() {
    }

    /**
     * 主键ID
     */
    @TableId(value = "ID_", type = IdType.AUTO)
    private String id;

    /**
     * 分组名称
     */
    @TableField(value = "NAME_")
    private String name;

    /**
     * 项目id
     */
    @TableField(value = "PROJECT_ID_")
    private String projectId;

    /**
     * 上级id
     */
    @TableField(value = "PARENT_ID_")
    private String parentId;

    /**
     * 排序号
     */
    @TableField(value = "SORT_")
    private Integer sort;

    /**
     * 有效状态
     */
    @TableField(value = "VALID_")
    private Short valid;

    /**
     * 子分组
     */
    @TableField(exist = false)
    private List<SpreadsheetGroup> children;

    /**
     * 下属报表数量
     */
    @TableField(exist = false)
    private Integer count;

    @Override
    public String getPkId() {
        return id;
    }

    @Override
    public void setPkId(String pkId) {
        this.id = pkId;
    }

}



