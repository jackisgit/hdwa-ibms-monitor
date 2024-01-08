package com.redxun.monitor.core.dto.xinke;

import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * <p>
 * 交接班记录
 * </p>
 *
 * @author liurs
 * @since 2023/12/06
 */
@Data
@NoArgsConstructor
public class DutyRecordSendMessage {

    @ApiModelProperty(value = "消息编号")
    private String msgID;

    @ApiModelProperty(value = "发送时间戳")
    private String sendTime;

    @ApiModelProperty(value = "广场代码")
    private String buildingCode;

    @ApiModelProperty(value = "消息类型")
    private String msgType = "DUTYREC";

    @ApiModelProperty(value = "文档版本")
    private String version = "v2.0";

    @ApiModelProperty(value = "数据批次号")
    private Integer batchNo;

    // 推送信科时更改字段名为class
    @ApiModelProperty(value = "班次")
    private String shiftName;

    @ApiModelProperty(value = "交班时间")
    private String handoverTime;

    @ApiModelProperty(value = "交班人账号")
    private String handoverCTX;

    @ApiModelProperty(value = "接班时间")
    private String takeoverTime;

    @ApiModelProperty(value = "接班人账号")
    private String takeoverCTX;

    @ApiModelProperty(value = "交接内容")
    private String handoverItem;


    @JSONField(serialize = false)
    private String projectId;

}