package com.redxun.monitor.core.dto;

import com.alibaba.fastjson.JSONObject;
import com.hdwa.core.dto.logicalGrouping.LogicalObjectRelationDTO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;
import java.util.List;

/**
 * @author Administrator
 * @version 1.0
 * @description: TODO
 * @date 2023/7/26 8:50
 */
@Data
public class LogicalObjectInfoDTO {
    @ApiModelProperty("主键id")
    private String id;
    @ApiModelProperty("项目Id")
    private String projectId;
    @ApiModelProperty("集团编码")
    private String groupCode;
    @ApiModelProperty("对象id")
    private String objId;
    @ApiModelProperty("分组id")
    private String logicalGroupingId;
    @ApiModelProperty("对象名称")
    private String objName;
    @ApiModelProperty("对象类型（building、equipment、component、floor、shaft、space、system）")
    private String objType;
    @ApiModelProperty("更新时间:时间格式为yyyyMMddHHmmss")
    private Date updateTime;
    @ApiModelProperty("创建时间:时间格式为yyyyMMddHHmmss")
    private Date createTime;
    @ApiModelProperty("对象本地id")
    private String localId;
    @ApiModelProperty("扩展字段")
    private JSONObject groupExtra;
    @ApiModelProperty("楼层名称")
    private String floorName;
    @ApiModelProperty("楼层id")
    private String floorId;
    @ApiModelProperty("空间id")
    private String spaceId;
    @ApiModelProperty("空间名称")
    private String spaceName;
    @ApiModelProperty("楼层序列号")
    private Integer floorSequenceId;
    @ApiModelProperty("建筑id")
    private String buildId;
    @ApiModelProperty("有效状态(1-有效；0-无效)")
    private transient int valid;
    @ApiModelProperty("建筑名称")
    private String buildName;
    @ApiModelProperty("删除的对象列表")
    private transient List<String> delete;
    @ApiModelProperty("添加的对象列表")
    private transient List<String> add;
    @ApiModelProperty("更新的对象列表")
    private transient List<LogicalObjectRelationDTO> updateBatch;
    @ApiModelProperty("更新的对象列表")
    private transient List<String> update;
    @ApiModelProperty("页码")
    private transient Integer page = 1;
    @ApiModelProperty("编组id集合")
    private List<String> logicalGroupingIds;
    @ApiModelProperty("页大小")
    private transient Integer size = 1000;
    @ApiModelProperty("所属模块名称")
    private String belongModularName;
    @ApiModelProperty("关键字")
    private String keyWord;
    @ApiModelProperty("所属模块名称")
    private String location;
    @ApiModelProperty("所属模块名称")
    private String belongPowerBoxName;
    @ApiModelProperty("对象id集合")
    private List<String> objIds;
}
