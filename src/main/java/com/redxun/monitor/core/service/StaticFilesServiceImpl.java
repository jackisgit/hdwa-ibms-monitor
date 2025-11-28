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
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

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

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    private static final String PREDICT_DATE = "predictDate";
    private static final String TEMP_DAY = "tempDay";
    private static final String WEATHER = "_weather";
    private static final String WEATHER_INFO = "_weather_info";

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

        //针对鄂尔多斯两个工程信息化数据，定制功能合并数据
        if ("Pj2023000891".equals(projectId)) {
            List<XjwbwotDat> lists1 = staticFilesMapper.queryEngineInfo("1001820");
            List<XjwbwotDat> lists2 = staticFilesMapper.queryEngineInfo("1007226");

            if (CollectionUtil.isNotEmpty(lists1) && CollectionUtil.isNotEmpty(lists2)) {
                XjwbwotDat xjwbwotDat = lists1.get(0);
                XjwbwotDat xjwbwotDat2 = lists2.get(0);

                // 合并两个对象：只合并 int/Integer 类型字段，其它字段保留第一个对象的值
                try {
                    Class<?> clazz = XjwbwotDat.class;
                    for (java.lang.reflect.Field field : clazz.getDeclaredFields()) {
                        field.setAccessible(true);

                        // 排除指定字段
                        if ("xjwbwotDataid".equals(field.getName()) || "plazaid".equals(field.getName())) {
                            continue;
                        }

                        Object value1 = field.get(xjwbwotDat);
                        Object value2 = field.get(xjwbwotDat2);

                        // 只处理 Integer/int 类型
                        if (value1 instanceof Integer && value2 instanceof Integer) {
                            Integer v1 = (Integer) value1;
                            Integer v2 = (Integer) value2;
                            field.set(xjwbwotDat, v1 + v2);
                        }
                    }
                } catch (Exception e) {
                    log.error("合并工程信息化数据失败", e);
                }
                return JsonResult.Success().setData(xjwbwotDat);
            } else {
                return JsonResult.Fail("工程信息化数据为空");
            }

        } else {
            Map<String, String> projectMap = configFeignClient.getProjectRelationMap();
            String plazaId = projectMap.get(projectId);
            if (!StringUtils.isEmpty(plazaId)) {
                List<XjwbwotDat> lists = staticFilesMapper.queryEngineInfo(plazaId);
                if (null != lists && lists.size() > 0) {
                    return JsonResult.Success().setData(lists.get(0));
                } else {
                    return JsonResult.Fail("工程信息化数据为空");
                }
            }
            return JsonResult.Fail("项目id映射关系数据为空");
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

        JSONObject redisData = (JSONObject) redisTemplate.opsForValue().get(param.getProjectId() + WEATHER);
        if (redisData != null) {
            return JsonResult.Success().setData(redisData);
        }

        param.setJdProjectId(param.getProjectId());
        param.setProjectId(null);
        param.setType("1");
        try {
            //type=1 查询当前天气情况
            JsonResult actualInfo = weatherClient.getWeatherNewInfoByjdProjectId(param);
            if (actualInfo == null || actualInfo.getData() == null || actualInfo.getCode() == 500) {
                log.error("调用中台天气当前天气情况失败type=1，param：" + param + "，resData：" + actualInfo);
                return JsonResult.Fail("调用中台接口查询当前天气情况失败");
            }
            JSONObject data = JSON.parseObject(JSON.toJSONString(actualInfo.getData()));
            //type=2 查询最低温度和最高温度
            param.setType("2");
            JsonResult predictionInfo = weatherClient.getWeatherNewInfoByjdProjectId(param);
            if (predictionInfo == null || predictionInfo.getData() == null || predictionInfo.getCode() == 500) {
                log.error("调用中台接口查询最低温度和最高温度失败type=2，param：" + param + "，resData：" + predictionInfo);
                //没查询到最低和最高温度也返回大多数据
                return JsonResult.Success().setData(data);
            }
            JSONObject prediction = JSON.parseObject(JSON.toJSONString(predictionInfo.getData()));
            data.put("tempDay", prediction.getString(TEMP_DAY));
            data.put("tempNight", prediction.getString("tempNight"));

            if (StringUtils.isNotEmpty(data.getString("temp")) && StringUtils.isNotEmpty(data.getString("sunSet")) && StringUtils.isNotEmpty(data.getString("tempDay"))) {
                redisTemplate.opsForValue().set(param.getJdProjectId() + WEATHER, data, 1, TimeUnit.HOURS);
            }
            return JsonResult.Success().setData(data);
        } catch (Exception e) {
            log.error("调用中台查询天气接口失败, param: " + JSONUtil.toJsonStr(param), e);
        }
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

        List<HashMap<String, Object>> redisData = (List<HashMap<String, Object>>) redisTemplate.opsForValue().get(param.getJdProjectId() + WEATHER_INFO);
        if (redisData != null) {
            return JsonResult.Success().setData(redisData);
        }
        try {
            JsonResult data = weatherClient.getWeatherInfo(param);
            if (data == null || data.getData() == null || data.getCode() == 500) {
                log.error("调用中台天气区间接口失败，projectId：" + param.getJdProjectId() + "，resData：" + data);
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
            if (resData.size() > 0) {
                redisTemplate.opsForValue().set(param.getJdProjectId() + WEATHER_INFO, resData, 1, TimeUnit.HOURS);
            }
            return JsonResult.Success().setData(resData);
        } catch (Exception e) {
            log.error("调用中台[getWeatherInfo]查询天气区间接口失败, param: " + JSONUtil.toJsonStr(param) + ", msg: " + e.getMessage(), e);
        }

        return JsonResult.Fail("调用中台天气区间接口失败");
    }
}
