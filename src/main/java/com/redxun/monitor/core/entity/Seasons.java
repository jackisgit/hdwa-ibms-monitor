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

/**
 * 环境参数表
 */
@Setter
@Getter
@Accessors(chain = true)
@TableName(value = "w_seasons")
public class Seasons extends BaseExtEntity<String> implements Serializable {
    private static final long serialVersionUID = 1L;

    /***
     * 主键ID
     */
    @TableId(value = "ID_", type = IdType.INPUT)
    private String id;

    /***
     * 季节代码
     */
    @TableField(value = "SEASON_CODE_")
    private String seasonCode;

    /***
     * 季节名称
     */
    @TableField(value = "SEASON_NAME_")
    private String seasonName;

    /***
     * 季节颜色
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
