package com.redxun.monitor.core.model;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @description: 设备类型信息参数
 * @author LiuRS
 * @date: 2023/8/8 10:53
 */
@Data
public class ClassInfoModel implements Serializable {


    /***
     * id
     */
    private String id;

    /***
     * 编码
     */
    private String code;

    /***
     * 对象类型：equipment、building、floor、system
     */
    private String objType;

    /***
     * 类型名称
     */
    private String name;

    /***
     *
     */
    private String aliasCode;

    /***
     *
     */
    private String aliasName;

    /***
     *
     */
    private String type;

    /***
     *
     */
    private String groupCode;

    /***
     *
     */
    private String projectId;

    /***
     *
     */
    private String majorCode;

    /***
     *
     */
    private String systemCode;

    /***
     *
     */
    private String parentCode;

}
