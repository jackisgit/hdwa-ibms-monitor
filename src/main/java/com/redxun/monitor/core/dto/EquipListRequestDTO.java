package com.redxun.monitor.core.dto;

import io.swagger.annotations.ApiModel;
import lombok.Data;
import java.io.Serializable;
import java.util.List;

/**
 * @description: 获取设备列表信息参数
 * @author LiuRS
 * @date: 2023/8/1 10:53
 */
@Data
@ApiModel(value = "设备列表信息参数")
public class EquipListRequestDTO implements Serializable {


    /***
     * 集团编码
     */
    private String groupCode;

    /***
     * 项目id
     */
    private String projectId;

    /***
     * 设备类型
     */
    private List<String> classCode;

    /***
     *
     */
    private String ibmsClassCode;

    /***
     *
     */
    private String ibmsSceneCode;
}
