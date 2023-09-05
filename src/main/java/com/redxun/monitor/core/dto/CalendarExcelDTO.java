package com.redxun.monitor.core.dto;

import cn.afterturn.easypoi.excel.annotation.Excel;
import cn.afterturn.easypoi.excel.annotation.ExcelTarget;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @author Liurs
 * @version 1.0
 * @description: 日历 dto
 * @date 2023/09/04 20:08
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ExcelTarget("calendarExcelDTO")
public class CalendarExcelDTO implements Serializable {

    @Excel(needMerge = true, name = "1号", orderNum = "0", width = 10)
    private String date1;

    @Excel(needMerge = true, name = "2号", orderNum = "1", width = 10)
    private String date2;

    @Excel(needMerge = true, name = "3号", orderNum = "2", width = 10)
    private String date3;

    @Excel(needMerge = true, name = "4号", orderNum = "3", width = 10)
    private String date4;

    @Excel(needMerge = true, name = "5号", orderNum = "4", width = 10)
    private String date5;

    @Excel(needMerge = true, name = "6号", orderNum = "5", width = 10)
    private String date6;

    @Excel(needMerge = true, name = "7号", orderNum = "6", width = 10)
    private String date7;

    @Excel(needMerge = true, name = "8号", orderNum = "7", width = 10)
    private String date8;

    @Excel(needMerge = true, name = "9号", orderNum = "8", width = 10)
    private String date9;

    @Excel(needMerge = true, name = "10号", orderNum = "9", width = 10)
    private String date10;

    @Excel(needMerge = true, name = "11号", orderNum = "10", width = 10)
    private String date11;

    @Excel(needMerge = true, name = "12号", orderNum = "11", width = 10)
    private String date12;

    @Excel(needMerge = true, name = "13号", orderNum = "12", width = 10)
    private String date13;

    @Excel(needMerge = true, name = "14号", orderNum = "13", width = 10)
    private String date14;

    @Excel(needMerge = true, name = "15号", orderNum = "14", width = 10)
    private String date15;

    @Excel(needMerge = true, name = "16号", orderNum = "15", width = 10)
    private String date16;

    @Excel(needMerge = true, name = "17号", orderNum = "16", width = 10)
    private String date17;

    @Excel(needMerge = true, name = "18号", orderNum = "17", width = 10)
    private String date18;

    @Excel(needMerge = true, name = "19号", orderNum = "18", width = 10)
    private String date19;

    @Excel(needMerge = true, name = "20号", orderNum = "19", width = 10)
    private String date20;

    @Excel(needMerge = true, name = "21号", orderNum = "20", width = 10)
    private String date21;

    @Excel(needMerge = true, name = "22号", orderNum = "21", width = 10)
    private String date22;

    @Excel(needMerge = true, name = "23号", orderNum = "22", width = 10)
    private String date23;

    @Excel(needMerge = true, name = "24号", orderNum = "23", width = 10)
    private String date24;

    @Excel(needMerge = true, name = "25号", orderNum = "24", width = 10)
    private String date25;

    @Excel(needMerge = true, name = "26号", orderNum = "25", width = 10)
    private String date26;

    @Excel(needMerge = true, name = "27号", orderNum = "26", width = 10)
    private String date27;

    @Excel(needMerge = true, name = "28号", orderNum = "27", width = 10)
    private String date28;

    @Excel(needMerge = true, name = "29号", orderNum = "28", width = 10)
    private String date29;

    @Excel(needMerge = true, name = "30号", orderNum = "29", width = 10)
    private String date30;

    @Excel(needMerge = true, name = "31号", orderNum = "30", width = 10)
    private String date31;

}