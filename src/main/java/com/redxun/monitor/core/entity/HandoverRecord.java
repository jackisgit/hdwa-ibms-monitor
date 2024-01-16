package com.redxun.monitor.core.entity;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.redxun.common.base.entity.BaseExtEntity;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;
import java.util.List;


@Setter
@Getter
@Accessors(chain = true)
@TableName(value = "w_handover_record",autoResultMap = true)
public class HandoverRecord  extends BaseExtEntity<java.lang.String>  {

    @JsonCreator
    public HandoverRecord() {
    }

    /***
     *  交接班记录唯一标识
     */
    @TableId(value = "HANDOVER_SHIFT_ID_",type = IdType.ASSIGN_ID)
    private String handoverShiftId;

    /***
     * 项目ID
     */
    @TableField(value = "PROJECT_ID_")
    private String projectId;

    /***
     * 交班人id
     */
    @TableField(value = "HANDOVER_PERSON_ID_")
    private String handoverPersonId;

    /***
     * 交班人名称
     */
    @TableField(value = "HANDOVER_PERSON_NAME_")
    private String handoverPersonName;

    /***
     * 班次
     */
    @TableField(value = "SHIFT_TYPE_")
    private String shiftType;

    /***
     * 交接岗位id
     */
    @TableField(value = "HANDOVER_POSTION_ID_")
    private String handoverPostionId;

    /***
     * 交接岗位名称
     */
    @TableField(value = "HANDOVER_POSTION_NAME_")
    private String handoverPostionName;

    /***
     * 交班工作内容
     */
    @TableField(value = "HANDOVER_CONTENT_")
    private String handoverContent;

    /***
     * 报警处理交接内容
     */
    @TableField(value = "HANDOVER_ALARM_")
    private String handoverAlarm;

    /***
     * 交班时间:时间格式为yyyyMMddHHmmss
     */
    @DateTimeFormat(pattern = "yyyyMMddHHmmss")
    @JsonFormat(timezone = "GMT+8", pattern = "yyyyMMddHHmmss")
    @TableField(value = "HANDOVER_TIME_")
    private Date handoverTime;

    /***
     * 接班人Id
     */
    @TableField(value = "RECIPIENT_ID_")
    private String recipientId;

    /***
     * 接班人名称
     */
    @TableField(value = "RECIPIENT_NAME_")
    private String recipientName;

    /***
     * 接班时间:时间格式为yyyyMMddHHmmss
     */
    @TableField(value = "RECIPIENT_TIME_")
    private Date recipientTime;

    /***
     * 备注
     */
    @TableField(value = "REMARK_")
    private String remark;

    /***
     * 批注
     */
    @TableField(value = "COMMENTS_", typeHandler = JacksonTypeHandler.class)
    private JSONArray comments;

    /***
     * 交接班状态:0-待接班；1-已接班
     */
    @TableField(value = "HANDOVER_STATE_")
    private String handoverState;

    /***
     * 版本号,从0开始
     */
    @TableField(value = "VERSION_")
    private Short version;

    /***
     * 有效状态
     */
    @TableField(value = "VALID_")
    private String valid;


    @Override
    public String getPkId() {
        return handoverShiftId;
    }

    @Override
    public void setPkId(String pkId) {
        this.handoverShiftId=pkId;
    }

}



