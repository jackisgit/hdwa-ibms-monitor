package com.redxun.monitor.core.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalTime;

/**
 * 当班人员信息DTO
 *
 * @author liurs
 * @since 2023-0-20
 */
@Data
@ApiModel(value = "当班人员信息DTO")
public class DutyPersonnelDTO implements Serializable {

    @ApiModelProperty(value = "万信账号")
    private String username;

    @ApiModelProperty(value = "职位")
    private String jobName;

    @ApiModelProperty(value = "姓名")
    private String employeeName;

    @ApiModelProperty(value = "电话")
    private String mobile;

    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @JsonFormat(shape = JsonFormat.Shape.STRING)
    @ApiModelProperty(value = "班次日期")
    private LocalDate scheduleDate;

    @ApiModelProperty(value = "班次名称")
    private String shiftName;

    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @JsonFormat(shape = JsonFormat.Shape.STRING)
    @ApiModelProperty(value = "班次开始时间")
    private LocalTime startTime;

    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @JsonFormat(shape = JsonFormat.Shape.STRING)
    @ApiModelProperty(value = "班次结束时间")
    private LocalTime endTime;

}