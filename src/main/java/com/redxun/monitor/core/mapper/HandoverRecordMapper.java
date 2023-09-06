package com.redxun.monitor.core.mapper;

import com.redxun.monitor.core.entity.HandoverRecord;
import org.apache.ibatis.annotations.Mapper;
import com.redxun.common.base.db.BaseDao;

/**
* 交接班记录表数据库访问层
*/
@Mapper
public interface HandoverRecordMapper extends BaseDao<HandoverRecord> {

}
