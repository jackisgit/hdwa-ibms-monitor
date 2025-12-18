package com.redxun.monitor.core.dto;

import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * 报表点位dto
 */
@Data
public class SpreadsheetPointDTO {
    private String classCode;
    private String code;
    private String dataType;
    private String name;
    private String id;
    private String projectId;
    private String unit;
    private List<DataSourceDTO> dataSource;
}
