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
import java.util.List;

/**
 * 环境参数表
 */
@Setter
@Getter
@Accessors(chain = true)
@TableName(value = "w_env_Param")
public class EnvParam extends BaseExtEntity<String> implements Serializable {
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
     * 参数名称（temperature / co2）
     */
    @TableField(value = "PARAM_TYPE_")
    private String paramType;

    /***
     * 所属季节ID（关联 w_seasons）
     */
    @TableField(value = "SEASON_ID_")
    private String seasonId;

    /***
     * 参数备注
     */
    @TableField(value = "REMARK_")
    private String remark;

    /***
     * 单位（℃ / ppm）
     */
    @TableField(value = "UNIT_")
    private String unit;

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

    /**
     * 参数阈值列表
     */
    @TableField(exist = false)
    private List<EnvParamThreshold> envParamThresholds;


    @Override
    public String getPkId() {
        return null;
    }

    @Override
    public void setPkId(String pkId) {

    }
}
