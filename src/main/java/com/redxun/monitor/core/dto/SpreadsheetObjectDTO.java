package com.redxun.monitor.core.dto;

import lombok.Data;

import java.util.List;

/**
 * 报表对象dto 设备、系统 对应的点位
 */
@Data
public class SpreadsheetObjectDTO {
    private String localName;
    private String ibmsSceneCode;
    private String classCode;
    private String className;
    private String ibmsClassCode;
    private String id;
    private String localId;
    private String projectId;
    private Integer sort2;
    private List<SpreadsheetPointDTO> pointList;
}
