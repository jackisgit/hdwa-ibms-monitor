package com.redxun.monitor.core.mapper;

import com.redxun.common.base.db.BaseDao;
import com.redxun.monitor.core.entity.TemplateGroup;
import org.apache.ibatis.annotations.Mapper;

/**
 * 数据分析-模版分组数据库访问层
 */
@Mapper
public interface TemplateGroupMapper extends BaseDao<TemplateGroup> {
}
