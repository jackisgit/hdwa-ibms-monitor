package com.redxun.monitor.core.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.redxun.common.base.db.BaseDao;
import com.redxun.common.base.db.BaseService;
import com.redxun.common.service.impl.SuperServiceImpl;
import com.redxun.monitor.core.entity.EnvParam;
import com.redxun.monitor.core.entity.EnvParamThreshold;
import com.redxun.monitor.core.mapper.EnvParamMapper;
import com.redxun.monitor.core.mapper.EnvParamThresholdMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EnvParamServiceImpl extends SuperServiceImpl<EnvParamMapper, EnvParam> implements BaseService<EnvParam> {

    @Autowired
    private EnvParamMapper envParamMapper;

    @Autowired
    private EnvParamThresholdMapper envParamThresholdMapper;

    @Override
    public BaseDao<EnvParam> getRepository() {
        return envParamMapper;
    }


    /**
     * 查询参数、阈值列表
     *
     * @return
     */
    public List<EnvParam> queryList() {
        List<EnvParam> list = envParamMapper.selectList(new QueryWrapper<EnvParam>().lambda().orderByAsc(EnvParam::getSort));
        //查询阈值配置
        for (EnvParam envParam : list) {
            List<EnvParamThreshold> envParamThresholds = envParamThresholdMapper.selectList(
                    new QueryWrapper<EnvParamThreshold>().lambda()
                            .eq(EnvParamThreshold::getParamId, envParam.getId())
                            .orderByAsc(EnvParamThreshold::getSort)
            );
            envParam.setEnvParamThresholds(envParamThresholds);
        }
        return list;
    }
}
