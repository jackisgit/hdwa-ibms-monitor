package com.redxun.monitor.core.dto;

import lombok.Data;

import java.util.List;

/**
 * 模版分析数据dto
 */
@Data
public class TemplateAnalyseDataDTO {
    private String templateId;
    private String projectId;
    private String startTime;
    private String endTime;
    /**
     * 时间类型 1:日 2:月 3:年
     */
    private Integer dateType;
    /**
     * 分精度 5m,15m,1h
     */
    private String precision;
    private List<TemplateObjectDTO> objectList;
    private List<TemplatePointDTO> pointList;
}
