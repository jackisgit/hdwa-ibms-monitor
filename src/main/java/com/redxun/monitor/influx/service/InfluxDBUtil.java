package com.redxun.monitor.influx.service;

import cn.hutool.core.collection.CollectionUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.redxun.core.entity.DmpInParam;
import com.redxun.core.feign.DmpFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

/**
 * @author abao
 * @since 2024/11/13
 */
@Slf4j
@Service
public class InfluxDBUtil {


    @Autowired
    private DmpFeignClient dmpFeignClient;


    /***
     * 将0 1转换为对应的中文状态 例如：在线状态 1-转-在线 0-转-离线
     * @param property
     * @return
     */
    public static String translateValue(String property, String value, Map<String, JSONArray> funcIdMap) {
        JSONArray array = funcIdMap.get(property);
        if (array != null && StringUtils.isNotEmpty(value)) {
            for (Object object : array) {
                Map<String, String> map = JSONObject.parseObject(JSONObject.toJSONString(object), Map.class);
                if (map.get("code").equals(value.substring(0, value.length() - 2))) {
                    return map.get("name");
                }
            }
        }
        return value;
    }

    /**
     * 返回Map key是点位code value是dataSource
     *
     * @param projectId
     * @param classCode
     */
    public Map<String, JSONArray> queryFuncId(String projectId, String classCode) {
        DmpInParam param = new DmpInParam();
        JSONObject condition = new JSONObject();
        condition.put("classCode", classCode);
        param.setProjectId(projectId);
        param.setCondition(condition);
        JSONArray pointData = dmpFeignClient.listPointDefinerFeign(param).getData();
        Map<String, JSONArray> funcidMap = new HashMap<>(16);
        for (Object data : pointData) {
            JSONObject pointInfo = JSON.parseObject(JSON.toJSONString(data));
            JSONArray dataSource = pointInfo.getJSONArray("dataSource");
            if (CollectionUtil.isNotEmpty(dataSource)) {
                funcidMap.put(pointInfo.getString("code"), dataSource);
            }
        }
        return funcidMap;
    }
}
