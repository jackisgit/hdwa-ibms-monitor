package com.redxun.monitor.core.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.NotBlank;
import java.io.Serializable;
import java.util.List;

/**
 * @description: 冷源热源历史列表回访
 * @author: Liurs
 * @since: 2023/09/20 10:24
 **/
@Data
@ApiModel(value = "冷源热源历史列表回访")
@NoArgsConstructor
public class QueryReportListPlaybackDto implements Serializable {

    @ApiModelProperty(value = "应用id", position = 0, required = true)
    @NotBlank(message = "appId 不允许为空")
    private String appId;

    @ApiModelProperty(value = "集团编码", position = 1, required = true)
    @NotBlank(message = "groupCode 不允许为空")
    private String groupCode;

    @ApiModelProperty(value = "项目id", position = 2, required = true)
    @NotBlank(message = "projectId 不允许为空")
    private String projectId;

    @ApiModelProperty(value = "开始时间", position = 5, required = true)
    @NotBlank(message = "startTime 不允许为空")
    private String startTime;

    @ApiModelProperty(value = "结束时间", position = 6, required = true)
    @NotBlank(message = "endTime 不允许为空")
    private String endTime;

    @ApiModelProperty(value = "对象", position = 7, required = true)
    private List<ReportFormDataDto> listPlaybackDto;

}
