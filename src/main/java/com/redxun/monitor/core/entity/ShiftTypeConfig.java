package com.redxun.monitor.core.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.redxun.common.base.entity.BaseExtEntity;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import org.springframework.format.annotation.DateTimeFormat;

@Setter
@Getter
@Accessors(chain = true)
@TableName(value = "w_shift_type_config")
public class ShiftTypeConfig  extends BaseExtEntity<java.lang.String> {

    @JsonCreator
    public ShiftTypeConfig() {
    }

    /***
     * 交接班班次
     */
    @TableId(value = "SHIFT_TYPE_",type = IdType.ASSIGN_ID)
	private String shiftType;

    /***
     * 交接班班次名称
     */
    @TableField(value = "SHIFT_NAME_")
    private String shiftName;

    /***
     * 项目id
     */
    @TableField(value = "PROJECT_ID_")
    private String projectId;

    /***
     * 顺序
     */
    @TableField(value = "SEQUENCE_")
    private Integer sequence;

    /***
     * 有效状态
     */
    @TableField(value = "VALID_")
    private Integer valid;

    /***
     * 开始时间
     */
    @ApiModelProperty(value = "排班开始时间")
    @TableField(value = "START_TIME_")
    @JsonFormat(timezone = "GMT+8", pattern = "yyyyMMddHHmmss")
    private java.util.Date startTime;

    /***
     * 结束时间
     */
    @ApiModelProperty(value = "排班结束时间")
    @TableField(value = "END_TIME_")
    @JsonFormat(timezone = "GMT+8", pattern = "yyyyMMddHHmmss")
    private java.util.Date endTime;

    @Override
    public String getPkId() {
        return shiftType;
    }

    @Override
    public void setPkId(String pkId) {
        this.shiftType=pkId;
    }

}



