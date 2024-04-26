package com.redxun.monitor.core.dto;

import io.swagger.annotations.ApiModel;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.io.Serializable;
import java.util.List;

/**
 * @description: 冷源热源历史列表回访
 * @author: Liurs
 * @date: 2023/09/20 10:24
 **/
@Data
@ApiModel(value = "冷源热源历史列表回访")
@NoArgsConstructor
public class QueryReportListPlaybackDTO implements Serializable {

    /***
     *  应用id
     */
    private String appId;

    /***
     *  集团编码
     */
    private String groupCode;

    /***
     *  项目id
     */
    private String projectId;

    /***
     *  开始时间
     */
    private String startTime;

    /***
     *  结束时间
     */
    private String endTime;


    /***
     *  系统类型
     */
    private String systemCode;

    /***
     *  对象
     */
    private List<ReportFormDataDTO> listPlaybackDto;

}
