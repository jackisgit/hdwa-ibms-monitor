package com.redxun.monitor.core.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.time.LocalDate;

@Data
@ApiModel(value = "员工日历计划")
public class EmployeeCalendarDTO implements Serializable {

    /***
     *  id
     */
    @ApiModelProperty(value = "id")
    private String id;

    /***
     *  排班日期
     */
    @ApiModelProperty(value = "排班日期")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @JsonFormat(shape = JsonFormat.Shape.STRING)
    private LocalDate scheduleDate;

    /***
     *  星期几
     */
    @ApiModelProperty(value = "星期几")
    private Integer weekNo;

    /***
     *  交接班班次id
     */
    @ApiModelProperty(value = "交接班班次id")
    private String shiftType;

    /***
     *  交接班班次名称
     */
    @ApiModelProperty(value = "交接班班次名称")
    private String shiftName;

    public EmployeeCalendarDTO() {
    }

    public EmployeeCalendarDTO(LocalDate scheduleDate, Integer weekNo) {
        this.scheduleDate = scheduleDate;
        this.weekNo = weekNo;
    }

}