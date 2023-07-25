package com.redxun.monitor.core.mapper;

import com.redxun.common.base.db.BaseDao;
import com.redxun.monitor.core.entity.StaticFiles;
import org.apache.ibatis.annotations.Mapper;

/**
* 系统图维护数据库访问层
*/
@Mapper
public interface StaticFilesMapper extends BaseDao<StaticFiles> {

}
