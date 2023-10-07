package com.redxun.monitor.core.vo;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * <p>
 * 编辑分组vo
 * </p>
 *
 * @author zhuhaoran
 * @date 2023/8/10
 */
@Data
public class LogicalGroupVO implements Serializable {

    private String logicalGroupingId;

    private String logicalGroupingName;

    private String parentId;

    private List<LogicalObjectVO> logicalObjectVOList;

}