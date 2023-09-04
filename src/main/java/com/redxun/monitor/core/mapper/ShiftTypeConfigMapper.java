package com.redxun.monitor.core.mapper;

import com.redxun.monitor.core.entity.ShiftTypeConfig;
import org.apache.ibatis.annotations.Mapper;
import com.redxun.common.base.db.BaseDao;

/**
* 交接班表数据库访问层
*/
@Mapper
public interface ShiftTypeConfigMapper extends BaseDao<ShiftTypeConfig> {

}
