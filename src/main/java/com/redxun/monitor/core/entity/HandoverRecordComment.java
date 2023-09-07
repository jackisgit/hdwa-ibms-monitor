package com.redxun.monitor.core.entity;

import lombok.Getter;
import lombok.Setter;
import java.io.Serializable;

@Setter
@Getter
public class HandoverRecordComment implements Serializable {


    private static final long serialVersionUID = -127056832045490614L;

    /***
     * 批注ID
     */
    String commentId;
    /***
     * 批注详情
     */
    String commentDetail;
    /***
     * 批注人
     */
    String personId;
    /***
     * 批注人名称
     */
    String personName;
    /***
     * 批注人时间
     */
    String commentTime;

}



