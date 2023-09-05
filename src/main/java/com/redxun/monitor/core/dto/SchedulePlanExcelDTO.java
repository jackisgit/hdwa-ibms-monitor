package com.redxun.monitor.core.dto;

import cn.afterturn.easypoi.excel.annotation.Excel;
import cn.afterturn.easypoi.excel.annotation.ExcelCollection;
import cn.afterturn.easypoi.excel.annotation.ExcelIgnore;
import cn.afterturn.easypoi.excel.annotation.ExcelTarget;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * @author Liurs
 * @version 1.0
 * @description: 排班表Excel dto
 * @date 2023/09/04 20:06
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ExcelTarget("schedulePlanExcelDTO")
public class SchedulePlanExcelDTO implements Serializable {

    @Excel(needMerge = true, name = "序号")
    private String number;

    @Excel(needMerge = true, name = "万信账号(必填)")
    private String username;

    @Excel(needMerge = true, name = "姓名(必填)")
    private String employeeName;

    @Excel(needMerge = true, name = "职位(必填)")
    private String jobName;

    @ExcelCollection(name = "排班班次(必选)")
    public List<CalendarExcelDTO> calenderList;

    @ExcelIgnore
    private CalendarExcelDTO calendarDTO;

}