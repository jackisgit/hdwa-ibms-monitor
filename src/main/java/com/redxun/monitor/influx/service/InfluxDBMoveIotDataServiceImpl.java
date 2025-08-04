package com.redxun.monitor.influx.service;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.ibm.icu.math.BigDecimal;
import com.redxun.core.entity.DmpInParam;
import com.redxun.core.feign.DmpFeignClient;
import com.redxun.monitor.config.IotdbConfig;
import com.redxun.monitor.util.ConvertUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.iotdb.isession.IDataIterator;
import org.apache.iotdb.session.pool.SessionDataSetWrapper;
import org.apache.iotdb.session.pool.SessionPool;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 迁移iotData到InfluxDB
 *
 * @author abao
 * @since 2024/11/21
 */
@Slf4j
@Service
public class InfluxDBMoveIotDataServiceImpl {

    @Autowired
    private DmpFeignClient dmpFeignClient;

    @Autowired
    private IotdbConfig iotdbConfig;

    @Autowired
    private InfluxDBTemplate influxDBTemplate;

    @Autowired
    private InfluxDBMoveTemplate influxDBMoveTemplate;

    @Autowired
    private ThreadPoolExecutor influxDBMoveExecutor;


    /**
     * 迁移iotData到InfluxDB
     *
     * @param param
     */
    public void moveIotData(Map<String, String> param) {
        String[] projectIds = param.get("projectIds").split("#");
        String startTime = param.get("startTime");
        String endTime = param.get("endTime");
        startTime = String.valueOf(ConvertUtil.StrFormat2Millis(startTime, "yyyy-MM-dd HH:mm:ss"));
        endTime = String.valueOf(ConvertUtil.StrFormat2Millis(endTime, "yyyy-MM-dd HH:mm:ss"));

        for (String projectId : projectIds) {
            log.warn("------------" + projectId + "：迁移数据到influxDB开始");
            String finalStartTime1 = startTime;
            String finalEndTime1 = endTime;
            DmpInParam dmpInParam = new DmpInParam();
            dmpInParam.setProjectId(projectId);
            JSONObject criteria = new JSONObject();
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("projectId", projectId);
            if (StringUtils.isNotBlank(param.get("objectId"))) {
                jsonObject.put("id", param.get("objectId"));
            }
            criteria.put("criteria", jsonObject);
            dmpInParam.setProjectId(projectId);
            dmpInParam.setCondition(criteria);

            JSONArray objectArray = dmpFeignClient.listObjectDataFeign(dmpInParam).getData();
            if (objectArray == null || objectArray.size() == 0) {
                log.warn(projectId + "：未查询到需要迁移的数据");
                return;
            }
            AtomicInteger count = new AtomicInteger();
            long time = System.currentTimeMillis();
            CompletableFuture.allOf(objectArray.stream()
                    .map(o -> CompletableFuture.runAsync(() -> {
                        StringBuilder sql = new StringBuilder();
                        try {
                            List<Map<String, Object>> list = new ArrayList<>();
                            List<String> influxMeasurements = new ArrayList<>();
                            List<Long> influxTimes = new ArrayList<>();
                            Map<String, Object> objectData = (LinkedHashMap<String, Object>) o;
                            String objectId = (String) objectData.get("id");
                            sql = new StringBuilder("select *");
                            sql.append(" from root.wanda.");
                            sql.append(projectId);
                            sql.append(".");
                            sql.append(objectId);
                            sql.append(" where time>=").append(finalStartTime1);
                            sql.append(" and time<=").append(finalEndTime1);
                            SessionPool sessionPool = iotdbConfig.getSessionPool();
                            try (SessionDataSetWrapper sessionDataSetWrapper = sessionPool.executeQueryStatement(sql.toString())) {
                                List<String> columnNames = sessionDataSetWrapper.getColumnNames();
                                IDataIterator iterator = sessionDataSetWrapper.iterator();
                                while (iterator.next()) {
                                    influxMeasurements.add(projectId + "_" + objectId);
                                    Map<String, Object> map = new HashMap<>(16);
                                    for (String columnName : columnNames) {
                                        String value = iterator.getString(columnName);
                                        if (StringUtils.isBlank(value)) {
                                            continue;
                                        }
                                        if (columnName.contains(".")) {
                                            columnName = columnName.substring(columnName.lastIndexOf(".") + 1);
                                        }
                                        if ("Time".equals(columnName)) {
                                            influxTimes.add(Long.parseLong(value));
                                        } else {
                                            map.put(columnName, new BigDecimal(value).setScale(2, BigDecimal.ROUND_HALF_UP).doubleValue());
                                        }
                                    }
                                    map.remove("Time");
                                    list.add(map);
                                }
                            } catch (Exception e) {
                                log.error(projectId + "_iotDB-sql：" + sql + "，查询数据出现异常", e);
                            }
                            //插入到influxDB
                            influxDBTemplate.insertBatch(influxMeasurements, influxTimes, list);
                            count.addAndGet(list.size());
                            log.warn(projectId + "_" + objectId + "，迁移数据完成，iotDB-sql：" + sql + "，迁移数据时间：" + finalStartTime1 + "（" + param.get("startTime") + "）～" + finalEndTime1 + "（" + param.get("endTime") + "），迁移数据条数：" + list.size());
                        } catch (Exception e) {
                            log.error(projectId + "_iotDB-sql：" + sql + "，迁移数据出现异常", e);
                        }
                    }, influxDBMoveExecutor)).toArray(CompletableFuture[]::new)).join();
            log.warn("------------" + projectId + "：迁移数据到influxDB成功，对象总数：" + objectArray.size() + "，总数据条数：" + count + "，耗时：" + (System.currentTimeMillis() - time) / 1000.0 + "秒");
        }
    }

    /**
     * 迁移InfluxDB到InfluxDB
     *
     * @param param
     */
    public void moveInfluxDB(Map<String, String> param) {
        String[] projectIds = param.get("projectIds").split("#");
        String startTime = param.get("startTime");
        String endTime = param.get("endTime");
        startTime = startTime.replace(" ", "T") + "Z";
        endTime = endTime.replace(" ", "T") + "Z";
        for (String projectId : projectIds) {
            log.warn("------------" + projectId + "：迁移数据到influxDB开始");
            String finalStartTime1 = startTime;
            String finalEndTime1 = endTime;
            DmpInParam dmpInParam = new DmpInParam();
            dmpInParam.setProjectId(projectId);
            JSONObject criteria = new JSONObject();
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("projectId", projectId);
            if (StringUtils.isNotBlank(param.get("objectId"))) {
                jsonObject.put("id", param.get("objectId"));
            }
            criteria.put("criteria", jsonObject);
            dmpInParam.setProjectId(projectId);
            dmpInParam.setCondition(criteria);

            JSONArray objectArray = dmpFeignClient.listObjectDataFeign(dmpInParam).getData();
            if (objectArray == null || objectArray.size() == 0) {
                log.warn(projectId + "：未查询到需要迁移的数据");
                return;
            }
            AtomicInteger count = new AtomicInteger();
            long time = System.currentTimeMillis();
            CompletableFuture.allOf(objectArray.stream().map(o -> CompletableFuture.runAsync(() -> {
                StringBuilder sql = new StringBuilder();
                try {
                    List<Map<String, Object>> list = new ArrayList<>();
                    List<String> influxMeasurements = new ArrayList<>();
                    List<Long> influxTimes = new ArrayList<>();
                    Map<String, Object> objectData = (LinkedHashMap<String, Object>) o;
                    String objectId = (String) objectData.get("id");

                    //不迁移楼层数据和空间数据
                    if (objectId.startsWith("Fl") || objectId.startsWith("Sp")){
                        return;
                    }

                    sql = new StringBuilder("select * from ");
                    sql.append(projectId);
                    sql.append("_");
                    sql.append(objectId);
                    sql.append(" where time>='").append(finalStartTime1).append("'");
                    sql.append(" and time<='").append(finalEndTime1).append("'");
                    List<Map<String, Object>> data = influxDBMoveTemplate.queryData(sql.toString());
                    data.forEach(d -> {
                        influxMeasurements.add(projectId + "_" + objectId);
                        Instant instant = Instant.from(DateTimeFormatter.ISO_INSTANT.parse(d.get("time").toString()));
                        influxTimes.add(instant.getEpochSecond());
                        d.remove("time");
                        list.add(d);
                    });
                    if (influxMeasurements.size() > 0) {
                        //插入到influxDB
                        influxDBTemplate.insertMoveBatch(influxMeasurements, influxTimes, list);
                        count.addAndGet(list.size());
                    }
                    log.warn(projectId + "_" + objectId + "，迁移数据完成，influxDb-sql：" + sql + "，迁移数据时间：（" + param.get("startTime") + "）～（" + param.get("endTime") + "），迁移数据条数：" + list.size());
                } catch (Exception e) {
                    log.error(projectId + "_influxDb-sql：" + sql + "，迁移数据出现异常", e);
                }
            }, influxDBMoveExecutor)).toArray(CompletableFuture[]::new)).join();
            log.warn("------------" + projectId + "：迁移数据到influxDB成功，对象总数：" + objectArray.size() + "，总数据条数：" + count + "，耗时：" + (System.currentTimeMillis() - time) / 1000.0 + "秒");
        }
    }
}
