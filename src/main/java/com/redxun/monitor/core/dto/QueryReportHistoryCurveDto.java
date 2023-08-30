package com.redxun.monitor.core.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.io.Serializable;

/**
 * @description: 查询报表对象历史数据
 * @return:
 * @author LiuRS
 * @date: 2023/08/30 15:25
 */
@Data
@ApiModel(value = "查询单点平均历史曲线")
@NoArgsConstructor
public class QueryReportHistoryCurveDto  implements Serializable {

    @ApiModelProperty(value = "项目id", position = 2, required = true)
    private String projectId;

    @ApiModelProperty(value = "属性标识", position = 3, required = true)
    private String property;

    @ApiModelProperty(value = "设备id", position = 5, required = true)
    private String objectId;

    @ApiModelProperty(value = "开始时间", position = 6, required = true)
    private Long startTime;

    @ApiModelProperty(value = "结束时间", position = 7, required = true)
    private Long endTime;
}
