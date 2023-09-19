package com.redxun.monitor.core.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.redxun.common.base.entity.BaseExtEntity;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import org.springframework.format.annotation.DateTimeFormat;
import java.io.Serializable;
import java.util.Date;


@Setter
@Getter
@Accessors(chain = true)
@TableName(value = "w_energy_quota_data")
@JsonInclude(JsonInclude.Include.NON_NULL)
public class EnergyQuotaData  extends BaseExtEntity<java.lang.String>  implements Serializable {

    private static final long serialVersionUID = 1L;

    @JsonCreator
    public EnergyQuotaData() {
    }

    /***
     * id
     */
    @TableId(value = "id_",type = IdType.INPUT)
	private String id;

    /***
     * 额定值
     */
    @TableField(value = "ratedValue_")
    private Double ratedValue;


    /***
     * 时间
     */
    @TableField(value = "time_")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd")
    private Date time;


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



