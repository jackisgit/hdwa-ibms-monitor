package com.redxun.monitor.core.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @description: 结束视频墙轮询
 * @author liurs
 * @date: 2023/08/31 10:53
 */
@Data
@ApiModel(value = "开启/结束视频墙轮询")
@NoArgsConstructor
public class PatrolDTO {


    @ApiModelProperty(value = "播放时间：秒")
    private int period;

    @ApiModelProperty("对象名称")
    private String objectName;

    @ApiModelProperty("对象Id")
    private String id;

    @ApiModelProperty("cameraIndexCode")
    private String cameraIndexCode;

}