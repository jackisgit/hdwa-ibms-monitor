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
import org.springframework.util.CollectionUtils;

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
        // 参数校验
        if (param == null || !param.containsKey("projectIds") || !param.containsKey("startTime") || !param.containsKey("endTime")) {
            throw new IllegalArgumentException("Missing required parameters: projectIds, startTime or endTime");
        }

        // 准备基础参数
        String[] projectIds = param.get("projectIds").split("#");
        String startTime = param.get("startTime").replace(" ", "T") + "Z";
        String endTime = param.get("endTime").replace(" ", "T") + "Z";
        String originalStartTime = param.get("startTime");
        String originalEndTime = param.get("endTime");

        // 处理每个项目
        for (String projectId : projectIds) {
            if (StringUtils.isBlank(projectId)) {
                continue;
            }

            log.warn("------------ {}: 开始迁移数据到InfluxDB ------------", projectId);
            long startMillis = System.currentTimeMillis();
            AtomicInteger totalCount = new AtomicInteger(0);

            try {
                // 构建查询参数
                DmpInParam dmpInParam = new DmpInParam();
                dmpInParam.setProjectId(projectId);

                JSONObject criteria = new JSONObject();
                JSONObject condition = new JSONObject();
                condition.put("projectId", projectId);

                if (StringUtils.isNotBlank(param.get("objectId"))) {
                    condition.put("id", param.get("objectId"));
                }

                criteria.put("criteria", condition);
                dmpInParam.setCondition(criteria);

                // 查询对象数据
                JSONArray objectArray = dmpFeignClient.listObjectDataFeign(dmpInParam).getData();
                if (CollectionUtils.isEmpty(objectArray)) {
                    log.warn("{}: 未查询到需要迁移的数据", projectId);
                    continue;
                }

                // 并行迁移每个对象的数据
                List<CompletableFuture<Void>> futures = new ArrayList<>();
                for (Object obj : objectArray) {
                    Map<String, Object> objectData = (LinkedHashMap<String, Object>) obj;
                    String objectId = (String) objectData.get("id");

                    // 跳过不需要迁移的对象
                    if (objectId.startsWith("Fl") || objectId.startsWith("Sp")) {
                        continue;
                    }

                    futures.add(CompletableFuture.runAsync(() -> {
                        String measurementName = projectId + "_" + objectId;
                        String sql = String.format("select * from %s_%s where time>='%s' and time<='%s'",
                                projectId, objectId, startTime, endTime);

                        try {
                            // 查询数据
                            List<Map<String, Object>> data = influxDBMoveTemplate.queryData(sql);
                            if (CollectionUtils.isEmpty(data)) {
                                return;
                            }

                            // 准备批量插入数据
                            List<String> measurements = new ArrayList<>(data.size());
                            List<Long> timestamps = new ArrayList<>(data.size());
                            List<Map<String, Object>> values = new ArrayList<>(data.size());

                            for (Map<String, Object> dataPoint : data) {
                                measurements.add(measurementName);
                                Instant instant = Instant.from(DateTimeFormatter.ISO_INSTANT.parse(dataPoint.get("time").toString()));
                                timestamps.add(instant.getEpochSecond());

                                Map<String, Object> value = new HashMap<>(dataPoint);
                                value.remove("time");
                                values.add(value);
                            }

                            // 批量插入
                            if (!measurements.isEmpty()) {
                                influxDBTemplate.insertMoveBatch(measurements, timestamps, values);
                                totalCount.addAndGet(data.size());
                            }

                            log.warn("{}_{}: 迁移数据完成\nSQL: {}\n时间范围: ({} - {})\n迁移条数: {}",
                                    projectId, objectId, sql, originalStartTime, originalEndTime, data.size());
                        } catch (Exception e) {
                            log.error("{}: 迁移数据失败 - SQL: {}", measurementName, sql, e);
                        }
                    }, influxDBMoveExecutor));
                }

                // 等待所有迁移任务完成
                CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();

                // 记录迁移结果
                double duration = (System.currentTimeMillis() - startMillis) / 1000.0;
                log.warn("------------ {}: 迁移完成\n对象总数: {}\n总数据条数: {}\n耗时: {}秒 ------------",
                        projectId, objectArray.size(), totalCount.get(), duration);

            } catch (Exception e) {
                log.error("{}: 迁移过程中发生异常", projectId, e);
            }
        }
    }
}
