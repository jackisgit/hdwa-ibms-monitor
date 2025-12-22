

package com.redxun.monitor.core.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.redxun.common.base.entity.BaseExtEntity;
import com.redxun.monitor.core.dto.SpreadsheetObjectDTO;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.util.List;

/**
 * <pre>
 *
 * 描述：合规报表-报表信息实体类定义
 * 表：w_spreadsheet_info
 * 作者：hejunbao
 * 日期:2025-12-17 15:17:39
 * 版权：惠达万安
 * </pre>
 */
@Setter
@Getter
@Accessors(chain = true)
@TableName(value = "w_spreadsheet_info", autoResultMap = true)
public class SpreadsheetInfo extends BaseExtEntity<java.lang.String> {

    @JsonCreator
    public SpreadsheetInfo() {
    }

    /**
     * 主键ID
     */
    @TableId(value = "ID_", type = IdType.AUTO)
    private String id;

    /**
     * 报表名称
     */
    @TableField(value = "NAME_")
    private String name;

    /**
     * 项目id
     */
    @TableField(value = "PROJECT_ID_")
    private String projectId;

    /**
     * 分组id
     */
    @TableField(value = "GROUP_ID_")
    private String groupId;

    /**
     * 报表类型 1:IOT
     */
    @TableField(value = "TYPE_")
    private Integer type;

    /**
     * 查询时间类型 1:15分钟,2:小时,3:日,4:月,5:年
     */
    @TableField(value = "QUERY_TYPE_")
    private Integer queryType;

    /**
     * 查询时间间隔 时间类型为小时
     */
    @TableField(value = "TIME_INTERVAL_")
    private Integer timeInterval;

    /**
     * 查询开始时间yyyyMMddHHmmss/yyyyMMdd/yyyyMM/yyyy
     */
    @TableField(value = "QUERY_TIME_START_")
    private String queryTimeStart;

    /**
     * 查询结束时间yyyyMMddHHmmss/yyyyMMdd/yyyyMM/yyyy
     */
    @TableField(value = "QUERY_TIME_END_")
    private String queryTimeEnd;

    /**
     * 模版类型 1:时间为列,2:对象信息点为列,3:信息点为列
     */
    @TableField(value = "TEMPLATE_TYPE_")
    private Integer templateType;

    /**
     * 查询参数
     */
    @TableField(value = "QUERY_PARAMS_", typeHandler = JacksonTypeHandler.class)
    private List<SpreadsheetObjectDTO> queryParams;

    /**
     * 排序号
     */
    @TableField(value = "SORT_")
    private Integer sort;

    /**
     * 有效状态
     */
    @TableField(value = "VALID_")
    private Short valid;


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



