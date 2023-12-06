package com.redxun.monitor.core.dto.xinke;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author LianYanFei
 * @version 1.0
 * @project zkt-monitor
 * @description 系统运行日志
 * @date 2023/3/14 15:37:11
 */
@Data
@NoArgsConstructor
public class SysLogSendMessage {

    @ApiModelProperty(value = "消息编号")
    private String msgID;

    @ApiModelProperty(value = "发送时间戳")
    private String sendTime;

    @ApiModelProperty(value = "广场代码")
    private String buildingCode;

    @ApiModelProperty(value = "动作时间")
    private String operationTime;

    @ApiModelProperty(value = "消息类型")
    private String msgType = "SYSLOG";

    @ApiModelProperty(value = "文档版本")
    private String version = "v1.0";

    @ApiModelProperty(value = "数据批次号")
    private Integer batchNo;

    @ApiModelProperty(value = "动作时间")
    private String recordTime;

    @ApiModelProperty(value = "子系统代码")
    private String systemCode;

    @ApiModelProperty(value = "设备ID")
    private String deviceUID;

    @ApiModelProperty(value = "设备名称")
    private String deviceCnName;

    @ApiModelProperty(value = "详情")
    private String description;

}