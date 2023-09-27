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

    /***
     * 万信账号
     */
    private String username;

    /***
     * 职位
     */
    private String jobName;

    /***
     * 姓名
     */
    private String employeeName;

    /***
     * 电话
     */
    private String mobile;

    /***
     * 班次日期
     */
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @JsonFormat(shape = JsonFormat.Shape.STRING)
    private LocalDate scheduleDate;

    /***
     * 班次名称
     */
    private String shiftName;

    /***
     * 班次开始时间
     */
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @JsonFormat(shape = JsonFormat.Shape.STRING)
    private LocalTime startTime;

    /***
     * 班次结束时间
     */
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @JsonFormat(shape = JsonFormat.Shape.STRING)
    private LocalTime endTime;

}