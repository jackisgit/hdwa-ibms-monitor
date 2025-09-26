package com.redxun.monitor.core.dto;

import io.swagger.annotations.ApiModel;
import lombok.Data;

import java.io.Serializable;


@Data
@ApiModel(value = "停车请求实体")
public class ParkTimeDTO implements Serializable {

    /***
     * 项目id
     */
    private String projectId;

    /***
     * 日期类型（0当日1日2周3月4年）
     */
    private Integer dateTimeType;

    /***
     * 开始时间(yyyy-MM-dd)
     */
    private String startDate;

    /***
     * 结束时间(yyyy-MM-dd)
     */
    private String endDate;

    /**
     * 楼层id
     */
    private String floorId;

    /***
     * 时间段id
     */
    private Integer parkTimeConfigId;

}