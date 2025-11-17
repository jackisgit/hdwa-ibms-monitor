package com.redxun.monitor.core.service;

import com.redxun.common.base.db.BaseDao;
import com.redxun.common.base.db.BaseService;
import com.redxun.common.service.impl.SuperServiceImpl;
import com.redxun.monitor.core.entity.EnvParamThreshold;
import com.redxun.monitor.core.mapper.EnvParamThresholdMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class EnvParamThresholdServiceImpl extends SuperServiceImpl<EnvParamThresholdMapper, EnvParamThreshold> implements BaseService<EnvParamThreshold> {

    @Autowired
    private EnvParamThresholdMapper envParamThresholdMapper;

    @Override
    public BaseDao<EnvParamThreshold> getRepository() {
        return envParamThresholdMapper;
    }

}
