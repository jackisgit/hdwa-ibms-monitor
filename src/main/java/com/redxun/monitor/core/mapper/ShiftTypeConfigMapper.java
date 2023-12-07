package com.redxun.monitor.core.mapper;

import com.redxun.monitor.core.dto.xinke.DutyRecordSendMessage;
import com.redxun.monitor.core.entity.ShiftTypeConfig;
import org.apache.ibatis.annotations.Mapper;
import com.redxun.common.base.db.BaseDao;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
* 交接班表数据库访问层
*/
@Mapper
public interface ShiftTypeConfigMapper extends BaseDao<ShiftTypeConfig> {

    List<DutyRecordSendMessage> queryDutyRecordList(@Param("lastPushTime") String lastPushTime);

}
