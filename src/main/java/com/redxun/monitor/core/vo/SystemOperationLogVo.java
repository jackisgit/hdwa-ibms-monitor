package com.redxun.monitor.core.vo;

import lombok.Data;

/**
 * @author szj
 * @createTime 2023/9/7
 * @description
 */

@Data
public class SystemOperationLogVo {

    /**
     * 时间
     */
    private String createTime;

    /**
     * 日志类型，user-用户日志，sys-系统日志
     */
    private String source;

    /**
     * 集团code
     */
    private String projectGroup;

    /**
     * 项目id
     */
    private String projectId;

    /**
     * 类型
     */
    private String systemType;

    /**
     * 用户id，logType为user时需要
     */
    private String loginUserId;

    /**
     * 用户名，logType为user时需要
     */
    private String logUserName;

    /**
     * 角色名，logType为user时需要
     */
    private String roleName;

    /**
     * 日志详情
     */
    private String details;

    /**
     * 系统,产品模块，logType为sys时需要
     */
    private String systemModule;

    /**
     * ibms产品模块编码
     */
    private String sceneCode;

    /**
     * ibms产品模块名称
     */
    private String sceneName;

    /**
     * ibms设备类型，logType为sys时需要
     */
    private String classCode;
    /**
     * ibms设备类型名称，logType为sys时需要
     */
    private String className;

    /**
     * 设备名称，logType为sys时需要
     */
    private String deviceName;

    /**
     * 设备编码，logType为sys时需要
     */
    private String deviceCode;

    /**
     * 空间id，logType为sys时需要
     */
    private String spaceId;

    /**
     * 楼层，logType为sys时需要
     */
    private String floor;

    /**
     * IP地址，logType为sys时需要
     */
    private String ipAddress;

}
