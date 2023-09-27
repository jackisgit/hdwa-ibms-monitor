package com.redxun.monitor.core.dto;

import com.redxun.monitor.core.entity.ShiftTypeConfig;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import org.springframework.format.annotation.DateTimeFormat;
import java.util.Date;
import java.util.List;

/**
 * @description: 交接班班次dto
 * @author Liurs
 * @date 2023/09/04 15:58
 */
@Setter
@Getter
@Accessors(chain = true)
public class ShiftTypeConfigDTO {

    /**
     * 有效状态
     */
    private Integer valid;


    /**
     * 排班开始时间
     */
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date startTime;


    /**
     * 排班结束时间
     */
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date endTime;


    /**
     * 排班班次
     */
    private List<ShiftTypeConfig> config;
}



