package com.redxun.monitor.core.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import java.io.Serializable;
import java.util.List;

@Data
@ApiModel(value = "交接班表")
public class SchedulePlanDTO implements Serializable {

    /***
     * 万信账号
     */
    @ApiModelProperty(value = "万信账号")
    private String username;

    /***
     * 姓名
     */
    @ApiModelProperty(value = "姓名")
    private String employeeName;

    /***
     * 职位
     */
    @ApiModelProperty(value = "职位")
    private String jobName;

    /***
     * 排班计划
     */
    @ApiModelProperty(value = "排班计划")
    private List<EmployeeCalendarDTO> calendarList;

}