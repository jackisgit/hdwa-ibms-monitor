package com.redxun.monitor.core.dto;

import io.swagger.annotations.ApiModel;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;


@Data
@ApiModel(value = "停车请求实体")
public class ParkTimeDTO implements Serializable {

    /***
     * 项目id
     */
    @NotBlank(message = "项目id不能为空")
    private String projectId;

    /***
     * 日期类型（0当日1日2周3月4年）
     */
    @NotBlank(message = "日期类型（0当日1日2周3月4年）不能为空")
    private Integer dateTimeType;

    /***
     * 开始时间(yyyy-MM-dd)
     */
    @NotBlank(message = "开始时间(yyyy-MM-dd)不能为空")
    private String startDate;

    /***
     * 结束时间(yyyy-MM-dd)
     */
    @NotBlank(message = "结束时间(yyyy-MM-dd)不能为空")
    private String endDate;

    /**
     * 楼层id
     */
    @NotBlank(message = "楼层id不能为空")
    private String floorId;

    /***
     * 时间段id
     */
    @NotBlank(message = "时间段id不能为空")
    private Integer parkTimeConfigId;

}