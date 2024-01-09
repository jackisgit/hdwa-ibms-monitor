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

import static com.baomidou.mybatisplus.annotation.FieldStrategy.*;


@Setter
@Getter
@TableName(value = "w_logical_grouping")
public class LogicalGrouping  extends BaseExtEntity<java.lang.String> {

    @JsonCreator
    public LogicalGrouping() {
    }

    //主键id
    @TableId(value = "LOGICAL_GROUPING_ID_",type = IdType.ASSIGN_ID)
	private String logicalGroupingId;

    /***
     * 状态
     */
    @TableField(value = "DELETED_")
    private Short deleted;

    /***
     * 一级代码
     */
    @TableField(value = "FIRST_CODE_")
    private String firstCode;

    /***
     * 楼层id
     */
    @TableField(value = "FLOOR_ID_", updateStrategy = NEVER, insertStrategy =NEVER)
    private String floorId;

    /***
     * 楼层名称
     */
    @TableField(value = "FLOOR_NAME_", updateStrategy = NEVER, insertStrategy =NEVER)
    private String floorName;

    /***
     * 楼层序列号
     */
    @TableField(value = "FLOOR_SEQUENCE_ID_", updateStrategy = NEVER, insertStrategy =NEVER)
    private String floorSequenceId;

    /***
     * 集团编码
     */
    @TableField(value = "GROUP_CODE_")
    private String groupCode;

    /***
     * 编组扩展字段
     */
    @TableField(value = "GROUP_EXTRA_", typeHandler = JacksonTypeHandler.class)
    private JSONObject groupExtra;

    /***
     * 二级编码
     */
    @TableField(value = "IBMS_CLASS_CODE_")
    private String ibmsClassCode;

    /***
     * 一级编码
     */
    @TableField(value = "IBMS_SCENE_CODE_")
    private String ibmsSceneCode;

    /***
     * 图片路径
     */
    @TableField(value = "IMG_PATH_")
    private String imgPath;

    /**
     * 电井id
     */
    @TableField(value = "ELECTRIC_WELL_ID_", updateStrategy = NEVER, insertStrategy =NEVER)
    private String electricWellId;


    /***
     * 编组名称
     */
    @TableField(value = "LOGICAL_GROUPING_NAME_")
    private String logicalGroupingName;

    /***
     * 编组下对象数量
     */
    @TableField(value = "OBJ_NUM_")
    private Integer objNum;

    /***
     * 父ID
     */
    @TableField(value = "PARENT_ID_")
    private String parentId;

    /***
     * 项目Id
     */
    @TableField(value = "PROJECT_ID_")
    private String projectId;

    /***
     * 描述
     */
    @TableField(value = "REMARK_")
    private String remark;

    /***
     * 二级代码
     */
    @TableField(value = "SECOND_CODE_")
    private String secondCode;

    /***
     * 展示顺序
     */
    @TableField(value = "SEQUENCE_")
    private Integer sequence;

    /***
     * 有效状态
     */
    @TableField(value = "VALID_")
    private Short valid;



    @Override
    public String getPkId() {
        return logicalGroupingId;
    }

    @Override
    public void setPkId(String pkId) {
        this.logicalGroupingId=pkId;
    }

}



