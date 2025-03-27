package com.redxun.monitor.core.service;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.redxun.api.feign.ObjectClient;
import com.redxun.api.feign.SpaceClient;
import com.redxun.common.base.entity.JsonResult;
import com.redxun.core.entity.DmpInParam;
import com.redxun.core.entity.DmpResult;
import com.redxun.core.feign.DmpFeignClient;
import com.redxun.monitor.constants.Constant;
import com.redxun.monitor.influx.entity.InfluxDBQueryParam;
import com.redxun.monitor.influx.service.InfluxDBService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

/**
 * 机电数据看板
 *
 * @author abao
 * @since 2024/11/11
 */
@Slf4j
@Service
public class StatisticsServiceImpl {

    @Autowired
    private SpaceClient spaceClient;

    @Autowired
    private ObjectClient objectClient;

    @Autowired
    private DmpFeignClient dmpFeignClient;

    @Autowired
    private InfluxDBService influxDBService;


    /**
     * 基础信息
     *
     * @return
     */
    public JSONObject basicInfo() {
        JSONObject jsonObject = new JSONObject();
        //项目信息
        JsonResult jsonResult = spaceClient.getJdProjectList(Constant.JD);
        List<Map<String, Object>> data = (List<Map<String, Object>>) jsonResult.getData();
        jsonObject.put("projectCount", data.size());

        //统计每个广场的面积 projArea
        double totalArea = data.stream()
                .filter(item -> item.containsKey("infos") && item.get("infos") != null)
                .map(item -> (Map<String, Object>) item.get("infos"))
                .filter(infos -> infos.containsKey("projArea") && infos.get("projArea") != null)
                .mapToDouble(infos -> Double.parseDouble(infos.get("projArea").toString()))
                .sum();

        jsonObject.put("projectArea", totalArea);

        //查询设备总数
        Map<String, String> param = new HashMap<>(2);
        param.put(Constant.BELONG_SYSTEM, Constant.JIDIAN);
        param.put(Constant.OBJ_TYPE, Constant.EQUIPMENT);

        AtomicInteger equipmentCount = new AtomicInteger();
        data.forEach(item -> {
            param.put(Constant.JD_PROJECT_ID, item.get(Constant.JD_PROJECT_ID).toString());
            equipmentCount.addAndGet((int) objectClient.queryObjectNum(param).getData());
        });
        jsonObject.put("equipmentCount", equipmentCount.intValue());

        return jsonObject;
    }


    /**
     * 客流数据
     *
     * @param startTime
     * @param endTime
     * @return
     */
    public JSONObject passengerFlow(String startTime, String endTime) {
        JSONObject jsonObject = new JSONObject();

        //项目信息
        JsonResult jsonResult = spaceClient.getJdProjectList(Constant.JD);
        List<Map<String, Object>> data = (List<Map<String, Object>>) jsonResult.getData();

        List<String> eastArea = new ArrayList<>();
        List<String> westArea = new ArrayList<>();
        List<String> southArea = new ArrayList<>();
        List<String> northArea = new ArrayList<>();
        List<String> projectIds = new ArrayList<>();

        data.forEach(item -> {
            projectIds.add(item.get(Constant.JD_PROJECT_ID).toString());

            String regionName = item.get("regionName").toString();
            switch (regionName) {
                case Constant.EAST_AREA:
                    eastArea.add(item.get(Constant.JD_PROJECT_ID).toString());
                    break;
                case Constant.WEST_AREA:
                    westArea.add(item.get(Constant.JD_PROJECT_ID).toString());
                    break;
                case Constant.SOUTH_AREA:
                    southArea.add(item.get(Constant.JD_PROJECT_ID).toString());
                    break;
                case Constant.NORTH_AREA:
                    northArea.add(item.get(Constant.JD_PROJECT_ID).toString());
                    break;
                default:
                    break;
            }
        });

        log.warn("查询客流数据,东区广场项目id：{}", eastArea);
        log.warn("查询客流数据,西区广场项目id：{}", westArea);
        log.warn("查询客流数据,南区广场项目id：{}", southArea);
        log.warn("查询客流数据,北区广场项目id：{}", northArea);

        //所有广场总客流
        jsonObject.put("sum", getCustomerNumber(projectIds));

        Map<String, Integer> eastAreaCount = getCustomerNumberByTime(eastArea, startTime, endTime);
        Map<String, Integer> westAreaCount = getCustomerNumberByTime(westArea, startTime, endTime);
        Map<String, Integer> southAreaCount = getCustomerNumberByTime(southArea, startTime, endTime);
        Map<String, Integer> northAreaCount = getCustomerNumberByTime(northArea, startTime, endTime);

        // 合并所有时间戳
        Set<String> allTimes = new HashSet<>();
        allTimes.addAll(eastAreaCount.keySet());
        allTimes.addAll(westAreaCount.keySet());
        allTimes.addAll(southAreaCount.keySet());
        allTimes.addAll(northAreaCount.keySet());

        // 转换为 time, List<Integer> 结构
        Map<String, List<Integer>> result = new HashMap<>(16);
        for (String time : allTimes) {
            List<Integer> counts = new ArrayList<>();
            counts.add(eastAreaCount.getOrDefault(time, 0));
            counts.add(westAreaCount.getOrDefault(time, 0));
            counts.add(southAreaCount.getOrDefault(time, 0));
            counts.add(northAreaCount.getOrDefault(time, 0));
            result.put(time, counts);
        }

        jsonObject.put("list", result);
        return jsonObject;
    }

    /**
     * 环境品质
     *
     * @return
     */
    public List<Map<String, Object>> environmentalQuality(Integer type) {
        //项目信息
        JsonResult jsonResult = spaceClient.getJdProjectList(Constant.JD);
        List<Map<String, Object>> data = (List<Map<String, Object>>) jsonResult.getData();
        List<Map<String, Object>> projectData = new ArrayList<>();

        data.forEach(item -> {
            String projectId = item.get(Constant.JD_PROJECT_ID).toString();
            try {
                Map<String, Object> map = new HashMap<>(16);
                map.put(Constant.PROJECT_ID, projectId);
                map.put("projectName", item.get("name"));
                map.put("city", item.get("cityName") == null ? "" : item.get("cityName"));
                map.put("region", item.get("regionName") == null ? "" : item.get("regionName"));
                //查询温度设备
                JSONArray equipment = queryEquipment(projectId, "TPS");
                //查询报表数据
                AtomicInteger count = new AtomicInteger();
                equipment.forEach(equipmentItem -> {
                    JSONObject equipmentJson = (JSONObject) equipmentItem;
                    //查询报表数据
                    InfluxDBQueryParam param = new InfluxDBQueryParam();
                    param.setProjectId(projectId);
                    param.setObjectId(equipmentJson.getString("id"));
                    param.setPoint("temp");
                    List<Map<String, String>> resultData = influxDBService.queryLastData(param);

                    if (resultData.size() > 0) {
                        double temp = Double.parseDouble(resultData.get(0).get("temp"));
                        if (temp > 28.00) {
                            count.getAndIncrement();
                        }
                    }
                });
                map.put("count", count.intValue());
                projectData.add(map);
            } catch (Exception e) {
                log.error("查询数据出现异常，projectId：{}", projectId, e);
            }
        });
        List<Map<String, Object>> result;
        //广场
        if (type == 1) {
            //list中的count进行降序排序
            projectData.sort((o1, o2) -> {
                Integer count1 = (Integer) o1.get("count");
                Integer count2 = (Integer) o2.get("count");
                return count2.compareTo(count1);
            });

            return projectData;
        }
        //城市公司
        else if (type == 2) {
            // 按 city 分组统计 count 总和，并保留 region
            result = projectData.stream()
                    .collect(Collectors.groupingBy(
                            project -> (String) project.get("city"),
                            Collectors.collectingAndThen(
                                    Collectors.toList(),
                                    list -> {
                                        // 计算总 count
                                        int totalCount = list.stream()
                                                .mapToInt(p -> (Integer) p.get("count"))
                                                .sum();
                                        // 提取 region（假设同一 city 的 region 相同）
                                        String region = (String) list.get(0).get("region");
                                        // 构建结果 Map
                                        Map<String, Object> summary = new HashMap<>();
                                        summary.put("city", list.get(0).get("city"));
                                        summary.put("count", totalCount);
                                        summary.put("region", region);
                                        return summary;
                                    }
                            )
                    ))
                    .values().stream()
                    // 按 count 降序排序
                    .sorted((a, b) -> (Integer) b.get("count") - (Integer) a.get("count"))
                    .collect(Collectors.toList());

            return result;
        }
        //大区
        else if (type == 3) {
            // 按 region 分组统计 count 总和
            result = projectData.stream()
                    .collect(Collectors.groupingBy(
                            project -> (String) project.get("region"),
                            Collectors.collectingAndThen(
                                    Collectors.toList(),
                                    list -> {
                                        // 计算总 count
                                        int totalCount = list.stream()
                                                .mapToInt(p -> (Integer) p.get("count"))
                                                .sum();
                                        // 提取 region（直接使用分组键）
                                        String region = (String) list.get(0).get("region");
                                        // 构建结果 Map
                                        Map<String, Object> summary = new HashMap<>(16);
                                        summary.put("region", region);
                                        summary.put("count", totalCount);
                                        return summary;
                                    }
                            )
                    ))
                    .values().stream()
                    // 按 count 降序排序
                    .sorted((a, b) -> (Integer) b.get("count") - (Integer) a.get("count"))
                    .collect(Collectors.toList());
            return result;
        }

        return projectData;
    }


    /**
     * 设备故障率
     *
     * @return
     */
    public JSONObject equipmentFault() {
        JSONObject jsonObject = new JSONObject();
        //项目信息
        JsonResult jsonResult = spaceClient.getJdProjectList("JD");
        List<Map<String, Object>> data = (List<Map<String, Object>>) jsonResult.getData();

        List<Map<String, Object>> resData = new ArrayList<>();

        data.forEach(item -> {
            String projectId = item.get("jdProjectId").toString();

            List<String> equipment = queryEquipByClassCode(projectId, "ACCC");
            equipment.addAll(queryEquipByClassCode(projectId, "HVAC"));
            //equipment.addAll(queryEquipByClassCode(projectId, "SELT"));
            //equipment.addAll(queryEquipByClassCode(projectId, "SEYJ"));

            //查询报表故障数据
            AtomicInteger faultCount = new AtomicInteger();
            equipment.forEach(s -> {
                //查询报表数据
                InfluxDBQueryParam param = new InfluxDBQueryParam();
                param.setProjectId(projectId);
                param.setObjectId(s);
                param.setPoint("faultStatus");
                List<Map<String, String>> result = influxDBService.queryLastData(param);
                if (result.size() > 0) {
                    String status = result.get(0).get("faultStatus");
                    if ("1".equals(status)) {
                        faultCount.incrementAndGet();
                    }
                }
            });

            Map<String, Object> map = new HashMap<>(6);
            map.put("projectId", projectId);
            map.put("projectName", item.get("name"));
            map.put("city", item.get("cityName") == null ? "" : item.get("cityName"));
            map.put("region", item.get("regionName") == null ? "" : item.get("regionName"));
            map.put("allCount", equipment.size());
            map.put("count", faultCount.get());

            if (equipment.size() + faultCount.get() == 0) {
                map.put("rate", 100);
            } else {
                double rate = (double) faultCount.get() / equipment.size() * 100;
                map.put("rate", (int) Math.round(rate));
            }

            resData.add(map);
        });

        return jsonObject;
    }


    /**
     * 查询系统
     *
     * @param projectId
     * @param classCode
     * @return
     */
    public String querySystemClassCode(String projectId, String classCode) {
        DmpInParam dmpInParam = new DmpInParam();
        dmpInParam.setGroupCode("WD");
        dmpInParam.setProjectId(projectId);
        JSONObject condition = new JSONObject();
        JSONObject criteria = new JSONObject();
        criteria.put("classCode", classCode);
        condition.put("criteria", criteria);
        dmpInParam.setCondition(condition);
        JSONArray jsonArray = dmpFeignClient.listObjectDataFeign(dmpInParam).getData();

        if (jsonArray.size() > 0) {
            return ((JSONObject) jsonArray.get(0)).getString("id");
        }

        return null;
    }


    /**
     * 查询设备
     *
     * @param projectId
     * @param classCode
     * @return
     */
    public JSONArray queryEquipment(String projectId, String classCode) {
        DmpInParam dmpInParam = new DmpInParam();
        dmpInParam.setGroupCode("WD");
        dmpInParam.setProjectId(projectId);
        JSONObject condition = new JSONObject();
        JSONObject criteria = new JSONObject();
        criteria.put("classCode", classCode);
        condition.put("criteria", criteria);
        dmpInParam.setCondition(condition);
        return dmpFeignClient.listObjectDataFeign(dmpInParam).getData();
    }


    /**
     * 查询客流 当天每小时
     *
     * @param projectIds
     * @param startTime
     * @param endTime
     * @return
     */
    public Map<String, Integer> getCustomerNumberByTime(List<String> projectIds, String startTime, String endTime) {
        // 用于存储每个小时的客流总和
        Map<String, Integer> hourlySum = new HashMap<>(16);
        projectIds.forEach(s -> {
            String id = querySystemClassCode(s, "WEPM");
            if (id == null) {
                return;
            }
            //查询报表数据
            InfluxDBQueryParam param = new InfluxDBQueryParam();
            param.setProjectId(s);
            param.setObjectId(id);
            param.setStartTime(startTime);
            param.setEndTime(endTime);
            param.setPoint("accInNum");
            param.setAvgTimeType("1h");
            param.setFillType(0);
            List<Map<String, String>> result = influxDBService.queryData(param);

            // 将当前项目的每小时客流数据累加到 hourlySum 中
            result.forEach(hourlyData -> {
                String hour = hourlyData.get("time");
                int accInNum = Integer.parseInt(hourlyData.get("accInNum"));
                // 每小时的累加
                hourlySum.put(hour, hourlySum.getOrDefault(hour, 0) + accInNum);
            });
        });
        return hourlySum;
    }


    /**
     * 查询设备id
     *
     * @param projectId
     * @param classCode
     * @return
     */
    public List<String> queryEquipByClassCode(String projectId, String classCode) {
        //查询系统
        List<String> result = new ArrayList<>();

        DmpInParam dmpInParam = new DmpInParam();
        dmpInParam.setGroupCode("WD");
        dmpInParam.setProjectId(projectId);
        JSONObject condition = new JSONObject();
        JSONObject criteria = new JSONObject();
        criteria.put("classCode", classCode);
        condition.put("criteria", criteria);
        dmpInParam.setCondition(condition);
        DmpResult<JSONArray> dmpResult = dmpFeignClient.listObjectDataFeign(dmpInParam);

        //查询系统下的设备
        JSONArray jsonArray = new JSONArray();
        if (dmpResult != null && !CollectionUtils.isEmpty(dmpResult.getData())) {
            JSONArray objArr = dmpResult.getData();
            for (int i = 0; i < objArr.size(); i++) {
                JSONObject obj = objArr.getJSONObject(i);
                criteria = new JSONObject();
                criteria.put("所属系统-id", obj.getString("id"));
                criteria.put("objType", "equipment");
                condition.put("criteria", criteria);
                dmpInParam.setCondition(condition);
                jsonArray.addAll(dmpFeignClient.listObjectDataFeign(dmpInParam).getData());
            }
        }

        //jsonArray转换为 list
        for (int i = 0; i < jsonArray.size(); i++) {
            JSONObject obj = jsonArray.getJSONObject(i);
            result.add(obj.getString("id"));
        }
        return result;
    }


    /**
     * 指定广场当前客流
     *
     * @param projectIds
     * @return
     */
    public int getCustomerNumber(List<String> projectIds) {
        AtomicInteger eastAreaCount = new AtomicInteger();

        projectIds.forEach(s -> {
            String id = querySystemClassCode(s, "WEPM");
            if (id == null) {
                return;
            }
            //查询报表数据
            InfluxDBQueryParam param = new InfluxDBQueryParam();
            param.setProjectId(s);
            param.setObjectId(id);
            param.setPoint("accInNum");
            List<Map<String, String>> result = influxDBService.queryLastData(param);
            if (result.size() > 0) {
                eastAreaCount.addAndGet(Integer.parseInt(result.get(0).get("accInNum")));
            }
        });
        return eastAreaCount.get();
    }
}
