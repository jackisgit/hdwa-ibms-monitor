package com.redxun.monitor.core.dto;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class FloorTreeDTO {
    private String id;
    private String localName;
    private Integer sn;
    private List<SpreadsheetObjectDTO> devices = new ArrayList<>();
}
