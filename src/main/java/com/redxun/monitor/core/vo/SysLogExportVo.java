package com.redxun.monitor.core.vo;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.ContentFontStyle;
import com.alibaba.excel.annotation.write.style.HeadFontStyle;
import com.alibaba.excel.annotation.write.style.HeadStyle;
import com.alibaba.excel.enums.BooleanEnum;
import com.alibaba.excel.enums.poi.FillPatternTypeEnum;
import lombok.Data;

/**
 * @author szj
 * @createTime 2023/9/7
 * @description
 */

@Data
@HeadStyle(fillPatternType = FillPatternTypeEnum.SOLID_FOREGROUND, fillForegroundColor = 44, wrapped = BooleanEnum.TRUE)
@HeadFontStyle(fontHeightInPoints = 10)
@ContentFontStyle(fontHeightInPoints = 10)
public class SysLogExportVo {

    /**
     * 时间
     */
    @ExcelProperty(value = "创建时间", index = 0)
    @ColumnWidth(20)
    private String createTime;

    /**
     * 日志详情
     */
    @ExcelProperty(value = "详情", index = 5)
    @ColumnWidth(20)
    private String details;

    /**
     * 系统,产品模块，logType为sys时需要
     */
    @ExcelProperty(value = "系统", index = 1)
    @ColumnWidth(20)
    private String systemModule;

    /**
     * ibms设备类型名称，logType为sys时需要
     */
    @ExcelProperty(value = "类型", index = 4)
    @ColumnWidth(20)
    private String className;

    /**
     * 设备名称，logType为sys时需要
     */
    @ExcelProperty(value = "设备名称", index = 2)
    @ColumnWidth(20)
    private String deviceName;

    /**
     * 设备编码，logType为sys时需要
     */
    @ExcelProperty(value = "设备编码", index = 3)
    @ColumnWidth(20)
    private String deviceCode;


}
