package com.redxun.monitor.core.dto;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

import com.alibaba.fastjson.JSONObject;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


/**
 * @author huangxiang
 * @version 1.0
 * @description: 逻辑编组dto
 * @date 2023/8/7 15:06
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "逻辑编组dto")
public class LogicalGroupingDTO implements Serializable {
    /**
     * 主键id
     */
    private String logicalGroupingId;

    /**
     * 集团编码
     */
    private String groupCode;

    /**
     * 项目Id
     */
    private String projectId;

    /**
     * 父编组id,默认为"0"，0代表顶层
     */
    private String parentId;

    /**
     * 场景
     */
    private String ibmsSceneCode;

    /**
     * 中控对象类code
     */
    private String ibmsClassCode;

    /**
     * 编组名称
     */
    private String logicalGroupingName;

    /**
     * 描述
     */
    private String remark;

    /**
     * 一级代码
     */
    private String firstCode;

    /**
     * 二级代码
     */
    private String secondCode;

    /**
     * 展示顺序
     */
    private Integer sequence;
    /**
     * 对象数量
     */
    private Integer objNum;

    /**
     * 创建时间:时间格式为yyyyMMddHHmmss
     */
    private Date createTime;

    /**
     * 更新时间:时间格式为yyyyMMddHHmmss
     */
    private Date updateTime;

    /**
     * 有效状态(1-有效；0-无效)
     */
    private Integer valid;

    /**
     * 编组扩展字段
     */
    private JSONObject groupExtra;

    /**
     * 楼层id
     */
    private String floorId;

    /**
     * 楼层名称
     */
    private String floorName;

    /**
     * 电井id
     */
    private String electricWellId;

    /**
     * 楼层序列号
     */
    private Integer floorSequenceId;

    /**
     * 子节点
     */
    private List<LogicalGroupingDTO> children;

    private List<JSONObject> logicalObjects;
    /**
     * 添加的对象列表
     */
    private transient List<String> add;

    private transient Boolean recursive = false;

    /**
     * 页码
     */
    private  Integer page = 1;

    /**
     * 页大小
     */
    private  Integer size = 1000000;

    /**
     * 筛选
     */
    private String keyWord;

    /**
     * "关键字"
     */
    private boolean containsNotGrouping = false;

    /**
     * 主键id
     */
    private List<String> logicalGroupingIds;


    /**
     * 照明回路的objId
     */
    private List<String> delete;

    /**
     * 照明的一级编组下的二级编组
     */
    private Integer secondLogicNum;

    /** 此一级编组对应的所有模式 */
    private List<JSONObject> models;

    /**
     * 图片路径
     */
    private String imgPath;

    /**
     * 用户id
     */
    private String userId;

    /**
     * 场景名称
     */
    private String ibmsSceneName;

    /**
     * 设备类型名称
     */
    private String ibmsClassName;


    /**
     * 电井ID
     */
    private String spaceId;


    @Override
    public String toString() {
        return JSONObject.toJSONString(this);
    }
}