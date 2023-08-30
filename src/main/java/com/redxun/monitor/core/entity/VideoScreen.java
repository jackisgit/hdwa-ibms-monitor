
package com.redxun.monitor.core.entity;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.annotation.JSONField;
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
import java.time.LocalDateTime;
import java.util.Date;

/**
 * <pre>
 *
 * 描述：W_video_screen实体类定义
 * 表:W_video_screen
 * 作者：liurs
 * 邮箱:
 * 日期:2023-08-10 09:11:13
 * 版权：万达
 * </pre>
 */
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
    @TableField(value = "MODE_")
    private String mode;
    /***
     * 开始时间（用于大屏控制)
     */
    @TableField(value = "START_TIME_")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private Date startTime;
    /***
     * 轮询状态（用于大屏控制)
     */
    @TableField(value = "STATUS_")
    private Integer status;

    @Override
    public String getPkId() {
        return id;
    }

    @Override
    public void setPkId(String pkId) {
        this.id=pkId;
    }

}



