package com.redxun.monitor.core.model;

import lombok.Getter;
import lombok.Setter;

import java.util.Date;

/**
 * 系统图
 * @author liurs
 */
@Setter
@Getter
public class StaticFileModel {

    private String id;
    /**
     * 名称
     */
    private String projectId;
    /**
     * 系统类型
     */
    private String systemType;
    /**
     * 子系统地址
     */
    private String subSystemName;
    /**
     * 图片路径
     */
    private String imagePath;
    /**
     * 参数
     */
    private String encryptionParams;

    /**
     * 别名
     */
    private String aliasName;

    /**
     * 排序字段
     */
    private Integer sort;

    /**
     * 创建时间
     */
    private Date createTime;
    /**
     * 更新人
     */
    private String updateUser;
    /**
     * 更新时间
     */
    private Date updateTime;
    /**
     * 备注
     */
    private String remark;

}
