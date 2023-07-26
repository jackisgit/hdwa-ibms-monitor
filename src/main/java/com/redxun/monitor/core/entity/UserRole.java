
/**
 * <pre>
 *
 * 描述：w_user_role实体类定义
 * 表:w_user_role
 * 作者：liurs
 * 邮箱: 
 * 日期:2023-07-26 11:13:49
 * 版权：万达
 * </pre>
 */
package com.redxun.monitor.core.entity;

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
@TableName(value = "w_user_role")
public class UserRole  extends BaseExtEntity<java.lang.String> {

    @JsonCreator
    public UserRole() {
    }

    //主键
    @TableId(value = "ID_",type = IdType.INPUT)
	private String id;

    //万达的人员id
    @TableField(value = "USER_ID_")
    private String userId;
    //角色id
    @TableField(value = "ROLE_ID_")
    private String roleId;
    //项目id
    @TableField(value = "PROJECT_ID_")
    private String projectId;
    //GROUP_CODE_
    @TableField(value = "GROUP_CODE_")
    private String groupCode;
    //公司ID
    @TableField(value = "COMPANY_ID_")
    private String companyId;



    @Override
    public String getPkId() {
        return id;
    }

    @Override
    public void setPkId(String pkId) {
        this.id=pkId;
    }


    /**
    生成子表属性的Array List
    */

}



