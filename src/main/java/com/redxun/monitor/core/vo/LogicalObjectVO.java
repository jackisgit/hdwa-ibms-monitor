package com.redxun.monitor.core.vo;

import lombok.Data;

import java.io.Serializable;

/**
 * <p>
 * 逻辑分组对象VO
 * </p>
 *
 * @author zhuhaoran
 * @date 2023/8/10
 */
@Data
public class LogicalObjectVO implements Serializable {

    private String objId;

    private String objName;

    private String localId;

}