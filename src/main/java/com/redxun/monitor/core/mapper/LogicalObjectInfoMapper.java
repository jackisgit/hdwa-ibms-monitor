package com.redxun.monitor.core.mapper;

import com.redxun.common.base.db.BaseDao;
import com.redxun.monitor.core.entity.LogicalObjectInfo;
import org.apache.ibatis.annotations.Mapper;

/**
* 逻辑编组对象表数据库访问层
*/
@Mapper
public interface LogicalObjectInfoMapper extends BaseDao<LogicalObjectInfo> {

    Integer selectCountByEquipType(String projectId, String ibmsSceneCode, String ibmsClassCode);
}
