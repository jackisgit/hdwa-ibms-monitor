package com.redxun.monitor.core.dto;

import cn.afterturn.easypoi.excel.annotation.Excel;
import cn.afterturn.easypoi.excel.annotation.ExcelTarget;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;

/**
 * @description: 能源定额
 * @author liurs
 * @date: 2023/08/31 10:53
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ExcelTarget("EnergyQuotaExcelDTO")
public class EnergyQuotaExcelDTO implements Serializable {

    @Excel(needMerge = true, name = "时间", orderNum = "0", width = 8, format = "yyyy-MM-dd")
    private String time;

    @Excel(needMerge = true, name = "实际能耗", orderNum = "1", width = 16)
    private String real;

    @Excel(needMerge = true, name = "计划能耗", orderNum = "2", width = 12)
    private String rated;

}