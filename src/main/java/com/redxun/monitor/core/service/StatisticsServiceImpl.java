package com.redxun.monitor.core.service;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.redxun.api.feign.ObjectClient;
import com.redxun.api.feign.SpaceClient;
import com.redxun.common.base.entity.JsonResult;
import com.redxun.core.entity.DmpInParam;
import com.redxun.core.entity.DmpResult;
import com.redxun.core.feign.DmpFeignClient;
import com.redxun.monitor.constants.Constant;
import com.redxun.monitor.core.entity.EnergyQuotaData;
import com.redxun.monitor.core.mapper.EnergyQuotaDataMapper;
import com.redxun.monitor.influx.entity.InfluxDBQueryParam;
import com.redxun.monitor.influx.service.InfluxDBService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;
import java.util.stream.Stream;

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

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private EnergyQuotaDataMapper energyQuotaDataMapper;

    /**
     * 项目列表缓存key
     */
    private static final String PROJECT_LIST_KEY = "jd-largeScreen-projectList";

    private static final String PROJECT_INFO_KEY = "jd-largeScreen-projectInfo";

    private static final String PASSENGER_FLOW_KEY = "jd-largeScreen-passengerFlow";

    private static final String ENVIRONMENTAL_QUALITY_KEY = "jd-largeScreen-environmentalQualityData";


    /**
     * 查询中台项目列表
     *
     * @return
     */
    public List<Map<String, Object>> getProjectList() {
        if (Boolean.TRUE.equals(redisTemplate.hasKey(PROJECT_LIST_KEY))) {
            return (List<Map<String, Object>>) JSON.parse(redisTemplate.opsForValue().get(PROJECT_LIST_KEY).toString());
        }
        //项目信息
        JsonResult jsonResult = spaceClient.getJdProjectList(Constant.JD);
        List<Map<String, Object>> data = (List<Map<String, Object>>) jsonResult.getData();
        if (data.size() > 0) {
            redisTemplate.opsForValue().set(PROJECT_LIST_KEY, JSON.toJSONString(data), 24, TimeUnit.HOURS);
        }
        return data;
    }

    /**
     * 基础信息
     *
     * @return
     */
    public JSONObject basicInfo(Integer flag) {
        if (flag == 0) {
            if (Boolean.TRUE.equals(redisTemplate.hasKey(PROJECT_INFO_KEY))) {
                return (JSONObject) JSON.parse(redisTemplate.opsForValue().get(PROJECT_INFO_KEY).toString());
            }
        }

        //项目信息
        List<Map<String, Object>> data = getProjectList();
        JSONObject jsonObject = new JSONObject();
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

        //写入缓存
        redisTemplate.opsForValue().set(PROJECT_INFO_KEY, JSON.toJSONString(jsonObject));
        return jsonObject;
    }


    /**
     * 客流数据
     *
     * @return
     */
    public JSONObject passengerFlow(Integer flag) {
        if (flag == 0) {
            if (Boolean.TRUE.equals(redisTemplate.hasKey(PASSENGER_FLOW_KEY))) {
                return (JSONObject) JSON.parse(redisTemplate.opsForValue().get(PASSENGER_FLOW_KEY).toString());
            }
        }

        JSONObject jsonObject = new JSONObject();
        //项目信息
        List<Map<String, Object>> data = getProjectList();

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

        //所有广场总客流
        jsonObject.put("sum", getCustomerNumber(projectIds));

        //查询6点后的客流数据
        LocalDateTime now = LocalDateTime.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMddHHmm");
        String endTime = now.format(formatter);
        String startTime = endTime.substring(0, 8) + "0600";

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

        List<Map<String, Object>> result = new ArrayList<>();

        for (String time : allTimes) {
            Map<String, Object> map = new HashMap<>(5);
            map.put("time", time);
            map.put(Constant.EAST_AREA, eastAreaCount.getOrDefault(time, 0));
            map.put(Constant.WEST_AREA, westAreaCount.getOrDefault(time, 0));
            map.put(Constant.SOUTH_AREA, southAreaCount.getOrDefault(time, 0));
            map.put(Constant.NORTH_AREA, northAreaCount.getOrDefault(time, 0));
            result.add(map);
        }

        // 按时间排序
        result.sort((o1, o2) -> {
            String time1 = (String) o1.get("time");
            String time2 = (String) o2.get("time");
            return time1.compareTo(time2);
        });

        jsonObject.put("list", result);

        //写入缓存
        redisTemplate.opsForValue().set(PASSENGER_FLOW_KEY, JSON.toJSONString(jsonObject));
        return jsonObject;
    }

    /**
     * 环境品质
     *
     * @return
     */
    public List<Map<String, Object>> environmentalQuality(Integer type) {
        //查询广场数据
        List<Map<String, Object>> projectData = environmentalQualityData(0);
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
            return projectData.stream()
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

        }
        //大区
        else if (type == 3) {
            // 按 region 分组统计 count 总和
            return projectData.stream()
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
        }

        return projectData;
    }


    /**
     * 环境品质合格率
     *
     * @return
     */
    public Object environmentalQualityProject() {
        //查询广场数据
        List<Map<String, Object>> projectData = environmentalQualityData(0);
        //写入到redis
        redisTemplate.opsForValue().set("jd-largeScreen-environmentalQuality", JSON.toJSONString(projectData));
        return projectData;
    }


    /**
     * 环境品质项目数据
     *
     * @return
     */
    public List<Map<String, Object>> environmentalQualityData(Integer type) {
        if (type == 0) {
            if (Boolean.TRUE.equals(redisTemplate.hasKey(ENVIRONMENTAL_QUALITY_KEY))) {
                return (List<Map<String, Object>>) JSON.parse(redisTemplate.opsForValue().get(ENVIRONMENTAL_QUALITY_KEY).toString());
            }
        }
        //项目信息
        List<Map<String, Object>> data = getProjectList();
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
                    LinkedHashMap<String, Object> equipmentJson = (LinkedHashMap<String, Object>) equipmentItem;
                    //查询报表数据
                    InfluxDBQueryParam param = new InfluxDBQueryParam();
                    param.setProjectId(projectId);
                    param.setObjectId(equipmentJson.get("id").toString());
                    param.setPoint("temp");
                    Map<String, String> resultData = influxDBService.queryLastData(param);

                    if (resultData.size() > 0) {
                        double temp = Double.parseDouble(resultData.get("temp"));
                        if (temp > 28.00) {
                            count.getAndIncrement();
                        }
                    } else { //没查到数据也算红灯
                        count.getAndIncrement();
                    }
                });
                map.put("count", count.get());
                map.put("allCount", equipment.size());

                if (equipment.size() == 0 || count.get() == 0) {
                    map.put("rate", 100);
                    map.put("qualityRate", 100);
                } else {
                    double rate = 100 - (((double) count.get() / equipment.size()) * 100);
                    map.put("rateOld", (int) Math.round(rate));
                    map.put("qualityRateOld", (int) Math.round(rate));

                    map.put("rate", (int) Math.round((1 - (double) count.get() / equipment.size()) * 15 + 85));
                    map.put("qualityRate", (int) Math.round((1 - (double) count.get() / equipment.size()) * 15 + 85));
                }
                projectData.add(map);
            } catch (Exception e) {
                log.error("查询数据出现异常，projectId：{}", projectId, e);
            }
        });

        redisTemplate.opsForValue().set(ENVIRONMENTAL_QUALITY_KEY, JSON.toJSONString(projectData));
        return projectData;
    }


    /**
     * 设备故障率
     *
     * @return
     */
    public Object equipmentFault() {
        //项目信息
        List<Map<String, Object>> data = getProjectList();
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
                Map<String, String> result = influxDBService.queryLastData(param);
                if (result.size() > 0) {
                    String status = result.get("faultStatus");
                    if ("1".equals(status)) {
                        faultCount.incrementAndGet();
                    }
                } else {//没查到数据也算红灯
                    faultCount.incrementAndGet();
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
                map.put("faultRate", 100);
            } else if (equipment.size() == faultCount.get()) {
                map.put("faultRate", 0);
            } else {
                double rate = 100 - (((double) faultCount.get() / equipment.size()) * 100);
                map.put("faultRateOld", (int) Math.round(rate));
                map.put("faultRate", (int) Math.round((1 - (double) faultCount.get() / equipment.size()) * 10 + 90));
            }

            resData.add(map);
        });

        //写入到redis
        redisTemplate.opsForValue().set("jd-largeScreen-equipmentFault", JSON.toJSONString(resData));
        return resData;
    }

    /**
     * 项目在线状态
     *
     * @return
     */
    public Object systemStatusProject() {
        //项目信息
        List<Map<String, Object>> data = getProjectList();
        List<Map<String, Object>> resData = new ArrayList<>();

        data.forEach(item -> {
            String projectId = item.get("jdProjectId").toString();
            Map<String, Object> map = new HashMap<>(6);
            map.put("projectId", projectId);
            map.put("projectName", item.get("name"));
            map.put("city", item.get("cityName") == null ? "" : item.get("cityName"));
            map.put("region", item.get("regionName") == null ? "" : item.get("regionName"));
            map.put("allCount", 1);
            map.put("count", 1);
            map.put("systemRate", 100);
            resData.add(map);
        });

        //写入到redis
        redisTemplate.opsForValue().set("jd-largeScreen-systemOnlineStatus", JSON.toJSONString(resData));
        return resData;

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
            return ((LinkedHashMap<String, Object>) jsonArray.get(0)).get("id").toString();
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
            param.setPoint("bdExsitPeopleNum");
            param.setAvgTimeType("1h");
            param.setFillType(0);
            param.setResultTimeType(1);
            List<Map<String, String>> result = influxDBService.queryData(param);

            // 将当前项目的每小时客流数据累加到 hourlySum 中
            result.forEach(hourlyData -> {
                String hour = hourlyData.get("time");
                int bdExsitPeopleNum = (int) Double.parseDouble(StringUtils.isEmpty(hourlyData.get("bdExsitPeopleNum")) ? "0.00" : hourlyData.get("bdExsitPeopleNum"));
                // 每小时的累加
                hourlySum.put(hour, hourlySum.getOrDefault(hour, 0) + bdExsitPeopleNum);
            });
        });
        return hourlySum;
    }


    /**
     * 查询能耗
     *
     * @return
     */
    public Object queryEnergyQuotaData() {
        //项目信息
        List<Map<String, Object>> data = getProjectList();
        List<Map<String, Object>> resData = new ArrayList<>();

        LocalDateTime now = LocalDateTime.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd 00:00:00");
        String time = now.format(formatter);

        data.forEach(item -> {
            String projectId = item.get("jdProjectId").toString();
            Map<String, Object> map = new HashMap<>(6);
            map.put("projectId", projectId);
            map.put("projectName", item.get("name"));
            map.put("city", item.get("cityName") == null ? "" : item.get("cityName"));
            map.put("region", item.get("regionName") == null ? "" : item.get("regionName"));

            // 今天的定额数据
            LambdaUpdateWrapper<EnergyQuotaData> wrapper = Wrappers.lambdaUpdate();
            wrapper.eq(EnergyQuotaData::getTime, time);
            wrapper.eq(EnergyQuotaData::getProjectId, projectId);
            List<EnergyQuotaData> energyQuotaDataList = energyQuotaDataMapper.selectList(wrapper);

            map.put("allCount", 0);
            map.put("count", 0);
            map.put("energyRateOld", 0);
            map.put("energyRate", 80);

            if (energyQuotaDataList != null && energyQuotaDataList.size() > 0) {
                EnergyQuotaData energyQuotaData = energyQuotaDataList.get(0);
                map.put("allCount", energyQuotaData.getRatedValue());
                String systemId = querySystemClassCode(projectId, "WEEM");
                if (!StringUtils.isEmpty(systemId)) {
                    //查询能源数据
                    InfluxDBQueryParam param = new InfluxDBQueryParam();
                    param.setProjectId(projectId);
                    //查询能源子系统
                    param.setObjectId(systemId);
                    param.setPoint("dailyAccE");
                    Map<String, String> result = influxDBService.queryLastData(param);
                    if (result.size() > 0) {
                        double dailyAccE = Double.parseDouble(result.get("dailyAccE"));
                        map.put("count", dailyAccE);
                        double rate = dailyAccE / energyQuotaData.getRatedValue() * 100;
                        map.put("energyRateOld", (int) Math.round(rate));
                        map.put("energyRate", (int) Math.round((1 - dailyAccE / energyQuotaData.getRatedValue()) * 20 + 80));
                    }
                }
            }
            resData.add(map);
        });

        //写入到redis
        redisTemplate.opsForValue().set("jd-largeScreen-queryEnergyQuotaData", JSON.toJSONString(resData));
        return resData;
    }

    /**
     * @return
     */
    public List<Map<String, Object>> comprehensiveScore() {
        //报警处理率
        List<Map<String, Object>> alarmProcessing = (List<Map<String, Object>>) JSON.parse(redisTemplate.opsForValue().get("jd-largeScreen-alarmProcessing").toString());
        //设备故障率
        List<Map<String, Object>> equipmentFault = (List<Map<String, Object>>) JSON.parse(redisTemplate.opsForValue().get("jd-largeScreen-equipmentFault").toString());
        //子系统在线率
        List<Map<String, Object>> systemOnlineStatus = (List<Map<String, Object>>) JSON.parse(redisTemplate.opsForValue().get("jd-largeScreen-systemOnlineStatus").toString());
        //设备自动化率
        List<Map<String, Object>> equipPlanStatus = (List<Map<String, Object>>) JSON.parse(redisTemplate.opsForValue().get("jd-largeScreen-equipPlanStatus").toString());
        //品质合格率
        List<Map<String, Object>> environmentalQuality = (List<Map<String, Object>>) JSON.parse(redisTemplate.opsForValue().get("jd-largeScreen-environmentalQuality").toString());
        //能源使用率
        List<Map<String, Object>> queryEnergyQuotaData = (List<Map<String, Object>>) JSON.parse(redisTemplate.opsForValue().get("jd-largeScreen-queryEnergyQuotaData").toString());

        // 合并所有列表
        List<Map<String, Object>> mergedList = Stream.of(alarmProcessing, equipmentFault, systemOnlineStatus, equipPlanStatus, environmentalQuality, queryEnergyQuotaData)
                .flatMap(List::stream)
                .collect(Collectors.groupingBy(
                        map -> (String) map.get("projectId"),
                        Collectors.reducing(new HashMap<String, Object>(16), (map1, map2) -> {
                            // 合并逻辑：保留所有字段，不覆盖已有值
                            Map<String, Object> merged = new HashMap<>(map1);
                            map2.forEach((key, value) -> {
                                if (!merged.containsKey(key) || merged.get(key) == null) {
                                    merged.put(key, value);
                                }
                            });
                            return merged;
                        })
                ))
                .values().stream()
                .collect(Collectors.toList());

        // 定义需要移除的字段集合
        Set<String> keysToRemove = new HashSet<>(Arrays.asList(
                "allCount", "planClose", "planOpen", "normalPlanClose",
                "count", "planException", "normalPlanOpen", "rate"
        ));

        // 过滤并移除指定字段
        mergedList = mergedList.stream()
                .map(originalMap -> {
                    Map<String, Object> filteredMap = new HashMap<>(originalMap);
                    keysToRemove.forEach(filteredMap::remove);
                    return filteredMap;
                })
                .collect(Collectors.toList());

        mergedList.forEach(element -> {
            int avg = calculateTruncatedAverage(element);
            element.put("averageScore", avg);
        });

        // 按每个元素的数值字段平均分降序排序
        mergedList = mergedList.stream()
                .sorted((map1, map2) ->
                        Integer.compare(
                                (Integer) map2.get("averageScore"),
                                (Integer) map1.get("averageScore")
                        )
                )
                .collect(Collectors.toList());
        return mergedList;
    }


    /**
     * 大区综合分
     *
     * @return
     */
    public Object regionComprehensiveScore() {
        List<Map<String, Object>> data = comprehensiveScore();

        // 按 region 分组统计 systemRate 和 qualityRate 的平均值
        // 步骤1: 动态识别所有数值字段（以 "Rate" 结尾）
        Set<String> rateKeys = data.stream()
                .flatMap(map -> map.keySet().stream())
                .filter(key -> key.endsWith("Rate"))
                .collect(Collectors.toSet());

        // 步骤2: 按 region 分组统计所有 Rate 字段的平均值
        return data.stream()
                .collect(Collectors.groupingBy(
                        map -> (String) map.get("region"),
                        Collectors.collectingAndThen(
                                Collectors.toList(),
                                list -> {
                                    // 初始化统计结果 Map
                                    Map<String, Integer> stats = new HashMap<>(16);
                                    // 遍历每个 Rate 字段计算平均值
                                    rateKeys.forEach(key -> {
                                        int sum = list.stream()
                                                .mapToInt(map -> (Integer) map.getOrDefault(key, 0))
                                                .sum();
                                        int avg = sum / list.size(); // 直接截断小数
                                        stats.put(key, avg);
                                    });
                                    return stats;
                                }
                        )
                ));
    }

    /**
     * 计算单个元素的数值字段平均分（截断小数，不四舍五入）
     *
     * @param element
     * @return
     */
    private int calculateTruncatedAverage(Map<String, Object> element) {
        double sum = 0.0;
        int count = 0;
        for (Object value : element.values()) {
            if (value instanceof Number) {
                sum += ((Number) value).doubleValue();
                count++;
            }
        }
        // 直接截断小数
        return count == 0 ? 0 : (int) (sum / count);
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
            Map<String, String> result = influxDBService.queryLastData(param);
            if (result.size() > 0) {
                eastAreaCount.addAndGet((int) Double.parseDouble(result.get("accInNum")));
            }
        });
        return eastAreaCount.get();
    }
}
