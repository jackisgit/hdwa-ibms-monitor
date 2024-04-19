package com.redxun.monitor.core.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
= * @description: 楼层数据响应对象
 * @author: liurs
 * @create: 2024-01-22 14:21
 **/
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TemperatureControlDTO {

    private String floorName;

    private Double dataSign;

    private Integer time;

    /***
     * 0:白色 1：黄色 2：红色
     */
    private Integer colour;

    private String location;

    private String floorId;
}
