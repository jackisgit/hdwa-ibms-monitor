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


@Setter
@Getter
@Accessors(chain = true)
@TableName(value = "w_energy_quota_data")
public class EnergyQuotaData  extends BaseExtEntity<java.lang.String> {

    @JsonCreator
    public EnergyQuotaData() {
    }

    /***
     * id
     */
    @TableId(value = "id_",type = IdType.INPUT)
	private Long id;

    /***
     * 额定值
     */
    @TableField(value = "ratedValue_")
    private Double ratedValue;


    /***
     * 时间
     */
    @TableField(value = "time_")
    private java.util.Date time;


    /***
     * 项目ID
     */
    @TableField(value = "project_id_")
    private String projectId;

    @Override
    public String getPkId() {
        return null;
    }

    @Override
    public void setPkId(String pkId) {

    }

}



