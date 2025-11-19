package com.redxun.monitor.core.mapper;

import com.redxun.common.base.db.BaseDao;
import com.redxun.monitor.core.entity.EnvParamThreshold;
import com.redxun.monitor.core.entity.Seasons;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface EnvParamThresholdMapper extends BaseDao<EnvParamThreshold> {
}
