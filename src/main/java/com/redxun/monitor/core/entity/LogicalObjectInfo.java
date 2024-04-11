package com.redxun.monitor.core.entity;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.redxun.common.base.entity.BaseExtEntity;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;


@Setter
@Getter
@Accessors(chain = true)
@TableName(value = "W_logical_objectInfo")
public class LogicalObjectInfo  extends BaseExtEntity<java.lang.String> {

    @JsonCreator
    public LogicalObjectInfo() {
    }

    /***
     * 主键id
     */
    @TableId(value = "id_",type = IdType.ASSIGN_ID)
	private String id;

    /***
     * 集团编码
     */
    @TableField(value = "GROUP_CODE_")
    private String groupCode;

    /***
     * 项目Id
     */
    @TableField(value = "PROJECT_ID_")
    private String projectId;

    /***
     * 分组id
     */
    @TableField(value = "LOGICAL_GROUPING_ID_")
    private String logicalGroupingId;

    /***
     * 对象id
     */
    @TableField(value = "OBJ_ID_")
    private String objId;

    /***
     * 对象类型（building、equipment、component、floor、shaft、space、system）
     */
    @TableField(value = "OBJ_TYPE_")
    private String objType;

    /***
     * 对象名称
     */
    @TableField(value = "OBJ_NAME_")
    private String objName;

    /***
     * 扩展字段
     */
    @TableField(value = "GROUP_EXTRA_", typeHandler = JacksonTypeHandler.class)
    private JSONObject groupExtra;

    /***
     * 楼层id
     */
    @TableField(value = "FLOOR_ID_")
    private String floorId;

    /***
     * 楼层名称
     */
    @TableField(value = "FLOOR_NAME_")
    private String floorName;

    /***
     * 楼层序列号
     */
    @TableField(value = "FLOOR_SEQUENCE_ID_")
    private String floorSequenceId;

    /**
     * 电井id
     */
    @TableField(value = "ELECTRIC_WELL_ID_")
    private String electricWellId;

    /***
     * 空间id
     */
    @TableField(value = "SPACE_ID_")
    private String spaceId;

    /***
     * 空间名称
     */
    @TableField(value = "SPACE_NAME_")
    private String spaceName;

    /***
     * 建筑id
     */
    @TableField(value = "BUILD_ID_")
    private String buildId;

    /***
     * 建筑名称
     */
    @TableField(value = "BUILD_NAME_")
    private String buildName;

    /***
     * 有效状态(1-有效；0-无效)
     */
    @TableField(value = "VALID_")
    private Short valid;

    /***
     * 对象名称
     */
    @TableField(value = "LOCAL_ID_")
    private String localId;

    @Override
    public String getPkId() {
        return id;
    }

    @Override
    public void setPkId(String pkId) {
        this.id=pkId;
    }
}



