package com.redxun.monitor.core.dto;

import com.alibaba.fastjson.JSONObject;
import io.swagger.annotations.ApiModel;
import lombok.Data;

import java.io.Serializable;

/**
 * @author Liurs
 * @version 1.0
 * @description: 设备点位信息
 * @date 2023/8/7 15:06
 */
@Data
@ApiModel(value = "设备点位信息")
public class EquipPointDTO implements Serializable {

    /***
     * 信息点编码,同类型下唯一
     */
    private String code;

    /***
     * 信息点名称
     */
    private String name;

    /***
     * 单位
     */
    private String unit;

    /***
     * 数据类型
     */
    private String priority;

    /***
     * 数据格式
     */
    private String formatter;

    /***
     * 数据类型
     */
    private String dataType;

    @Override
    public String toString() {
        return JSONObject.toJSONString(this);
    }
}
