package com.redxun.monitor.core.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.io.Serializable;
import java.util.List;


/**
 * @description: 查询报表对象历史数据
 * @author LiuRS
 * @date: 2023/08/30 15:25
 */
@Data
@ApiModel(value = "查询环境品质平均历史曲线")
@NoArgsConstructor
public class QueryReportHistoryCurveAvgDto implements Serializable {

    @ApiModelProperty(value = "项目id")
    private String projectId;

    @ApiModelProperty(value = "属性标识")
    private String property;

    @ApiModelProperty(value = "设备类型")
    private String classCode;

    @ApiModelProperty(value = "楼层ids")
    private List<String> floorObject;

}
