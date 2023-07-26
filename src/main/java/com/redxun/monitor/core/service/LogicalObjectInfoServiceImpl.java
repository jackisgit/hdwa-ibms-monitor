
package com.redxun.monitor.core.service;

import cn.hutool.core.lang.Assert;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.redxun.monitor.core.dto.LogicalObjectInfoDTO;
import com.redxun.common.base.db.BaseDao;
import com.redxun.common.base.db.BaseService;
import com.redxun.common.service.impl.SuperServiceImpl;;
import com.redxun.monitor.core.entity.LogicalObjectInfo;
import com.redxun.monitor.core.mapper.LogicalObjectInfoMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.Resource;

/**
* [逻辑编组对象表]业务服务类
*/
@Service
public class LogicalObjectInfoServiceImpl extends SuperServiceImpl<LogicalObjectInfoMapper, LogicalObjectInfo> implements BaseService<LogicalObjectInfo> {

    @Resource
    private LogicalObjectInfoMapper logicalObjectInfoMapper;

    @Override
    public BaseDao<LogicalObjectInfo> getRepository() {
        return logicalObjectInfoMapper;
    }

    @Autowired
    LogicalGroupingServiceImpl logicalGroupingService;

    public List<LogicalObjectInfoDTO> listLogicalObjectInfoDTO(LogicalObjectInfoDTO logicalObjectParam) {
        QueryWrapper<LogicalObjectInfo> queryWrapper = new QueryWrapper<LogicalObjectInfo>();
        getBaseMapper().selectList(queryWrapper);
        List<String> childIds = new ArrayList<>();
        if(ObjectUtil.isNotEmpty(logicalObjectParam.getLogicalGroupingId())){
            childIds = logicalGroupingService.selectChildByIdNotRecursive(logicalObjectParam.getLogicalGroupingId());
            Assert.isTrue(ObjectUtil.isNotEmpty(childIds),"编组记录未找到");
        }
        queryWrapper.eq(ObjectUtil.isNotEmpty(logicalObjectParam.getGroupCode()), "group_code", logicalObjectParam.getGroupCode())
                .eq(ObjectUtil.isNotEmpty(logicalObjectParam.getProjectId()), "project_id_", logicalObjectParam.getProjectId())
                .in(ObjectUtil.isNotEmpty(childIds), "logical_grouping_id_", childIds)
                .in(ObjectUtil.isNotEmpty(logicalObjectParam.getLogicalGroupingIds()), "logical_grouping_id_", logicalObjectParam.getLogicalGroupingIds())
                .eq(ObjectUtil.isNotEmpty(logicalObjectParam.getFloorId()), "floor_id_", logicalObjectParam.getFloorId());
        List<LogicalObjectInfo> logicalGroupings = getBaseMapper().selectList(queryWrapper);
        return null;
    }


}
