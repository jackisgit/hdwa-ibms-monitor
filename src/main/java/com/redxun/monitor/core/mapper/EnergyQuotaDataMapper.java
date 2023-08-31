package com.redxun.monitor.core.mapper;

import com.redxun.monitor.core.entity.EnergyQuotaData;
import org.apache.ibatis.annotations.Mapper;
import com.redxun.common.base.db.BaseDao;

/**
* w_energy_quota_data数据库访问层
*/
@Mapper
public interface EnergyQuotaDataMapper extends BaseDao<EnergyQuotaData> {

}
