package com.redxun.monitor.core.mapper;

import com.redxun.monitor.core.dto.DutyPersonnelDTO;
import com.redxun.monitor.core.dto.SchedulePlanDTO;
import com.redxun.monitor.core.entity.SchedulePlan;
import org.apache.ibatis.annotations.Mapper;
import com.redxun.common.base.db.BaseDao;
import org.apache.ibatis.annotations.Param;
import java.time.LocalDate;
import java.util.List;

/**
* 排班计划表数据库访问层
*/
@Mapper
public interface SchedulePlanMapper extends BaseDao<SchedulePlan> {

    List<SchedulePlanDTO> queryList(@Param("projectId") String projectId,
                                    @Param("startDate") LocalDate firstDay,
                                    @Param("endDate") LocalDate lastDay);

    List<DutyPersonnelDTO> queryOnDutyPersonnel(@Param("projectId") String projectId,
                                                @Param("startDate") LocalDate minusDays,
                                                @Param("endDate") LocalDate scheduleMonth);
}
