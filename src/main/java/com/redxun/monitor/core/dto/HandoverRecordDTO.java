package com.redxun.monitor.core.dto;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.redxun.common.base.entity.BaseExtEntity;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;


@Setter
@Getter
@Accessors(chain = true)
public class HandoverRecordDTO  {

    /***
     *  交接班记录唯一标识
     */
	private String handoverShiftId;

    /***
     * 项目ID
     */
    private String projectId;

    /***
     * 交班人id
     */
    private String handoverPersonId;

    /***
     * 交班人名称
     */
    private String handoverPersonName;

    /***
     * 班次
     */
    private String shiftType;

    /***
     * 交接岗位id
     */
    private String handoverPostionId;

    /***
     * 交接岗位名称
     */
    private String handoverPostionName;

    /***
     * 交班工作内容
     */
    private String handoverContent;

    /***
     * 报警处理交接内容
     */
    private String handoverAlarm;

    /***
     * 交班时间:时间格式为yyyyMMddHHmmss
     */
    @DateTimeFormat(pattern = "yyyyMMddHHmmss")
    @JsonFormat(timezone = "GMT+8", pattern = "yyyyMMddHHmmss")
    private java.util.Date handoverTime;

    /***
     * 接班人Id
     */
    private String recipientId;

    /***
     * 接班人名称
     */
    private String recipientName;

    /***
     * 接班时间:时间格式为yyyyMMddHHmmss
     */
    @DateTimeFormat(pattern = "yyyyMMddHHmmss")
    @JsonFormat(timezone = "GMT+8", pattern = "yyyyMMddHHmmss")
    private java.util.Date recipientTime;

    /***
     * 备注
     */
    private String remark;

    /***
     * 批注
     */
    private JSONArray comments;

    /***
     * 交接班状态:0-待接班；1-已接班
     */
    private String handoverState;

    /***
     * 版本号,从0开始
     */
    private Short version;

    /***
     * 有效状态
     */
    private Short valid;

    /***
     * COMPANY_ID_
     */
    private String companyId;


    private Integer page = 1;


    private Integer size = 10000;

    /***
     * 开始时间
     */
    @DateTimeFormat(pattern = "yyyyMMddHHmmss")
    @JsonFormat(timezone = "GMT+8", pattern = "yyyyMMddHHmmss")
    private Date startTime;

    /***
     * 结束时间
     */
    @DateTimeFormat(pattern = "yyyyMMddHHmmss")
    @JsonFormat(timezone = "GMT+8", pattern = "yyyyMMddHHmmss")
    private Date endTime;


    /**
     * 交接班班次名称
     */
    private String shiftName;

    /***
     * 交接班状态:0-待接班；1-已接班
     */
    private String handoverStateName;

    @ApiModelProperty(value = "批注详情")
    private String commentDetail;

    /***
     * 操作人员ID
     */
    private String personId;
}



