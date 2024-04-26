package com.redxun.monitor.core.dto;

import io.swagger.annotations.ApiModel;
import lombok.Data;
import java.io.Serializable;
import java.util.Map;

/**
 * @description: 查询报表数据
 * @return:
 * @author LiuRS
 * @date: 2023/8/1 15:25
 */
@Data
@ApiModel(value = "报表数据dto")
public class ReportFormDataDTO implements Serializable {


    /***
     * 集团编码
     */
    private String groupCode;

    /***
     * 项目id
     */
    private String projectId;

    /***
     * 对象id
     */
    private String objectId;

    /***
     * 开始时间
     */
    private String startTime;

    /***
     * 结束时间
     */
    private String endTime;

    /***
     * 分精度类型，支持 1min、5min、15min、1h、1d
     */
    private String period;

    /***
     * 属性标识
     */
    private String propertyName;

    /***
     * 属性映射关系
     * key: 属性标识
     * value：属性字典
     */
    private Map<String, String> property2Meter;

    /***
     * 设备类型
     */
    private String classCode;

    /***
     * 页码
     */
    private Integer page;


    /***
     * 条数
     */
    private Integer size;

    /***
     * 排序
     */
    private String sort;
}
