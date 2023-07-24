
/**
 * <pre>
 *
 * 描述：字典类型实体类定义
 * 表:w_dict_type
 * 作者：cgd
 * 邮箱:
 * 日期:2023-07-18 16:37:52
 * 版权：万达
 * </pre>
 */
package com.redxun.dict.core.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.redxun.common.base.entity.BaseExtEntity;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.util.ArrayList;
import java.util.List;


@Setter
@Getter
@Accessors(chain = true)
@TableName(value = "w_dict_type")
public class DictType extends BaseExtEntity<java.lang.String> {

    @JsonCreator
    public DictType() {
    }

    //ID_
    @TableId(value = "ID_", type = IdType.INPUT)
    private String id;
    //
//    //公司ID
//    @TableField(value = "COMPANY_ID_")
//    private String companyId;
    //创建用户
    @TableField(value = "CREATE_BY_NAME")
    private String createByName;
    //状态
    @TableField(value = "DELETED_")
    private Short deleted;
    //描述
    @TableField(value = "DESC_")
    private String desc;
    //集团编码
    @TableField(value = "GROUP_CODE_")
    private String groupCode;
    //字典类型名称
    @TableField(value = "NAME_")
    private String name;
    //父ID
    @TableField(value = "PARENT_ID_")
    private String parentId;
    //备注
    @TableField(value = "REMARK_")
    private String remark;
    //字典类型
    @TableField(value = "TYPE_")
    private String type;
    //更新用户
    @TableField(value = "UPDATE_BY_NAME")
    private String updateByName;


    @Override
    public String getPkId() {
        return id;
    }

    @Override
    public void setPkId(String pkId) {
        this.id = pkId;
    }


    /**
     生成子表属性的Array List
     */

}



