package com.redxun.monitor.core.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.util.Date;

/**
 * @program: side-collect-service
 * @description: 额定值
 * @author: liurs
 * @create: 2022-08-26 11:42
 **/
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RatedDataVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    /***
     * 额定能耗
     */
    private Double ratedValue;

    /***
     * 时间
     */
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private Date time;

}

