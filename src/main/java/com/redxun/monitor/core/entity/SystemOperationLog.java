package com.redxun.monitor.core.entity;

import lombok.Data;
import lombok.experimental.Accessors;
import org.springframework.data.annotation.Id;
import org.springframework.data.elasticsearch.annotations.DateFormat;
import org.springframework.data.elasticsearch.annotations.Document;
import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * @author szj
 * @createTime 2023/9/7
 * @description
 */

@Data
@Accessors(chain = true)
@Document(indexName = "ibms_operator_log", createIndex = false)
public class SystemOperationLog implements Serializable {

    private static final long serialVersionUID = -375082677003939773L;

    @Id
    private String id;

    /**
     * 时间时间，自动生成
     */
    @Field(type = FieldType.Date, pattern = "yyyy-MM-dd HH:mm:ss" ,format = DateFormat.custom)
    private String createTime = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss").format(LocalDateTime.now());

    /**
     * 日志类型，user-用户日志，sys-系统日志
     */
    @Field(type = FieldType.Keyword)
    private String logSource;

    /**
     * 集团code
     */
    @Field(type = FieldType.Keyword)
    private String groupCode;

    /**
     * 项目id
     */
    @Field(type = FieldType.Keyword)
    private String projectId;

    /**
     * 类型
     */
    @Field(type = FieldType.Keyword)
    private String systemType;

    /**
     * 用户id，logType为user时需要
     */
    @Field(type = FieldType.Keyword)
    private String userId;

    /**
     * 用户名，logType为user时需要
     */
    @Field(type = FieldType.Text)
    private String userName;

    /**
     * 角色名，logType为user时需要
     */
    @Field(type = FieldType.Keyword)
    private String roleName;

    /**
     * 日志详情
     */
    @Field(type = FieldType.Text)
    private String details;

    /**
     * 系统,产品模块，logType为sys时需要
     */
    @Field(type = FieldType.Keyword)
    private String module;

    /**
     * ibms产品模块编码
     */
    @Field(type = FieldType.Keyword)
    private String ibmsSceneCode;

    /**
     * ibms产品模块名称
     */
    @Field(type = FieldType.Keyword)
    private String ibmsSceneName;

    /**
     * ibms设备类型，logType为sys时需要
     */
    @Field(type = FieldType.Keyword)
    private String ibmsClassCode;
    /**
     * ibms设备类型名称，logType为sys时需要
     */
    @Field(type = FieldType.Text)
    private String ibmsClassName;

    /**
     * 对象编码
     */
    @Field(type = FieldType.Keyword)
    private String classCode;

    /**
     * ibms设备名称，logType为sys时需要
     */
    @Field(type = FieldType.Text)
    private String deviceName;

    /**
     * 设备编码，logType为sys时需要
     */
    @Field(type = FieldType.Keyword)
    private String deviceCode;

    /**
     * 空间id，logType为sys时需要
     */
    @Field(type = FieldType.Keyword)
    private String spaceId;

    /**
     * 楼层，logType为sys时需要
     */
    @Field(type = FieldType.Keyword)
    private String floor;

    /**
     * IP地址，logType为sys时需要
     */
    @Field(type = FieldType.Keyword)
    private String ipAddress;

    /**
     * 扩展字段，存储其它信息，json格式，如有
     */
    @Field(type = FieldType.Keyword)
    private String extraData;

}
