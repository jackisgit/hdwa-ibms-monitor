package com.redxun.monitor.core.dto.xinke;

import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModelProperty;
import lombok.Builder;
import lombok.Data;

import java.util.Date;

/**
 * @author LianYanFei
 * @version 1.0
 * @project zkt-monitor
 * @description 信科用户信息发送
 * @date 2023/2/9 14:43:16
 */
@Data
@Builder
public class UserSendMessage {

    @ApiModelProperty(notes = "消息编号 必填")
    private String msgID;

    @ApiModelProperty(notes = "发送时间戳 必填")
    private Date sendTime;

    @ApiModelProperty(notes = "广场代码 必填")
    private String buildingCode;

    @ApiModelProperty(notes = "消息类型 必填")
    private String msgType;

    @ApiModelProperty(notes = "文档版本 必填")
    private String Version;

    @ApiModelProperty(notes = "数据批次号")
    private Integer batchNo;

    @ApiModelProperty(notes = "数据批次号")
    private String operationType;

    @ApiModelProperty(notes = "数据变化时间")
    private String operationTime;

    @JSONField(name = "CTX")
    @ApiModelProperty(notes = "用户CTX")
    private String CTX;

    @JSONField(name = "CnName")
    @ApiModelProperty(notes = "用户的中文名称")
    private String CnName;

    @ApiModelProperty(notes = "给用户分配角色的中文名称")
    private String roleCnName;


}
