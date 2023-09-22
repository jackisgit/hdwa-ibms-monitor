package com.redxun.monitor.core.mapper;

import com.redxun.common.base.db.BaseDao;
import com.redxun.monitor.core.entity.StaticFiles;
import com.redxun.monitor.core.entity.XjwbwotDat;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
* 系统图维护数据库访问层
*/
@Mapper
public interface StaticFilesMapper extends BaseDao<StaticFiles> {

    List<XjwbwotDat> queryEngineInfo(@Param("projectId") String projectId);
}
