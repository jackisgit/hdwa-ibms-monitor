package com.redxun.monitor.core.service;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.redxun.api.feign.SpaceClient;
import com.redxun.api.feign.WeatherClient;
import com.redxun.api.model.param.WeatherInterfaceDTO;
import com.redxun.common.base.db.BaseDao;
import com.redxun.common.base.db.BaseService;
import com.redxun.common.base.entity.JsonResult;
import com.redxun.common.service.impl.SuperServiceImpl;
import com.redxun.core.feign.ConfigFeignClient;
import com.redxun.monitor.core.entity.StaticFiles;
import com.redxun.monitor.core.entity.XjwbwotDat;
import com.redxun.monitor.core.mapper.StaticFilesMapper;
import com.redxun.monitor.core.model.StaticFileModel;
import com.redxun.monitor.feign.SystemDiagramClient;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * [系统图维护]业务服务类
 */
@Service
public class StaticFilesServiceImpl extends SuperServiceImpl<StaticFilesMapper, StaticFiles> implements BaseService<StaticFiles> {

    @Resource
    private StaticFilesMapper staticFilesMapper;

    @Autowired
    SystemDiagramClient systemDiagramClient;

    @Autowired
    SpaceClient spaceClient;

    @Autowired
    WeatherClient weatherClient;

    @Autowired
    private ConfigFeignClient configFeignClient;

    private static final String PREDICT_DATE = "predictDate";
    private static final String TEMP_DAY = "tempDay";

    @Override
    public BaseDao<StaticFiles> getRepository() {
        return staticFilesMapper;
    }


    /***
     * 调用项目构建接口查询子系统嵌套地址
     * @param projectId
     * @return
     */
    public JsonResult<StaticFileModel> querySubsystemUrl(String projectId) {
        if (StringUtils.isEmpty(projectId)) {
            return JsonResult.Fail("项目id不可为空!");
        }
        return systemDiagramClient.querySubsystemUrl(projectId);
    }

    /***
     * 调用中台查询项目信息接口
     * @param projectId
     * @return
     */
    public JsonResult queryProjectInfo(List<String> projectId) {
        if (CollectionUtil.isEmpty(projectId)) {
            return JsonResult.Fail("项目id不可为空!");
        }
        return spaceClient.getObjectByJdProjectIdList(projectId);
    }


    /***
     * 查询数据库中，由工程信息化同步过来的数据
     * @param projectId
     * @return
     */
    public JsonResult queryEngineInfo(String projectId) {
        if (StringUtils.isEmpty(projectId)) {
            return JsonResult.Fail("项目id不可为空!");
        }
        Map<String, String> projectMap = configFeignClient.getProjectRelationMap();
        String plazaid = projectMap.get(projectId);
        List<XjwbwotDat> lists = staticFilesMapper.queryEngineInfo(plazaid);
        if (null != lists && lists.size() > 0) {
            String examAttendStr = JSONUtil.toJsonStr(lists.get(0));
            JSONObject jsonObject = JSONObject.parseObject(examAttendStr);
            return JsonResult.Success().setData(jsonObject);
        } else {
            return JsonResult.Fail("数据为空");
        }
    }

    /***
     * 调用中台查询天气信息接口
     * @param param
     * @return
     */
    public JsonResult queryWeather(WeatherInterfaceDTO param) {
         if (StringUtils.isEmpty(param.getProjectId())) {
            return JsonResult.Fail("项目id不可为空!");
        }
        param.setJdProjectId(param.getProjectId());
        param.setProjectId(null);
        param.setType("2");
        //type=2 查询日出日落时间
        try {
            JsonResult predictionInfo = weatherClient.getWeatherNewInfoByjdProjectId(param);
            log.warn("中台返回结果" + JSONUtil.toJsonStr(predictionInfo));
            if (predictionInfo != null && predictionInfo.getData() != null) {
                JSONObject prediction = JSON.parseObject(JSON.toJSONString(predictionInfo.getData()));
                return JsonResult.Success().setData(prediction);
            }
        } catch (Exception e) {
            log.error("调用中台[getWeatherNewInfoByjdProjectId]查询天气接口失败, param: " + JSONUtil.toJsonStr(param) + ", msg: " + e.getMessage(), e);
        }
        //type=1 查询当前天气情况
        /*param.setType("1");
        try {
            JsonResult actualInfo = weatherClient.getWeatherNewInfoByjdProjectId(param);
            log.warn("中台返回结果"+JSONUtil.toJsonStr(actualInfo));
            if (actualInfo != null && actualInfo.getData() != null) {
                JSONObject actual = JSON.parseObject(JSON.toJSONString(actualInfo.getData()));
                actual.put("tempDay", tempDay);
                actual.put("tempNight", tempNight);
                return JsonResult.Success().setData(actual);
            }
        } catch (Exception e) {
            log.error("调用中台[getWeatherNewInfoByjdProjectId]查询天气接口失败, param: " + JSONUtil.toJsonStr(param) + ", msg: " + e.getMessage(), e);
        }*/
        return JsonResult.Fail("调用中台天气接口失败");
    }


    /**
     * 调用中台查询天气区间信息接口
     *
     * @param param
     * @return
     */
    public JsonResult queryWeatherSection(WeatherInterfaceDTO param) {
        if (StringUtils.isEmpty(param.getJdProjectId())) {
            return JsonResult.Fail("项目id不可为空!");
        }
        try {
            JsonResult data = weatherClient.getWeatherInfo(param);
            if (data == null || data.getData() == null || data.getCode() == 500) {
                log.error("调用中台天气区间接口失败" + data);
                return JsonResult.Fail("调用中台天气区间接口失败");
            }
            List<HashMap<String, Object>> listData = (List<HashMap<String, Object>>) data.getData();
            List<Map<String, Object>> resData = new ArrayList<>(listData.size());
            listData.forEach(stringObjectHashMap -> {
                Map<String, Object> map = new HashMap<>(2);
                map.put(PREDICT_DATE, stringObjectHashMap.get(PREDICT_DATE));
                map.put(TEMP_DAY, stringObjectHashMap.get(TEMP_DAY));
                resData.add(map);
            });
            return JsonResult.Success().setData(resData);
        } catch (Exception e) {
            log.error("调用中台[getWeatherInfo]查询天气区间接口失败, param: " + JSONUtil.toJsonStr(param) + ", msg: " + e.getMessage(), e);
        }
        return JsonResult.Fail("调用中台天气区间接口失败");
    }
}
