package com.redxun.monitor.core.dto;

import com.alibaba.fastjson.JSONObject;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class GroupControlDto {

    /**
     * 项目ID
     */
    @ApiModelProperty(value="项目ID")
    private String projectId;

    /**
     * 对象ID
     */
    @ApiModelProperty(value="编组ID")
    private String ObjectId;

    /**
     * 系统
     */
    @ApiModelProperty(value="系统")
    private String ibmsSceneCode;

    /**
     * 类型
     */
    @ApiModelProperty(value="类型")
    private String ibmsClassCode;

    /**
     * 属性-值
     */
    @ApiModelProperty(value="类型")
    private JSONObject jsonObject;
}
