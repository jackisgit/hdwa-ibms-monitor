package com.redxun.monitor.core.dto;

import lombok.Getter;
import lombok.Setter;

/**
 * @description: 大屏控制dto
 * @author LiuRS
 * @date 2023/8/24 15:58
 */
@Setter
@Getter
public class VideoScreenDTO  {

    /***
     * 预案布局 0 1 2 3 4 5 6
     * 【用于大屏切换】
     */
	private String reservePlanId;

    /***
     * 1、预案切换
     * 2、画面选择（摄像头）
     * 【用于大屏切换】
     */
    private Integer code;

    /***
     * 窗口编号
     * 【用于画面选择】
     */
    private String windowNum;

    /***
     * 设备ID
     * 【用于画面选择】
     */
    private String objectId;

    /***
     * 项目id
     */
    private String projectId;

    /***
     * 用户id
     */
    private String userId;
}



