package com.redxun.monitor.core.mapper;

import com.redxun.monitor.core.dto.LogicalGroupingDTO;
import com.redxun.monitor.core.entity.LogicalGrouping;
import org.apache.ibatis.annotations.Mapper;
import com.redxun.common.base.db.BaseDao;
import org.apache.ibatis.annotations.Param;

import java.util.Collection;
import java.util.List;

/**
* 自定义对象类下的对象组数据库访问层
*/
@Mapper
public interface LogicalGroupingMapper extends BaseDao<LogicalGrouping> {

    List<LogicalGroupingDTO> queryLogicalGroupVOList(@Param("logicalGroupingIds") Collection<String> logicalGroupingIds);

}
