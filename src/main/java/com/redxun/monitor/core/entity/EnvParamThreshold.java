package com.redxun.monitor.core.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.redxun.common.base.entity.BaseExtEntity;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 环境参数阈值
 */
@Setter
@Getter
@Accessors(chain = true)
@TableName(value = "w_env_param_threshold")
public class EnvParamThreshold extends BaseExtEntity<String> implements Serializable {
    private static final long serialVersionUID = 1L;

    /***
     * 主键ID
     */
    @TableId(value = "ID_", type = IdType.INPUT)
    private String id;

    /***
     * 名称
     */
    @TableField(value = "NAME_")
    private String name;

    /***
     * 环境参数ID（关联 w_env_param）
     */
    @TableField(value = "PARAM_ID_")
    private String paramId;


    /***
     * 环境参数类型
     */
    @TableField(value = "PARAM_TYPE_")
    private String paramType;

    /***
     * 阈值类型（low_limit / standard_min / standard_max / high_limit / comfortable_max / high_limit / extra_high）
     */
    @TableField(value = "THRESHOLD_TYPE_")
    private String thresholdType;

    /***
     * 阈值数值
     */
    @TableField(value = "VALUE_")
    private BigDecimal value;

    /***
     * 阈值颜色
     */
    @TableField(value = "COLOR_")
    private String color;

    /***
     * 有效状态
     */
    @TableField(value = "VALID_")
    private Integer valid;

    /***
     * 排序
     */
    @TableField(value = "SORT_")
    private Integer sort;

    @Override
    public String getPkId() {
        return null;
    }

    @Override
    public void setPkId(String pkId) {

    }
}
