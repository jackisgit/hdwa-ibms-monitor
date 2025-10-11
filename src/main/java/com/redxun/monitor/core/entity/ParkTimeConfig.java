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

import java.io.Serializable;


@Setter
@Getter
@Accessors(chain = true)
@TableName(value = "w_park_time_config")
public class ParkTimeConfig extends BaseExtEntity<String> implements Serializable {

    private static final long serialVersionUID = 1L;

    @JsonCreator
    public ParkTimeConfig() {
    }

    /***
     * id
     */
    @TableId(value = "id_", type = IdType.AUTO)
    private String id;

    /***
     * 名称
     */
    @TableField(value = "name_")
    private String name;

    /***
     * 结束时间
     */
    @TableField(value = "start_time_")
    private String startTime;

    /***
     * 结束时间
     */
    @TableField(value = "end_time_")
    private String endTime;


    /***
     * 时间类型(1通用时间2其它时间)
     */
    @TableField(value = "time_type_")
    private Integer timeType;

    /***
     * 序号
     */
    @TableField(value = "sort_")
    private Integer sort;

    /***
     * 跨天标识 0正常 1跨天
     */
    @TableField(value = "stride_day_flag_")
    private Integer strideDayFlag;


    @Override
    public String getPkId() {
        return null;
    }

    @Override
    public void setPkId(String pkId) {

    }

}



