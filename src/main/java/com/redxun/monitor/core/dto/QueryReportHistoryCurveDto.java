package com.redxun.monitor.core.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.io.Serializable;

/**
 * @description: 查询报表对象历史数据
 * @author LiuRS
 * @date: 2023/08/30 15:25
 */
@Data
@ApiModel(value = "查询单点平均历史曲线")
@NoArgsConstructor
public class QueryReportHistoryCurveDto  implements Serializable {

    @ApiModelProperty(value = "项目id")
    private String projectId;

    @ApiModelProperty(value = "属性标识")
    private String property;

    @ApiModelProperty(value = "设备id")
    private String objectId;

    @ApiModelProperty(value = "开始时间")
    private Long startTime;

    @ApiModelProperty(value = "结束时间")
    private Long endTime;
}
