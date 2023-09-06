package com.redxun.monitor.core.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.redxun.common.base.db.BaseDao;
import com.redxun.common.base.db.BaseService;
import com.redxun.common.base.entity.JsonResult;
import com.redxun.common.service.impl.SuperServiceImpl;
import com.redxun.monitor.core.entity.ShiftTypeConfig;
import com.redxun.monitor.core.mapper.ShiftTypeConfigMapper;
import org.springframework.stereotype.Service;
import java.util.List;
import javax.annotation.Resource;

/**
* [交接班表]业务服务类
*/
@Service
public class ShiftTypeConfigServiceImpl extends SuperServiceImpl<ShiftTypeConfigMapper, ShiftTypeConfig> implements BaseService<ShiftTypeConfig> {

    @Resource
    private ShiftTypeConfigMapper shiftTypeConfigMapper;

    @Override
    public BaseDao<ShiftTypeConfig> getRepository() {
        return shiftTypeConfigMapper;
    }

    public JsonResult<List<ShiftTypeConfig>> queryShiftTypeConfig(ShiftTypeConfig shiftType) {
        QueryWrapper<ShiftTypeConfig> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("project_id_", shiftType.getProjectId())
        .orderByAsc("SEQUENCE_");
        List<ShiftTypeConfig> shiftTypeConfigList = shiftTypeConfigMapper.selectList(queryWrapper);
        return JsonResult.Success().setData(shiftTypeConfigList);
    }


}
