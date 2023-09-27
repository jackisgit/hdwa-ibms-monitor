package com.redxun.monitor.core.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author szj
 * @createTime 2023/9/7
 * @description
 */
@Data
public class SystemOperationLogRequestDTO {

    /**
     * 日志来源
     */
    private String source;

    /**
     * 开始时间(yyyy-MM-DD HH:mm:ss)
     */
    private String beginTime;

    /**
     * 结束时间(yyyy-MM-DD HH:mm:ss)
     */
    private String endTime;

    /**
     * 用户名/详情
     */
    private String details;

    /**
     * 系统/产品模块
     */
    private String systemModule;

    /**
     * 系统
     */
    private String sceneCode;

    /**
     * 设备类
     */
    private String classCode;

    /**
     * 用户id
     */
    private String loginUserId;

    /**
     * 项目id
     */
    private String projectId;

    /**
     * 项目分组
     */
    private String projectGroup;

    @ApiModelProperty(value = "当前页码", position = 100, example = "1")
    private Integer pageIndex;

    @ApiModelProperty(value = "每页显示数量", position = 200, example = "100")
    private Integer pageSize;
}
