package com.redxun.monitor.core.mapper;

import com.redxun.monitor.core.entity.ReportFormCommon;
import org.apache.ibatis.annotations.Mapper;
import com.redxun.common.base.db.BaseDao;

/**
* 常用报表数据库访问层
*/
@Mapper
public interface ReportFormCommonMapper extends BaseDao<ReportFormCommon> {

}
