package com.redxun.monitor.core.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.io.Serializable;
import java.util.List;


/**
 * @description: 查询报表对象历史数据
 * @return:
 * @author LiuRS
 * @date: 2023/08/30 15:25
 */
@Data
@ApiModel(value = "查询环境品质平均历史曲线")
@NoArgsConstructor
public class QueryReportHistoryCurveAvgDto implements Serializable {

    @ApiModelProperty(value = "项目id", position = 2, required = true)
    private String projectId;

    @ApiModelProperty(value = "属性标识", position = 3, required = true)
    private String property;

    @ApiModelProperty(value = "设备类型", position = 4, required = true)
    private String classCode;

    @ApiModelProperty(value = "楼层ids", position = 5, required = true)
    private List<String> floorObject;

}
