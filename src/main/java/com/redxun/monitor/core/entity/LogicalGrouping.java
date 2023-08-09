
/**
 * <pre>
 *
 * 描述：自定义对象类下的对象组实体类定义
 * 表:w_logical_grouping
 * 作者：liurs
 * 邮箱: 
 * 日期:2023-07-24 10:40:27
 * 版权：万达
 * </pre>
 */
package com.redxun.monitor.core.entity;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.redxun.common.base.entity.BaseExtEntity;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;


@Setter
@Getter
//@Accessors(chain = true)
@TableName(value = "w_logical_grouping")
public class LogicalGrouping  extends BaseExtEntity<java.lang.String> {

    @JsonCreator
    public LogicalGrouping() {
    }

    //主键id
    @TableId(value = "logical_grouping_id_",type = IdType.ASSIGN_ID)
	private String logicalGroupingId;

    //公司ID
//    @TableField(value = "COMPANY_ID_")
//    private String companyId;

    /***
     * 状态
     */
    @TableField(value = "DELETED_")
    private Short deleted;
    //一级代码
    @TableField(value = "first_code_")
    private String firstCode;
    //楼层id
    @TableField(value = "floor_id_")
    private String floorId;
    //楼层名称
    @TableField(value = "floor_name_")
    private String floorName;
    //楼层序列号
    @TableField(value = "floor_sequence_id_")
    private String floorSequenceId;
    //集团编码
    @TableField(value = "group_code_")
    private String groupCode;
    //编组扩展字段
    @TableField(value = "group_extra_")
    private JSONObject groupExtra;
    //二级编码
    @TableField(value = "ibms_class_code_")
    private String ibmsClassCode;
    //一级编码
    @TableField(value = "ibms_scene_code_")
    private String ibmsSceneCode;
    //图片路径
    @TableField(value = "img_path_")
    private String imgPath;
    //编组名称
    @TableField(value = "logical_grouping_name_")
    private String logicalGroupingName;
    //编组下对象数量
    @TableField(value = "obj_num_")
    private int objNum;
    //父ID
    @TableField(value = "PARENT_ID_")
    private String parentId;
    //项目Id
    @TableField(value = "project_id_")
    private String projectId;
    //描述
    @TableField(value = "remark_")
    private String remark;
    //二级代码
    @TableField(value = "second_code_")
    private String secondCode;
    //展示顺序
    @TableField(value = "sequence_")
//    private Short sequence;
    private Integer sequence;
    //有效状态
    @TableField(value = "valid_")
    private Short valid;



    @Override
    public String getPkId() {
        return logicalGroupingId;
    }

    @Override
    public void setPkId(String pkId) {
        this.logicalGroupingId=pkId;
    }


    /**
    生成子表属性的Array List
    */

}



