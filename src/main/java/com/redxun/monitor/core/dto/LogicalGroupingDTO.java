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
    @ApiModelProperty(value="主键id")
    private String logicalGroupingId;

    /**
     * 集团编码
     */
    @ApiModelProperty(value="集团编码")
    private String groupCode;

    /**
     * 项目Id
     */
    @ApiModelProperty(value="项目Id")
    private String projectId;

    /**
     * 父编组id,默认为"0"，0代表顶层
     */
    @ApiModelProperty(value="父编组id,默认为'0'，0代表顶层")
    private String parentId;

    /**
     * 场景
     */
    @ApiModelProperty(value="场景")
    private String ibmsSceneCode;

    /**
     * 中控对象类code
     */
    @ApiModelProperty(value="中控对象类code")
    private String ibmsClassCode;

    /**
     * 编组名称
     */
    @ApiModelProperty(value="编组名称")
    private String logicalGroupingName;

    /**
     * 描述
     */
    @ApiModelProperty(value="描述")
    private String remark;

    /**
     * 一级代码
     */
    @ApiModelProperty(value="一级代码")
    private String firstCode;

    /**
     * 二级代码
     */
    @ApiModelProperty(value="二级代码")
    private String secondCode;

    /**
     * 展示顺序
     */
    @ApiModelProperty(value="展示顺序")
    private Integer sequence;
    /**
     * 对象数量
     */
    @ApiModelProperty(value="对象数量")
    private int objNum;

    /**
     * 创建时间:时间格式为yyyyMMddHHmmss
     */
    @ApiModelProperty(value="创建时间:时间格式为yyyyMMddHHmmss")
    private Date createTime;

    /**
     * 更新时间:时间格式为yyyyMMddHHmmss
     */
    @ApiModelProperty(value="更新时间:时间格式为yyyyMMddHHmmss")
    private Date updateTime;

    /**
     * 有效状态(1-有效；0-无效)
     */
    @ApiModelProperty(value="有效状态(1-有效；0-无效)")
    private Integer valid;

    /**
     * 编组扩展字段
     */
    @ApiModelProperty(value="编组扩展字段")
    private JSONObject groupExtra;

    /**
     * 楼层id
     */
    @ApiModelProperty(value="楼层id")
    private String floorId;

    /**
     * 楼层名称
     */
    @ApiModelProperty(value="楼层名称")
    private String floorName;

    /**
     * 楼层序列号
     */
    @ApiModelProperty(value="楼层序列号")
    private Integer floorSequenceId;

    /**
     * 子节点
     */
    @ApiModelProperty(value="子编组")
    private List<LogicalGroupingDTO> children;

    @ApiModelProperty(value="编组对象")
    private List<JSONObject> logicalObjects;
    /**
     * 添加的对象列表
     */
    @ApiModelProperty(value="添加的对象列表")
    private transient List<String> add;

    @ApiModelProperty(value="是否递归查询")
    private transient Boolean recursive = false;
    @ApiModelProperty(value="页码")
    private  Integer page = 1;
    @ApiModelProperty(value="页大小")
    private  Integer size = 1000000;

    @ApiModelProperty(value="关键字")
    private String keyWord;

    @ApiModelProperty(value="关键字")
    private boolean containsNotGrouping = false;
    /**
     * 主键id
     */
    @ApiModelProperty(value="主键id")
    private List<String> logicalGroupingIds;


    /**
     * 照明回路的objId
     */
    @ApiModelProperty(value="对象id")
    private List<String> deleteObjIds;

    /**
     * 照明的一级编组下的二级编组
     */
    @ApiModelProperty(value="照明的一级编组下的二级编组数量")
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
     * 电井ID）
     */
    @ApiModelProperty(value = "电井id")
    private String spaceId;


    @Override
    public String toString() {
        return JSONObject.toJSONString(this);
    }
}