package com.redxun.monitor.core.entity;

import com.alibaba.fastjson.JSONArray;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.redxun.common.base.entity.BaseExtEntity;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import org.springframework.format.annotation.DateTimeFormat;
import java.io.Serializable;
import java.time.LocalTime;
import java.util.Date;

@Setter
@Getter
@Accessors(chain = true)
@TableName(value = "W_video_screen",autoResultMap = true)
public class VideoScreen  extends BaseExtEntity<java.lang.String> implements Serializable {

    private static final long serialVersionUID = 1L;

    @JsonCreator
    public VideoScreen() {
    }

    /***
     *  主键
     */
    @TableId(value = "ID_",type = IdType.ASSIGN_ID)
    private String id;

    /***
     * 项目ID
     */
    @TableField(value = "PROJECT_ID_")
    private String projectId;
    /***
     * 类型（轮巡、固定、大屏控制）
     */
    @TableField(value = "TYPE_")
    private String type;
    /***
     *
     */
    @TableField(value = "CODE_")
    private String code;
    /***
     * 名称
     */
    @TableField(value = "NAME_")
    private String name;
    /***
     * 大屏监视器
     */
    @TableField(value = "MONITOR_DATA_", typeHandler = JacksonTypeHandler.class)
    private JSONArray monitorData;
    /***
     *
     */
    @TableField(value = "VALID_")
    private String valid;
    /***
     * 布局
     */
    @TableField(value = "LAYOUT_")
    private String layout;
    /***
     * 模式 0单次 1循环（用于大屏控制）
     */
    @TableField(value = "MODEL_")
    private String model;
    /***
     * 开始时间（用于大屏控制)
     */
    @TableField(value = "START_TIME_")
    @DateTimeFormat(pattern = "HH:mm:ss")
    @JsonFormat(timezone = "GMT+8", pattern = "HH:mm:ss")
    private LocalTime startTime;
    /***
     * 轮询状态（用于大屏控制)
     */
    @TableField(value = "STATUS_")
    private Integer status;

    /***
     * 定时轮询0 1开始轮询1
     */
    @TableField(exist = false)
    private String mode;

    @Override
    public String getPkId() {
        return id;
    }

    @Override
    public void setPkId(String pkId) {
        this.id=pkId;
    }

}



