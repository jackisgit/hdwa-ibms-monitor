package com.redxun.monitor.core.mapper;

import com.redxun.monitor.core.dto.RatedData;
import com.redxun.monitor.core.entity.EnergyQuotaData;
import org.apache.ibatis.annotations.Mapper;
import com.redxun.common.base.db.BaseDao;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
* w_energy_quota_data数据库访问层
*/
@Mapper
public interface EnergyQuotaDataMapper extends BaseDao<EnergyQuotaData> {
    /**
     * 查询日能耗额定值
     *
     * @param queryTime
     * @return
     */
    List<RatedData> queryRatedData(@Param("queryTime") String queryTime, @Param("projectId") String projectId);

    /**
     * 查询月能耗额定值
     *
     * @param queryTime
     * @return
     */
    RatedData queryMonthSumRatedData(@Param("queryTime") String queryTime, @Param("projectId") String projectId);

    /**
     * 查询年能耗额定值
     *
     * @param queryTime
     * @return
     */
    RatedData queryYearSumRatedData(@Param("queryTime") String queryTime, @Param("projectId") String projectId);

    /**
     * 查询今日能耗额定值
     *
     * @param queryTime
     * @return
     */
    RatedData queryDaySumRatedData(@Param("queryTime") String queryTime, @Param("projectId") String projectId);
}
