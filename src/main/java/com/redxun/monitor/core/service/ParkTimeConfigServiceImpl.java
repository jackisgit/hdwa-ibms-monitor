package com.redxun.monitor.core.service;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.redxun.common.base.db.BaseDao;
import com.redxun.common.base.db.BaseService;
import com.redxun.common.service.impl.SuperServiceImpl;
import com.redxun.core.entity.DmpInParam;
import com.redxun.core.feign.DmpFeignClient;
import com.redxun.monitor.constants.Constant;
import com.redxun.monitor.core.dto.ParkTimeDTO;
import com.redxun.monitor.core.entity.ParkTimeConfig;
import com.redxun.monitor.core.mapper.ParkTimeConfigMapper;
import com.redxun.monitor.influx.entity.InfluxDBQueryParam;
import com.redxun.monitor.influx.service.InfluxDBService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ThreadPoolExecutor;


@Slf4j
@Service
public class ParkTimeConfigServiceImpl extends SuperServiceImpl<ParkTimeConfigMapper, ParkTimeConfig> implements BaseService<ParkTimeConfig> {

    @Resource
    private ParkTimeConfigMapper parkTimeConfigMapper;

    @Resource
    private DmpFeignClient dmpFeignClient;

    @Resource
    private ThreadPoolExecutor influxDBQueryExecutor;

    @Resource
    private InfluxDBService influxDBService;

    @Override
    public BaseDao<ParkTimeConfig> getRepository() {
        return parkTimeConfigMapper;
    }

    /**
     * 查询时段配置列表
     *
     * @return
     */
    public List<ParkTimeConfig> queryParkTimeConfigList() {
        return parkTimeConfigMapper.selectList(new QueryWrapper<ParkTimeConfig>().lambda().orderBy(true, true, ParkTimeConfig::getSort));
    }


    /**
     * 查询今日停车数据
     *
     * @param parkTimeDTO
     * @return
     */
    public Map<String, Object> queryParkTimeDataListByToday(ParkTimeDTO parkTimeDTO) {
        List<Map<String, Object>> list = new CopyOnWriteArrayList<>();

        //查询楼层下的停车设备
        JSONArray parkEquipList = queryParkEquipList(parkTimeDTO);
        //查询时段
        ParkTimeConfig parkTimeConfig = parkTimeConfigMapper.selectById(parkTimeDTO.getParkTimeConfigId());

        //默认时间就是今天
        parkTimeDTO.setStartDate(LocalDate.now().toString());
        parkTimeDTO.setEndDate(LocalDate.now().toString());

        String startTime = parkTimeDTO.getStartDate().replace("-", "") + parkTimeConfig.getStartTime().replace(":", "");
        String endTime;
        //跨天的时间段，只查询到今天最后时间
        if (parkTimeConfig.getStrideDayFlag() == 1) {
            endTime = parkTimeDTO.getEndDate().replace("-", "") + "2359";
        } else {
            endTime = parkTimeDTO.getEndDate().replace("-", "") + parkTimeConfig.getEndTime().replace(":", "");
        }

        CompletableFuture.allOf(parkEquipList.stream()
                .map(parkEquip -> CompletableFuture.runAsync(() -> {
                    LinkedHashMap<String, Object> data = (LinkedHashMap) parkEquip;
                    InfluxDBQueryParam param = new InfluxDBQueryParam();
                    param.setProjectId(parkTimeDTO.getProjectId());
                    param.setObjectId((String) data.get(Constant.ID));
                    param.setStartTime(startTime);
                    param.setEndTime(endTime);
                    Map<String, String> mapData = influxDBService.queryParkTime(param);

                    Map<String, Object> resultMap = new HashMap<>();
                    resultMap.put(Constant.ID, data.get(Constant.ID));
                    resultMap.put(Constant.LOCAL_ID, data.get(Constant.LOCAL_ID));
                    resultMap.put(Constant.LOCAL_NAME, data.get(Constant.LOCAL_NAME));
                    resultMap.put("XX", data.get("XX"));
                    resultMap.put("YY", data.get("YY"));
                    resultMap.put("parkTime", mapData.get("sum") == null ? 0 : Integer.parseInt(mapData.get("sum").replace(".0", "")));
                    list.add(resultMap);
                }, influxDBQueryExecutor)).toArray(CompletableFuture[]::new)).join();

        //最大值
        int maxValue = list.stream()
                .mapToInt(r -> Integer.parseInt(r.get("parkTime").toString()))
                .max()
                .orElse(0);
        //最小值
        int minValue = list.stream()
                .mapToInt(r -> Integer.parseInt(r.get("parkTime").toString()))
                .min()
                .orElse(0);
        Map<String, Object> map = new HashMap<>();
        map.put("maxParkTime", maxValue);
        map.put("minParkTime", minValue);
        map.put("list", list);
        return map;
    }

    /**
     * 查询停车数据列表
     *
     * @param parkTimeDTO
     * @return
     */
    public Map<String, Object> queryParkTimeDataListByHistory(ParkTimeDTO parkTimeDTO) {
        List<Map<String, Object>> list = new CopyOnWriteArrayList<>();
        //查询楼层下的停车设备
        JSONArray parkEquipList = queryParkEquipList(parkTimeDTO);
        //查询时段
        ParkTimeConfig parkTimeConfig = parkTimeConfigMapper.selectById(parkTimeDTO.getParkTimeConfigId());

        String startTime = parkTimeDTO.getStartDate().replace("-", "") + "000000";
        String endTime = parkTimeDTO.getEndDate().replace("-", "") + "235959";

        CompletableFuture.allOf(parkEquipList.stream()
                .map(parkEquip -> CompletableFuture.runAsync(() -> {
                    LinkedHashMap<String, Object> data = (LinkedHashMap) parkEquip;
                    InfluxDBQueryParam param = new InfluxDBQueryParam();
                    param.setProjectId(parkTimeDTO.getProjectId());
                    param.setObjectId((String) data.get(Constant.ID));
                    param.setStartTime(startTime);
                    param.setEndTime(endTime);
                    param.setValue(parkTimeConfig.getId());
                    Map<String, String> mapData = influxDBService.queryParkTimeHistory(param);

                    Map<String, Object> resultMap = new HashMap<>();
                    resultMap.put(Constant.ID, data.get(Constant.ID));
                    resultMap.put(Constant.LOCAL_ID, data.get(Constant.LOCAL_ID));
                    resultMap.put(Constant.LOCAL_NAME, data.get(Constant.LOCAL_NAME));
                    resultMap.put("XX", data.get("XX"));
                    resultMap.put("YY", data.get("YY"));
                    resultMap.put("parkTime", mapData.get("sum") == null ? 0 : Integer.parseInt(mapData.get("sum").replace(".0", "")));
                    list.add(resultMap);
                }, influxDBQueryExecutor)).toArray(CompletableFuture[]::new)).join();

        //最大值
        int maxValue = list.stream()
                .mapToInt(r -> Integer.parseInt(r.get("parkTime").toString()))
                .max()
                .orElse(0);
        //最小值
        int minValue = list.stream()
                .mapToInt(r -> Integer.parseInt(r.get("parkTime").toString()))
                .min()
                .orElse(0);
        Map<String, Object> map = new HashMap<>();
        map.put("maxParkTime", maxValue);
        map.put("minParkTime", minValue);
        map.put("list", list);

        return map;
    }


    /**
     * 查询停车设备列表
     *
     * @param requestDto
     * @return
     */
    private JSONArray queryParkEquipList(ParkTimeDTO requestDto) {
        String projectId = requestDto.getProjectId();
        DmpInParam param = new DmpInParam();
        JSONObject criteria = new JSONObject();
        JSONObject jsonObject = new JSONObject();
        param.setProjectId(projectId);
        param.setCondition(criteria);

        jsonObject.put("classCode", "PKD");
        jsonObject.put("floorId", requestDto.getFloorId());
        criteria.put("criteria", jsonObject);
        return dmpFeignClient.listObjectDataFeign(param).getData();
    }

}

