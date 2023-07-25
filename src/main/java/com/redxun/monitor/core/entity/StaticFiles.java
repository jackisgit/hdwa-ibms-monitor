
/**
 * <pre>
 *
 * 描述：系统图维护实体类定义
 * 表:w_static_files
 * 作者：liurs
 * 邮箱: 
 * 日期:2023-07-24 16:14:12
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

@Setter
@Getter
@Accessors(chain = true)
@TableName(value = "w_static_files")
public class StaticFiles  extends BaseExtEntity<java.lang.String> {

    @JsonCreator
    public StaticFiles() {
    }

    /***
     * 设备id
     */
    @TableId(value = "id",type = IdType.INPUT)
	private String id;

    /***
     * 别名
     */
    @TableField(value = "ALIAS_NAME_")
    private String aliasName;

//    /***
//     * 公司ID
//     */
//    @TableField(value = "COMPANY_ID_")
//    private String companyId;
    /***
     * 加密系统图配置参数json
     */
    @TableField(value = "ENCRYPTION_PARAMS_")
    private String encryptionParams;

    /***
     * 图片路径
     */
    @TableField(value = "IMAGE_PATH_")
    private String imagePath;

    /***
     * 父ID
     */
    @TableField(value = "PARENT_ID_")
    private String parentId;

    /***
     * 项目id
     */
    @TableField(value = "PROJECT_ID_")
    private String projectId;

    /***
     * 排序
     */
    @TableField(value = "SORT_")
    private Integer sort;

    /***
     * 子系统地址
     */
    @TableField(value = "SUB_SYSTEM_NAME_")
    private String subSystemName;

    /***
     * 系统类型
     */
    @TableField(value = "SYSTEM_TYPE_")
    private String systemType;

    @Override
    public String getPkId() {
        return id;
    }

    @Override
    public void setPkId(String pkId) {
        this.id=pkId;
    }

}



