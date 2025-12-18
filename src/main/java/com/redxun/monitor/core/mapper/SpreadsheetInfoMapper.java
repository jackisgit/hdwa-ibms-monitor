package com.redxun.monitor.core.mapper;

import com.redxun.monitor.core.entity.SpreadsheetInfo;
import org.apache.ibatis.annotations.Mapper;
import com.redxun.common.base.db.BaseDao;

/**
* 合规报表-报表信息数据库访问层
*/
@Mapper
public interface SpreadsheetInfoMapper extends BaseDao<SpreadsheetInfo> {

}
