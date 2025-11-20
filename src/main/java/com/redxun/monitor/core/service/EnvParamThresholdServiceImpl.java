package com.redxun.monitor.core.service;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.redxun.common.base.db.BaseDao;
import com.redxun.common.base.db.BaseService;
import com.redxun.common.service.impl.SuperServiceImpl;
import com.redxun.core.entity.control.entity.SeasonCalendar;
import com.redxun.core.feign.ControlFeignClient;
import com.redxun.core.util.common.StringUtils;
import com.redxun.monitor.core.entity.EnvParam;
import com.redxun.monitor.core.entity.EnvParamThreshold;
import com.redxun.monitor.core.mapper.EnvParamThresholdMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class EnvParamThresholdServiceImpl extends SuperServiceImpl<EnvParamThresholdMapper, EnvParamThreshold> implements BaseService<EnvParamThreshold> {

    @Autowired
    private EnvParamThresholdMapper envParamThresholdMapper;

    @Autowired
    private ControlFeignClient controlFeignClient;

    @Autowired
    private EnvParamServiceImpl envParamService;

    @Override
    public BaseDao<EnvParamThreshold> getRepository() {
        return envParamThresholdMapper;
    }

    /**
     * 查询当前季节的阈值
     *
     * @param projectId
     * @return
     */
    public List<EnvParamThreshold> queryThresholdBySeason(String projectId) {
        //查询日期绑定的季节
        JSONObject params = new JSONObject();
        params.put("projectId", projectId);
        String labelDate = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        params.put("labelDateStart", labelDate);
        params.put("labelDateEnd", labelDate);
        List<SeasonCalendar> seasonCalendarList = controlFeignClient.querySeasonCalendar(params).getItem();
        //如果没有查到数据就使用夏季模式
        EnvParam envParam;
        if (seasonCalendarList == null || seasonCalendarList.size() == 0 || StringUtils.isBlank(seasonCalendarList.get(0).getSeasonId())) {
            envParam = envParamService.getOne(new QueryWrapper<EnvParam>().lambda().eq(EnvParam::getSeasonId, 2));
        } else {
            SeasonCalendar seasonCalendar = seasonCalendarList.get(0);
            envParam = envParamService.getOne(new QueryWrapper<EnvParam>().lambda().eq(EnvParam::getSeasonId, seasonCalendar.getSeasonId()));
        }
        return envParamThresholdMapper.selectList(new QueryWrapper<EnvParamThreshold>().lambda().eq(EnvParamThreshold::getParamId, envParam.getId()).orderByAsc(EnvParamThreshold::getSort));
    }

    /**
     * 查询指定类型的阈值
     *
     * @param type
     * @return
     */
    public List<EnvParamThreshold> queryThresholdByType(String type) {
        return envParamThresholdMapper.selectList(new QueryWrapper<EnvParamThreshold>().lambda().eq(EnvParamThreshold::getParamType, type).orderByAsc(EnvParamThreshold::getSort));
    }

}
