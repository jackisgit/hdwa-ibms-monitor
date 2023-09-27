package com.redxun.monitor.core.dto;

import com.alibaba.fastjson.JSONObject;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class GroupControlDTO {

    /**
     * 项目ID
     */
    private String projectId;

    /**
     * 对象ID
     */
    private String ObjectId;

    /**
     * 系统
     */
    private String ibmsSceneCode;

    /**
     * 类型
     */
    private String ibmsClassCode;

    /**
     * 属性-值
     */
    private JSONObject jsonObject;
}
