package com.redxun.monitor.core.model;

import lombok.Data;

import java.io.Serializable;

/**
 * @author LiuRS
 * @description: 设备列表信息参数
 * @date: 2023/8/1 10:53
 */
@Data
public class EquipListModel implements Serializable {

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
    private String classCode;

    /***
     * 设备万达编码
     */
    private String wdCode;

    /***
     * 设备名称
     */
    private String name;

    /***
     * 设备ID
     */
    private String objectId;

    /***
     *
     */
    private String ibmsClassCode;

    /***
     *
     */
    private String ibmsSceneCode;

    /***
     * 楼层ID
     */
    private String floorId;

    /***
     * 楼层名称
     */
    private String floorName;

    /***
     * 编码
     */
    private String localId;


    /***
     * 楼层排序
     */
    private Integer sort1;


    /***
     * 设备排序
     */
    private Integer sort2;
}
