package com.redxun.monitor.core.dto;

import lombok.Data;

import java.util.List;

/**
 * 模版点位dto
 */
@Data
public class TemplatePointDTO {
    private String classCode;
    private String code;
    private String dataType;
    private String name;
    private String id;
    private String projectId;
    private String unit;
    private List<DataSourceDTO> dataSource;
}
