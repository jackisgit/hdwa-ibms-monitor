package com.redxun.monitor.core.vo;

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
public class UserLogExportVO {

    /**
     * 时间
     */
    @ExcelProperty(value = "时间", index = 0)
    @ColumnWidth(20)
    private String createTime;


    /**
     * 类型
     */
    @ExcelProperty(value = "类型", index = 5)
    @ColumnWidth(20)
    private String systemType;


    /**
     * 用户名，logType为user时需要
     */
    @ExcelProperty(value = "用户名", index = 1)
    @ColumnWidth(20)
    private String logUserName;

    /**
     * 角色名，logType为user时需要
     */
    @ExcelProperty(value = "角色", index = 2)
    @ColumnWidth(20)
    private String roleName;

    /**
     * 日志详情
     */
    @ExcelProperty(value = "详情", index = 4)
    @ColumnWidth(20)
    private String details;

    /**
     * IP地址，logType为sys时需要
     */
    @ExcelProperty(value = "IP地址", index = 3)
    @ColumnWidth(20)
    private String ipAddress;

}
