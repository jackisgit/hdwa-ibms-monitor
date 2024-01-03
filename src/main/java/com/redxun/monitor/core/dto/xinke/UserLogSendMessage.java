package com.redxun.monitor.core.dto.xinke;

import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author LianYanFei
 * @version 1.0
 * @project zkt-monitor
 * @description 用户操作日志
 * @date 2023/3/14 15:38:23
 */
@Data
@NoArgsConstructor
public class UserLogSendMessage {

    @ApiModelProperty(value = "消息编号")
    private String msgID;

    @ApiModelProperty(value = "发送时间戳")
    private String sendTime;

    @ApiModelProperty(value = "广场代码")
    private String buildingCode;

    @ApiModelProperty(value = "消息类型")
    private String msgType = "USERLOG";

    @ApiModelProperty(value = "文档版本")
    private String version = "v2.0";

    @ApiModelProperty(value = "数据批次号")
    private Integer batchNo;

    @ApiModelProperty(value = "操作时间")
    private String operationTime;

    @JSONField(name = "CTX")
    @ApiModelProperty(value = "用户账号")
    private String CTX;

    @ApiModelProperty(value = "IP地址")
    private String ipAddress;

    @ApiModelProperty(value = "操作描述")
    private String operationDesc;

    @ApiModelProperty(value = "操作类型")
    private String operationClass;


}