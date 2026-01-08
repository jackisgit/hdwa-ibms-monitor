package com.redxun.monitor.core.mapper;

import com.redxun.monitor.core.entity.SpreadsheetGroup;
import org.apache.ibatis.annotations.Mapper;
import com.redxun.common.base.db.BaseDao;

/**
* 合规报表-报表分组数据库访问层
*/
@Mapper
public interface SpreadsheetGroupMapper extends BaseDao<SpreadsheetGroup> {

}
