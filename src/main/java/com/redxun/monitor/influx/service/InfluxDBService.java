package com.redxun.monitor.influx.service;

import com.redxun.core.entity.ProjectDeviceDto;
import com.redxun.core.entity.ProjectPointDto;
import com.redxun.monitor.influx.entity.InfluxDBQueryPageParam;
import com.redxun.monitor.influx.entity.InfluxDBQueryParam;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ThreadPoolExecutor;

/**
 * @author abao
 * @since 2024/10/24
 */
@Slf4j
@Service
public class InfluxDBService {

    @Autowired
    private InfluxDBTemplate influxDBTemplate;

    @Autowired
    private ThreadPoolExecutor influxDBQueryExecutor;

    /**
     * 查询最后一条数据
     *
     * @param param
     * @return
     */
    public List<Map<String, String>> queryLastData(InfluxDBQueryParam param) {
        processingParam(param);
        // 拼接sql
        StringBuffer sql = new StringBuffer();
        sql.append("select ");
        // 点位
        if (param.getPointList() != null && param.getPointList().size() > 0) {
            param.getPointList().forEach(point -> sql.append("LAST(").append(point).append(") as ").append(point).append(","));
            //去掉最后的,
            sql.deleteCharAt(sql.length() - 1);
        } else if (StringUtils.isNotBlank(param.getPoint())) {
            sql.append("LAST(").append(param.getPoint()).append(") as ").append(param.getPoint());
        } else {
            sql.append("LAST(*)");
        }
        sql.append(" from ").append(param.getProjectId()).append("_").append(param.getObjectId());

        if (StringUtils.isNotBlank(param.getStartTime())) {
            sql.append(" where time>=").append(param.getStartTime());
        }
        if (StringUtils.isNotBlank(param.getEndTime())) {
            sql.append(" and time<=").append(param.getEndTime());
        }
        return processingData(param, sql);
    }


    /**
     * 查询推送DMP数据
     *
     * @param param
     * @return
     */
    public List<Map<String, String>> queryPushDmpData(InfluxDBQueryParam param) {
        // TODO: 2024/11/7  需要限定时间范围，开发先去掉
        //processingParam(param);
        // 拼接sql
        StringBuffer sql = new StringBuffer();
        sql.append("select ");
        // 点位
        if (param.getPointList() != null && param.getPointList().size() > 0) {
            param.getPointList().forEach(point -> sql.append("LAST(").append(point).append(") as ").append(point).append(","));
            //去掉最后的,
            sql.deleteCharAt(sql.length() - 1);
        } else if (StringUtils.isNotBlank(param.getPoint())) {
            sql.append("LAST(").append(param.getPoint()).append(") as ").append(param.getPoint());
        } else {
            sql.append("LAST(*)");
        }
        sql.append(" from ").append(param.getProjectId()).append("_").append(param.getObjectId());

        if (StringUtils.isNotBlank(param.getStartTime())) {
            sql.append(" where time>=").append(param.getStartTime());
        }
        if (StringUtils.isNotBlank(param.getEndTime())) {
            sql.append(" and time<=").append(param.getEndTime());
        }
        return processingData(sql);
    }


    /**
     * 查询数据
     *
     * @param param
     * @return
     */
    public List<Map<String, String>> queryData(InfluxDBQueryParam param) {
        processingParam(param);
        // 拼接sql
        StringBuffer sql = new StringBuffer();
        sql.append("select ");

        // 点位
        if (param.getQueryType() == 1) {
            if (param.getPointList() != null && param.getPointList().size() > 0) {
                param.getPointList().forEach(point -> sql.append("LAST(").append(point).append(") as ").append(point).append(","));
                //去掉最后的,
                sql.deleteCharAt(sql.length() - 1);
            } else if (StringUtils.isNotBlank(param.getPoint())) {
                sql.append("LAST(").append(param.getPoint()).append(") as ").append(param.getPoint());
            } else {
                sql.append("LAST(*)");
            }
        } else if (param.getQueryType() == 0) {
            if (param.getPointList() != null && param.getPointList().size() > 0) {
                param.getPointList().forEach(point -> sql.append(point).append(","));
                //去掉最后的,
                sql.deleteCharAt(sql.length() - 1);
            } else if (StringUtils.isNotBlank(param.getPoint())) {
                sql.append(param.getPoint());
            } else {
                sql.append("*");
            }
        }

        sql.append(" from ").append(param.getProjectId()).append("_").append(param.getObjectId());
        sql.append(" where time>=").append(param.getStartTime());
        sql.append(" and time<=").append(param.getEndTime());

        if (param.getQueryType() == 1) {
            sql.append(" group by time(").append(param.getAvgTimeType()).append(") ");
            if (param.getFillType() == 1) {
                sql.append(" FILL(0)");
            } else if (param.getFillType() == 2) {
                sql.append(" FILL(previous)");
            }
        }

        sql.append(" order by time ").append(param.getSortWay());
        return processingData(param, sql);
    }


    /**
     * 分页查询数据
     *
     * @param param
     * @return
     */
    public Map<String, Object> queryDataPage(InfluxDBQueryPageParam param) {
        processingParam(param);
        // 拼接sql
        StringBuffer sql = new StringBuffer();
        sql.append("select ");
        // 点位
        if (param.getQueryType() == 1) {
            if (param.getPointList() != null && param.getPointList().size() > 0) {
                param.getPointList().forEach(point -> sql.append("LAST(").append(point).append(") as ").append(point).append(","));
                //去掉最后的,
                sql.deleteCharAt(sql.length() - 1);
            } else if (StringUtils.isNotBlank(param.getPoint())) {
                sql.append("LAST(").append(param.getPoint()).append(") as ").append(param.getPoint());
            } else {
                sql.append("LAST(*)");
            }
        } else if (param.getQueryType() == 0) {
            if (param.getPointList() != null && param.getPointList().size() > 0) {
                param.getPointList().forEach(point -> sql.append(point).append(","));
                //去掉最后的,
                sql.deleteCharAt(sql.length() - 1);
            } else if (StringUtils.isNotBlank(param.getPoint())) {
                sql.append(param.getPoint());
            } else {
                sql.append("*");
            }
        }

        sql.append(" from ").append(param.getProjectId()).append("_").append(param.getObjectId());
        sql.append(" where time>=").append(param.getStartTime());
        sql.append(" and time<=").append(param.getEndTime());

        if (param.getQueryType() == 1) {
            sql.append(" group by time(").append(param.getAvgTimeType()).append(") ");

            if (param.getFillType() == 1) {
                sql.append(" FILL(0)");
            } else if (param.getFillType() == 2) {
                sql.append(" FILL(previous)");
            }
        }

        sql.append(" order by time ").append(param.getSortWay());
        sql.append(" limit ").append(param.getPageSize()).append(" offset ").append((param.getPageNumber() - 1) * param.getPageSize());

        Map<String, Object> res = new HashMap<>(16);
        //加入返回分页参数
        res.put("pageSize", param.getPageSize());
        res.put("pageNumber", param.getPageNumber());
        List<Map<String, String>> resList = processingData(param, sql);
        res.put("list", resList);
        res.put("total", resList.size());
        return res;
    }


    /**
     * 查询平均数
     *
     * @param param
     * @return
     */
    public List<Map<String, String>> queryDataAvgGroupByTime(InfluxDBQueryParam param) {
        processingParam(param);
        // 拼接sql
        StringBuffer sql = new StringBuffer();
        sql.append("select ");

        if (param.getPointList() != null && param.getPointList().size() > 0) {
            param.getPointList().forEach(point -> sql.append("MEAN(\"").append(point).append("\") as ").append(point).append(","));
            //去掉最后的,
            sql.deleteCharAt(sql.length() - 1);
        } else if (StringUtils.isNotBlank(param.getPoint())) {
            sql.append("MEAN(\"").append(param.getPoint()).append("\") as ").append(param.getPoint());
        } else {
            sql.append("MEAN(*)");
        }
        sql.append(" from ").append(param.getProjectId()).append("_").append(param.getObjectId());
        sql.append(" where time>=").append(param.getStartTime());
        sql.append(" and time<=").append(param.getEndTime());
        sql.append(" group by time(").append(param.getAvgTimeType()).append(") ");
        if (param.getFillType() == 1) {
            sql.append(" FILL(0)");
        } else if (param.getFillType() == 2) {
            sql.append(" FILL(previous)");
        }
        sql.append(" order by time ").append(param.getSortWay());

        return processingData(param, sql);
    }

    /**
     * 查询平均数按tags
     * @param param
     * @return
     */
    public List<Map<String, String>> queryDataAvgGroupByTimeByTag(InfluxDBQueryParam param) {
        processingParam(param);
        // 拼接sql
        StringBuffer sql = new StringBuffer();
        sql.append("select ");

        if (param.getPointList() != null && param.getPointList().size() > 0) {
            param.getPointList().forEach(point -> sql.append("MEAN(\"").append(point).append("\") as ").append(point).append(","));
            //去掉最后的,
            sql.deleteCharAt(sql.length() - 1);
        } else if (StringUtils.isNotBlank(param.getPoint())) {
            sql.append("MEAN(\"").append(param.getPoint()).append("\") as ").append(param.getPoint());
        } else {
            sql.append("MEAN(*)");
        }
        sql.append(" from ").append(param.getProjectId()).append("_").append(param.getObjectId());
        sql.append(" where time>=").append(param.getStartTime());
        sql.append(" and time<=").append(param.getEndTime());
        sql.append(" and classCode=").append(param.getTag());
        sql.append(" group by time(").append(param.getAvgTimeType()).append(") ");
        if (param.getFillType() == 1) {
            sql.append(" FILL(0)");
        } else if (param.getFillType() == 2) {
            sql.append(" FILL(previous)");
        }
        sql.append(" order by time ").append(param.getSortWay());

        log.warn("操作sql----{}", sql);
        return processingData(param, sql);
    }


    /**
     * 查询最新数据按tags
     *
     * @param param
     * @return
     */
    public List<Map<String, String>> queryTempLastDataGroupByTag(InfluxDBQueryParam param) {
        processingParam(param);
        // 拼接sql
        StringBuffer sql = new StringBuffer();
        sql.append("select ").append(param.getTag()).append(",");
        sql.append(" last(").append(param.getPoint()).append(") as ").append(param.getPoint());
        sql.append(" from ").append(param.getProjectId()).append("_").append(param.getObjectId());
        sql.append(" where time>=").append(param.getStartTime());
        sql.append(" and time<=").append(param.getEndTime());
        sql.append(" group by ").append(param.getTag());
        return processingData(param, sql);
    }


    /**
     * 查询数据列数
     *
     * @param param
     * @return
     */
    public Integer queryColumnCount(InfluxDBQueryParam param) {
        processingParam(param);
        // 拼接sql
        StringBuffer sql = new StringBuffer();
        sql.append("select ");
        if (param.getPointList() == null || param.getPointList().size() == 0) {
            return 0;
        }
        param.getPointList().forEach(point -> sql.append("LAST(").append(point).append(") as ").append(point).append(","));
        //去掉最后的,
        sql.deleteCharAt(sql.length() - 1);
        sql.append(" from ").append(param.getProjectId()).append("_").append(param.getObjectId());
        sql.append(" where time>=").append(param.getStartTime());
        sql.append(" and time<=").append(param.getEndTime());
        //log.warn("操作sql----{}", sql);
        List<String> list = influxDBTemplate.queryColumn(sql.toString());
        //需要减去time字段，所以减去1
        return list.size() == 0 ? 0 : list.size() - 1;
    }

    /**
     * @Description:根据设备点位批量查询实时值
     */
    public List<ProjectPointDto> findDevicePointList(ProjectDeviceDto projectDeviceDto) {
        //加入多线程查询
        List<ProjectPointDto> list = projectDeviceDto.getData();
        List<ProjectPointDto> synchronizedList = Collections.synchronizedList(list);
        try {
            CompletableFuture.allOf(synchronizedList.stream()
                    .map(pointDto -> CompletableFuture.runAsync(() -> {
                        InfluxDBQueryParam param = new InfluxDBQueryParam();
                        param.setProjectId(projectDeviceDto.getProjectId());
                        param.setPoint(pointDto.getInfoCode());
                        param.setObjectId(pointDto.getObjectId());
                        processingParam(param);

                        StringBuffer sql = new StringBuffer();
                        sql.append("select ");
                        sql.append("LAST(").append(param.getPoint()).append(") as ").append(param.getPoint());
                        sql.append(" from ").append(param.getProjectId()).append("_").append(param.getObjectId());
                        sql.append(" where time>=").append(param.getStartTime());
                        sql.append(" and time<=").append(param.getEndTime());

                        List<Map<String, String>> data = processingData(param, sql);
                        if (data.size() > 0) {
                            pointDto.setData(Float.parseFloat(data.get(0).get(param.getPoint())));
                        }
                    }, influxDBQueryExecutor)).toArray(CompletableFuture[]::new)).join();
        } catch (Exception e) {
            log.error("根据设备点位批量查询实时值出现异常", e);
        }
        return synchronizedList;
    }


    /**
     * 查询数据操作
     *
     * @param StringBuffer
     * @return
     */
    private List<Map<String, String>> processingData(StringBuffer StringBuffer) {
        String sql = StringBuffer.toString();
        return influxDBTemplate.queryData(sql);
    }


    /**
     * 查询数据操作
     *
     * @param param
     * @param StringBuffer
     * @return
     */
    private List<Map<String, String>> processingData(InfluxDBQueryParam param, StringBuffer StringBuffer) {
        String sql = StringBuffer.toString();
        //log.warn("操作sql----{}", sql);
        List<Map<String, String>> resData = influxDBTemplate.queryData(sql);
        if (resData == null || resData.size() == 0) {
            return new ArrayList<>();
        }
        //处理返回时间格式
        if (param.getResultTimeType() == 0) {
            DateTimeFormatter formatter = DateTimeFormatter.ISO_ZONED_DATE_TIME.withZone(ZoneId.of("Asia/Shanghai"));
            for (Map<String, String> resDatum : resData) {
                // 使用 DateTimeFormatter 解析字符串为 ZonedDateTime
                ZonedDateTime zonedDateTime = ZonedDateTime.parse(resDatum.get("time"), formatter);
                // 将 ZonedDateTime 转换为 Instant
                Instant instant = zonedDateTime.toInstant();
                long time = instant.toEpochMilli();
                resDatum.put("time", String.valueOf(time));
            }
        } else if (param.getResultTimeType() == 1) {
            for (Map<String, String> resDatum : resData) {
                resDatum.put("time", resDatum.get("time").replace("T", " ").replace("Z", ""));
            }
        }

        //使用函数操作全部列时，列名会带上前缀如：mean_tempOutI，last_tempOutI 需要去掉
        for (Map<String, String> resDatum : resData) {
            List<String> keysToRemove = new ArrayList<>();
            Map<String, String> newEntries = new HashMap<>(16);

            for (String key : resDatum.keySet()) {
                if (key.contains("mean_") || key.contains("last_")) {
                    String[] split = key.split("_");
                    newEntries.put(split[1], resDatum.get(key));
                    keysToRemove.add(key);
                }
            }
            // 添加新键值对并删除旧键
            resDatum.putAll(newEntries);
            for (String key : keysToRemove) {
                resDatum.remove(key);
            }
        }
        return resData;
    }

    /**
     * 处理参数
     *
     * @param param
     */
    private void processingParam(InfluxDBQueryParam param) {
        // 定义日期时间格式
        LocalDateTime now = LocalDateTime.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMddHHmm");
        String formattedDateTime = now.format(formatter);

        // 默认开始时间为-10m
        if (StringUtils.isEmpty(param.getStartTime())) {
            param.setStartTime(now.minusMinutes(10).format(formatter));
        }
        //yyyy-MM-ddTHH:mm:00Z
        param.setStartTime(param.getStartTime().substring(0, 4) + "-" + param.getStartTime().substring(4, 6) + "-" + param.getStartTime().substring(6, 8) + "T" + param.getStartTime().substring(8, 10) + ":" + param.getStartTime().substring(10, 12) + ":00Z");
        //加上''
        param.setStartTime("'" + param.getStartTime() + "'");
        // 默认结束时间为当前时间
        if (StringUtils.isEmpty(param.getEndTime()) || Long.parseLong(param.getEndTime()) > Long.parseLong(formattedDateTime + "00")) {
            param.setEndTime(formattedDateTime);
        }
        //转换为yyyy-MM-ddTHH:mm:00Z
        param.setEndTime(param.getEndTime().substring(0, 4) + "-" + param.getEndTime().substring(4, 6) + "-" + param.getEndTime().substring(6, 8) + "T" + param.getEndTime().substring(8, 10) + ":" + param.getEndTime().substring(10, 12) + ":00Z");
        param.setEndTime("'" + param.getEndTime() + "'");
    }
}
