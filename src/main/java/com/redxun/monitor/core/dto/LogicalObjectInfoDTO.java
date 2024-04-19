package com.redxun.monitor.core.dto;

import com.alibaba.fastjson.JSONObject;
import lombok.Data;
import java.util.Date;
import java.util.List;

/**
 * @author huangxiang
 * @version 1.0
 * @description: 逻辑编组dto
 * @date 2023/8/7 15:06
 */
@Data
public class LogicalObjectInfoDTO {

    /***
     * 主键id
     */
    private String id;

    /***
     * 项目Id
     */
    private String projectId;

    /***
     * 集团编码
     */
    private String groupCode;

    /***
     * 对象id
     */
    private String objId;

    /***
     * 分组id
     */
    private String logicalGroupingId;

    /***
     * 对象名称
     */
    private String objName;

    /***
     * 对象类型（building、equipment、component、floor、shaft、space、system）
     */
    private String objType;

    /***
     * 更新时间:时间格式为yyyyMMddHHmmss
     */
    private Date updateTime;

    /***
     * 创建时间:时间格式为yyyyMMddHHmmss
     */
    private Date createTime;

    /***
     * 对象本地id
     */
    private String localId;

    /***
     * 扩展字段
     */
    private JSONObject groupExtra;

    /***
     * 楼层名称
     */
    private String floorName;

    /***
     * 楼层id
     */
    private String floorId;

    /**
     * 电井id
     */
    private String electricWellId;

    /***
     * 空间id
     */
    private String spaceId;

    /***
     * 空间名称
     */
    private String spaceName;

    /***
     * 楼层序列号
     */
    private Integer floorSequenceId;

    /***
     * 建筑id
     */
    private String buildId;

    /***
     * 有效状态(1-有效；0-无效)
     */
    private transient int valid;

    /***
     * 建筑名称
     */
    private String buildName;

    /***
     * 删除的对象列表
     */
    private transient List<String> delete;

    /***
     * 添加的对象列表
     */
    private transient List<String> add;

    /***
     * 更新的对象列表
     */
    private transient List<String> update;

    /***
     * 页码
     */
    private transient Integer page = 1;

    /***
     * 编组id集合
     */
    private List<String> logicalGroupingIds;

    /***
     * 设备id集合
     */
    private List<String> objectIds;

    /***
     * 页大小
     */
    private transient Integer size = 1000;

    /***
     * 所属模块名称
     */
    private String belongModularName;

    /***
     * 关键字
     */
    private String keyWord;

    /***
     * 所属模块名称
     */
    private String location;

    /***
     * 所属模块名称
     */
    private String belongPowerBoxName;

    /***
     * 场景code
     */
    private String ibmsSceneCode;

    /***
     * 设备类型code
     */
    private String ibmsClassCode;

    /***
     * 场景名称
     */
    private String ibmsSceneName;

    /***
     * 设备类型名称
     */
    private String ibmsClassName;


}