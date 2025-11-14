package com.redxun.monitor.core.service;

import com.redxun.common.base.db.BaseDao;
import com.redxun.common.base.db.BaseService;
import com.redxun.common.service.impl.SuperServiceImpl;
import com.redxun.monitor.core.entity.Seasons;
import com.redxun.monitor.core.mapper.SeasonsMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class SeasonsServiceImpl extends SuperServiceImpl<SeasonsMapper, Seasons> implements BaseService<Seasons> {

    @Autowired
    private SeasonsMapper seasonsMapper;

    @Override
    public BaseDao<Seasons> getRepository() {
        return seasonsMapper;
    }
}
