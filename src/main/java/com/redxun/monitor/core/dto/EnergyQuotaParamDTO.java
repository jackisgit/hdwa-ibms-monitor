package com.redxun.monitor.core.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;
import java.io.Serializable;
import java.time.LocalDate;

/**
 * @description: 能源定额
 * @author liurs
 * @date: 2023/08/31 10:53
 */
@Data
@ApiModel(value = "能源定额请求实体")
public class EnergyQuotaParamDTO implements Serializable {

    @ApiModelProperty(value = "项目id")
    private String projectId;

    @ApiModelProperty(value = "定额时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate quotaTime;

}