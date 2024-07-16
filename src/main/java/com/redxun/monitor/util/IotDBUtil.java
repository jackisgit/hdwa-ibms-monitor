package com.redxun.monitor.util;

import cn.hutool.core.collection.CollectionUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.redxun.core.entity.DmpInParam;
import com.redxun.core.entity.DmpResult;
import com.redxun.core.entity.ProjectDeviceDto;
import com.redxun.core.entity.ProjectPointDto;
import com.redxun.core.feign.DmpFeignClient;
import com.redxun.monitor.config.IotdbConfig;
import com.redxun.monitor.constants.DataConstant;
import com.redxun.monitor.core.dto.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.apache.iotdb.isession.IDataIterator;
import org.apache.iotdb.rpc.IoTDBConnectionException;
import org.apache.iotdb.rpc.StatementExecutionException;
import org.apache.iotdb.session.pool.SessionDataSetWrapper;
import org.apache.iotdb.session.pool.SessionPool;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class IotDBUtil {

    @Autowired
    IotdbConfig iotdbConfig;

    @Autowired
    private DmpFeignClient dmpFeignClient;

    private final static Logger logger = LoggerFactory.getLogger(IotDBUtil.class);


    public List<Map<String, String>> queryData(String sql, ReportFormDataDTO equipListRequestDto) {
        Map<String, String> property2Meter = equipListRequestDto.getProperty2Meter();
        String projectId = equipListRequestDto.getProjectId();
        String deviceId = equipListRequestDto.getObjectId();
        String classCode = equipListRequestDto.getClassCode();
        Map<String, JSONArray> funcidMap = queryFuncId(projectId, classCode);
        SessionDataSetWrapper sessionDataSetWrapper = null;
        List<Map<String, String>> list = new ArrayList<>();
        SessionPool sessionPool = iotdbConfig.getSessionPool();
        try {
            logger.info("查询sql语句为" + sql);
            sessionDataSetWrapper = sessionPool.executeQueryStatement(sql);
            List<String> columnNames = sessionDataSetWrapper.getColumnNames();
            IDataIterator iterator = sessionDataSetWrapper.iterator();
            while (iterator.next()) {
                Map<String, String> devicePointsMap = new HashMap<>();
                for (String property : property2Meter.keySet()) {
                    String columnName =
                            DataConstant.IOTDB_ROOT + "."
                                    + DataConstant.IOTDB_GROUP + "."
                                    + projectId + "."
                                    + deviceId + "."
                                    + property;
                    devicePointsMap.put("time", iterator.getString("Time"));
                    if (columnNames.contains(columnName)) {
                        String value = iterator.getString(columnName);
                        if (StringUtils.isNotBlank(value)) {
                            value = translateValue(property, value, funcidMap);
                        }
                        devicePointsMap.put(property, value);
                    } else {
                        devicePointsMap.put(property, null);
                    }
                }
                list.add(devicePointsMap);
            }
        } catch (IoTDBConnectionException e) {
            e.printStackTrace();
        } catch (StatementExecutionException e) {
            e.printStackTrace();
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            sessionDataSetWrapper.close();
        }
        return list;
    }


    public List<Map<String, String>> queryDataOriginal(String sql, ReportFormDataDTO equipListRequestDto) {
        Map<String, String> property2Meter = equipListRequestDto.getProperty2Meter();
        String projectId = equipListRequestDto.getProjectId();
        String deviceId = equipListRequestDto.getObjectId();
        String classCode = equipListRequestDto.getClassCode();
        SessionDataSetWrapper sessionDataSetWrapper = null;
        List<Map<String, String>> list = new ArrayList<>();
        SessionPool sessionPool = iotdbConfig.getSessionPool();
        try {
            logger.info("查询sql语句为" + sql);
            sessionDataSetWrapper = sessionPool.executeQueryStatement(sql);
            List<String> columnNames = sessionDataSetWrapper.getColumnNames();
            IDataIterator iterator = sessionDataSetWrapper.iterator();
            while (iterator.next()) {
                Map<String, String> devicePointsMap = new HashMap<>();
                for (String property : property2Meter.keySet()) {
                    String columnName =
                            DataConstant.IOTDB_ROOT + "."
                                    + DataConstant.IOTDB_GROUP + "."
                                    + projectId + "."
                                    + deviceId + "."
                                    + property;
                    devicePointsMap.put("time", iterator.getString("Time"));
                    if (columnNames.contains(columnName)) {
                        String value = iterator.getString(columnName);
                        devicePointsMap.put(property, value);
                    } else {
                        devicePointsMap.put(property, null);
                    }
                }
                list.add(devicePointsMap);
            }
        } catch (IoTDBConnectionException e) {
            e.printStackTrace();
        } catch (StatementExecutionException e) {
            e.printStackTrace();
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            sessionDataSetWrapper.close();
        }
        return list;
    }

    public List<Map<String, String>> queryGroupByData(String sql, ReportFormDataDTO equipListRequestDto) {
        Map<String, String> property2Meter = equipListRequestDto.getProperty2Meter();
        String projectId = equipListRequestDto.getProjectId();
        String classCode = equipListRequestDto.getClassCode();
        Map<String, JSONArray> funcidMap = queryFuncId(projectId, classCode);
        SessionDataSetWrapper sessionDataSetWrapper = null;
        List<Map<String, String>> list = new ArrayList<>();
        SessionPool sessionPool = iotdbConfig.getSessionPool();

        try {
            logger.info("查询sql语句为" + sql);
            sessionDataSetWrapper = sessionPool.executeQueryStatement(sql);
            List<String> columnNames = sessionDataSetWrapper.getColumnNames();
            IDataIterator iterator = sessionDataSetWrapper.iterator();
            while (iterator.next()) {
                Map<String, String> devicePointsMap = new HashMap<>();
                for (String property : property2Meter.keySet()) {
                    String columnName = property;
                    if (columnNames.contains(columnName)) {
                        String value = iterator.getString(columnName);
                        if (StringUtils.isNotBlank(value)) {
                            value = translateValue(property, value, funcidMap);
                        }
                        devicePointsMap.put(property, value);
                    } else {
                        devicePointsMap.put(property, null);
                    }
                }
                devicePointsMap.put("time", iterator.getString("Time"));
                list.add(devicePointsMap);
            }
        } catch (IoTDBConnectionException e) {
            e.printStackTrace();
        } catch (StatementExecutionException e) {
            e.printStackTrace();
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            sessionDataSetWrapper.close();
        }
        return list;
    }

    public JSONObject queryCurveAvgData(List<String> sqlList, QueryReportHistoryCurveAvgDTO queryReportHistoryCurveDto) {
        SessionDataSetWrapper sessionDataSetWrapper = null;
        String property = queryReportHistoryCurveDto.getProperty();
        JSONObject jsonObject = new JSONObject();
        SessionPool sessionPool = iotdbConfig.getSessionPool();
        for (String sql : sqlList) {
            try {
                List<Map<String, String>> list = new ArrayList<>();
                logger.info("查询sql语句为" + sql);
                //获取楼层ID
                String floorId = getFloorId(sql);
                sessionDataSetWrapper = sessionPool.executeQueryStatement(sql);
                List<String> columnNames = sessionDataSetWrapper.getColumnNames();
                IDataIterator iterator = sessionDataSetWrapper.iterator();
                while (iterator.next()) {
                    String columnName = queryReportHistoryCurveDto.getProperty();
                    Map<String, String> devicePointsMap = new HashMap<>();
                    devicePointsMap.put("time", iterator.getString("Time"));
                    if (columnNames.contains(columnName)) {
                        String value = iterator.getString(columnName);
                        if (StringUtils.isBlank(value)) {
                            value = "0";
                        }
                        devicePointsMap.put(property, value);
                    } else {
                        devicePointsMap.put(property, "0");
                    }
                    list.add(devicePointsMap);
                }
                jsonObject.put(floorId, list);
                sessionDataSetWrapper.close();
            } catch (IoTDBConnectionException e) {
                e.printStackTrace();
            } catch (StatementExecutionException e) {
                e.printStackTrace();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return jsonObject;
    }

    public List<TemperatureControlDTO> queryAvgTempData(List<String> sqlList, Map<String, String> floorMap) {
        SessionDataSetWrapper sessionDataSetWrapper = null;
        SessionPool sessionPool = iotdbConfig.getSessionPool();
        List<TemperatureControlDTO> temperatureList = new ArrayList<>();
        for (String sql : sqlList) {
            try {
                logger.info("查询sql语句为" + sql);
                //获取楼层ID
                String floorId = getFloorId(sql);
                sessionDataSetWrapper = sessionPool.executeQueryStatement(sql);
                IDataIterator iterator = sessionDataSetWrapper.iterator();
                BigDecimal sum = new BigDecimal(0);
                BigDecimal count = new BigDecimal(0);
                while (iterator.next()) {
                    String value = iterator.getString("Value");
                    BigDecimal valueBd = new BigDecimal(value);
                    sum = sum.add(valueBd);
                    count = count.add(BigDecimal.ONE);
                }
                if (count.compareTo(BigDecimal.ZERO) != 0 && sum.compareTo(BigDecimal.ZERO) != 0) {
                    MathContext mc = new MathContext(2, RoundingMode.HALF_UP);
                    BigDecimal result = sum.divide(count, mc);
                    TemperatureControlDTO temperature = new TemperatureControlDTO();
                    temperature.setColour(0);
                    temperature.setFloorName(floorMap.get(floorId));
                    temperature.setDataSign(result.doubleValue());
                    temperature.setFloorId(floorId);
                    temperatureList.add(temperature);
                }
                sessionDataSetWrapper.close();
            } catch (IoTDBConnectionException e) {
                e.printStackTrace();
            } catch (StatementExecutionException e) {
                e.printStackTrace();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return temperatureList;
    }

    public List<Map<String, String>> queryHourlyAvgTempData(String sql, String property) {
        SessionDataSetWrapper sessionDataSetWrapper = null;
        SessionPool sessionPool = iotdbConfig.getSessionPool();
        List<Map<String, String>> list = new ArrayList<>();
        try {
            logger.info("查询sql语句为" + sql);
            //获取楼层ID
            sessionDataSetWrapper = sessionPool.executeQueryStatement(sql);
            List<String> columnNames = sessionDataSetWrapper.getColumnNames();
            IDataIterator iterator = sessionDataSetWrapper.iterator();
            while (iterator.next()) {
                Map<String, String> devicePointsMap = new HashMap<>();
                String time = DateConvertUtil.timestampToDateString(iterator.getLong("Time"));
                devicePointsMap.put("time", time);
                if (columnNames.contains(property)) {
                    String value = iterator.getString(property);
                    if (StringUtils.isBlank(value)) {
                        value = "0";
                    }
                    devicePointsMap.put("signData", value);
                } else {
                    devicePointsMap.put("signData", "0");
                }
                list.add(devicePointsMap);
            }
            sessionDataSetWrapper.close();
        } catch (IoTDBConnectionException e) {
            e.printStackTrace();
        } catch (StatementExecutionException e) {
            e.printStackTrace();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<Map<String, String>> queryCurveData(String sql, QueryReportHistoryCurveDTO queryReportHistoryCurveDto) {
        SessionDataSetWrapper sessionDataSetWrapper = null;
        String property = queryReportHistoryCurveDto.getProperty();
        List<Map<String, String>> list = new ArrayList<>();
        SessionPool sessionPool = iotdbConfig.getSessionPool();
        try {
            logger.info("查询sql语句为" + sql);
            sessionDataSetWrapper = sessionPool.executeQueryStatement(sql);
            List<String> columnNames = sessionDataSetWrapper.getColumnNames();
            IDataIterator iterator = sessionDataSetWrapper.iterator();
            while (iterator.next()) {
                Map<String, String> devicePointsMap = new HashMap<>();
                String columnName = queryReportHistoryCurveDto.getProperty();
                devicePointsMap.put("time", iterator.getString("Time"));
                if (columnNames.contains(columnName)) {
                    String value = iterator.getString(columnName);
                    if (StringUtils.isBlank(value)) {
                        value = "0";
                    }
                    devicePointsMap.put(property, value);
                } else {
                    devicePointsMap.put(property, "0");
                }
                list.add(devicePointsMap);
            }
        } catch (IoTDBConnectionException e) {
            e.printStackTrace();
        } catch (StatementExecutionException e) {
            e.printStackTrace();
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            sessionDataSetWrapper.close();
        }
        return list;
    }


    public List<Map<String, String>> queryListPlaybackData(List<Map<String, String>> listSqlMap, QueryReportListPlaybackDTO queryReportHistoryCurveDto) {
        SessionDataSetWrapper sessionDataSetWrapper;
        List<Map<String, String>> resultList = new ArrayList<>();
        SessionPool sessionPool = iotdbConfig.getSessionPool();
        String projectId = queryReportHistoryCurveDto.getProjectId();
        try {
            for (Map<String, String> sqlMap : listSqlMap) {
                Map<String, JSONArray> funcidMap = queryFuncId(projectId, sqlMap.get("classCode"));
                String sql = sqlMap.get("sql");
                logger.info("查询sql语句为" + sql);
                sessionDataSetWrapper = sessionPool.executeQueryStatement(sql);
                List<String> columnNames = sessionDataSetWrapper.getColumnNames();
                IDataIterator iterator = sessionDataSetWrapper.iterator();
                String eqAndProperty = sqlMap.get(sql);
                String[] split = eqAndProperty.split("&");
                String property = split[1];
                Map<String, String> devicePointsMap = new HashMap<>();
                while (iterator.next()) {
                    String value = "0";
                    if (columnNames.contains(property)) {
                        value = iterator.getString(property);
                        if (StringUtils.isBlank(value)) {
                            value = "0";
                        }
                        if (StringUtils.isNotBlank(value)) {
                            value = translateValue(property, value, funcidMap);
                        }
                    } else {
                        devicePointsMap.put(iterator.getString("Time"), "0");
                    }
                    devicePointsMap.put(iterator.getString("Time"), value);
                }
                resultList.add(devicePointsMap);
                sessionDataSetWrapper.close();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return resultList;
    }


    public List<String> assemblingCurveAvgSql(QueryReportHistoryCurveAvgDTO queryReportHistoryCurveDto) throws ParseException {
        List<String> sqlList = new ArrayList<>();
        String projectId = queryReportHistoryCurveDto.getProjectId();
        String property = queryReportHistoryCurveDto.getProperty();
        String classCode = queryReportHistoryCurveDto.getClassCode();
        List<String> floorObject = queryReportHistoryCurveDto.getFloorObject();
        Long sameTime = ConvertUtil.getSameDayTime();
        Long nowTime = ConvertUtil.geNowDayTime();
        DmpInParam dmpInParam = new DmpInParam();
        dmpInParam.setProjectId(projectId);
        JSONObject object = new JSONObject();
        object.put("classCode", classCode);
        for (String floorId : floorObject) {
            //查看当前楼层下是否还有对应的设备
            object.put("floorId", floorId);
            JSONObject criteria = new JSONObject();
            criteria.put("criteria", object);
            dmpInParam.setCondition(criteria);
            DmpResult<JSONArray> data = dmpFeignClient.listObjectDataFeign(dmpInParam);
            if (data.getData().size() == 0) {
                continue;
            }

            StringBuffer sql = new StringBuffer("select ");
            sql.append("AVG(");
            sql.append(property);
            sql.append(")");
            sql.append("as ").append(property);
            sql.append(" from ");
            sql.append(DataConstant.IOTDB_ROOT).append(".");
            sql.append(DataConstant.IOTDB_GROUP).append(".");
            sql.append(projectId).append(".");
            sql.append(classCode).append(".");
            sql.append(floorId).append(".* ");
            sql.append("group by ([");
            sql.append(sameTime);
            sql.append(",");
            sql.append(nowTime);
            sql.append("),15m),level = 4");
            sqlList.add(sql.toString());
        }
        return sqlList;
    }

    public List<String> assemblingAvgTempSql(String projectId, String property, String classCode, Map<String, String> floorMap) throws ParseException {
        List<String> sqlList = new ArrayList<>();
        for (String floorId : floorMap.keySet()) {
            StringBuffer sql = new StringBuffer("select ");
            sql.append("last(");
            sql.append(property);
            sql.append(")");
            sql.append(" from ");
            sql.append(DataConstant.IOTDB_ROOT).append(".");
            sql.append(DataConstant.IOTDB_GROUP).append(".");
            sql.append(projectId).append(".");
            sql.append(classCode).append(".");
            sql.append(floorId).append(".* ");
            sqlList.add(sql.toString());
        }
        return sqlList;
    }

    public String assemblingHourlyAvgTempSql(String projectId, String property, String classCode, String floorId) throws ParseException {
        Long sameTime = ConvertUtil.getSameDayTime();
        Long nowTime = ConvertUtil.geNowDayTime();
        StringBuffer sql = new StringBuffer("select ");
        sql.append("AVG(");
        sql.append(property);
        sql.append(")");
        sql.append("as ").append(property);
        sql.append(" from ");
        sql.append(DataConstant.IOTDB_ROOT).append(".");
        sql.append(DataConstant.IOTDB_GROUP).append(".");
        sql.append(projectId).append(".");
        sql.append(classCode).append(".");
        sql.append(floorId).append(".* ");
        sql.append("group by ([");
        sql.append(sameTime);
        sql.append(",");
        sql.append(nowTime);
        sql.append("),15m),level = 4");
        return sql.toString();
    }

    public String assemblingCurveSql(QueryReportHistoryCurveDTO queryReportHistoryCurveDto) throws ParseException {
        String projectId = queryReportHistoryCurveDto.getProjectId();
        String property = queryReportHistoryCurveDto.getProperty();
        String objectId = queryReportHistoryCurveDto.getObjectId();
        Long startTime = queryReportHistoryCurveDto.getStartTime();
        Long endTime = queryReportHistoryCurveDto.getEndTime();
        StringBuffer sql = new StringBuffer("select ");
        sql.append(property);
        sql.append(" as ").append(property);
        sql.append(" from ");
        sql.append(DataConstant.IOTDB_ROOT).append(".");
        sql.append(DataConstant.IOTDB_GROUP).append(".");
        sql.append(projectId).append(".");
        sql.append(objectId);
        if (startTime != null && endTime != null) {
            sql.append(" where ");
            sql.append("time>=");
            sql.append(startTime);
            sql.append(" and time<=");
            sql.append(endTime);
        }
        return sql.toString();
    }

    public List<Map<String, String>> assemblingListPlaybackSql(QueryReportListPlaybackDTO queryReportHistoryCurveDto) {
        String projectId = queryReportHistoryCurveDto.getProjectId();
        List<ReportFormDataDTO> listPlaybackDto = queryReportHistoryCurveDto.getListPlaybackDto();
        String startTime = queryReportHistoryCurveDto.getStartTime();
        String endTime = queryReportHistoryCurveDto.getEndTime();
        List<Map<String, String>> sqlListMap = new ArrayList<>();
        for (ReportFormDataDTO playback : listPlaybackDto) {
            Map<String, String> sqlMap = new HashMap<>();
            String property = playback.getPropertyName();
            String objectId = playback.getObjectId();
            StringBuffer sql = new StringBuffer("select ");
            sql.append(property);
            sql.append(" as ").append(property);
            sql.append(" from ");
            sql.append(DataConstant.IOTDB_ROOT).append(".");
            sql.append(DataConstant.IOTDB_GROUP).append(".");
            sql.append(projectId).append(".");
            sql.append(objectId);
            if (StringUtils.isNotBlank(startTime) && StringUtils.isNotBlank(endTime)) {
                sql.append(" where ");
                sql.append("time>=");
                sql.append(startTime);
                sql.append(" and time<=");
                sql.append(endTime);
            }
            sqlMap.put(sql.toString(), objectId + "&" + property);
            sqlMap.put("sql", sql.toString());
            sqlMap.put("objectId", objectId + "&" + property);
            sqlMap.put("classCode", playback.getClassCode());
            sqlListMap.add(sqlMap);
        }
        return sqlListMap;
    }

    public String assemblingQuerySql(ReportFormDataDTO equipListRequestDto) {
        String startTime = equipListRequestDto.getStartTime();
        String endTime = equipListRequestDto.getEndTime();
        String projectId = equipListRequestDto.getProjectId();
        String deviceId = equipListRequestDto.getObjectId();
        String sort = equipListRequestDto.getSort();
        Map<String, String> property2Meter = equipListRequestDto.getProperty2Meter();
        String column = ConvertUtil.mapConvertString(property2Meter);
        startTime = String.valueOf(ConvertUtil.StrFormat2Millis(startTime, "yyyyMMddHHmmss"));
        endTime = String.valueOf(ConvertUtil.StrFormat2Millis(endTime, "yyyyMMddHHmmss"));
        StringBuffer sql = new StringBuffer("select ");
        sql.append(column);
        sql.append(" from root.wanda.");
        sql.append(projectId);
        sql.append(".");
        sql.append(deviceId);
        if (StringUtils.isNotBlank(startTime) && StringUtils.isNotBlank(endTime)) {
            sql.append(" where ");
            sql.append("time>=");
            sql.append(startTime);
            sql.append(" and time<=");
            sql.append(endTime);
        }
        if (StringUtils.isNotEmpty(sort)) {
            sql.append(" order by time ");
            sql.append(sort);
        }
        return sql.toString();
    }


    public String assemblingGroupByQuerySql(ReportFormDataDTO equipListRequestDto) {
        String startTime = equipListRequestDto.getStartTime();
        String endTime = equipListRequestDto.getEndTime();
        String projectId = equipListRequestDto.getProjectId();
        String deviceId = equipListRequestDto.getObjectId();
        String period = equipListRequestDto.getPeriod();
        String sort = equipListRequestDto.getSort();
        Map<String, String> property2Meter = equipListRequestDto.getProperty2Meter();
        String column = ConvertUtil.mapConvertGroupByString(property2Meter);
        startTime = String.valueOf(ConvertUtil.StrFormat2Millis(startTime, "yyyyMMddHHmmss"));
        endTime = String.valueOf(ConvertUtil.StrFormat2Millis(endTime, "yyyyMMddHHmmss"));
        StringBuffer sql = new StringBuffer("select ");
        sql.append(column);
        sql.append(" from root.wanda.");
        sql.append(projectId);
        sql.append(".");
        sql.append(deviceId);
        if (StringUtils.isNotBlank(startTime) && StringUtils.isNotBlank(endTime)) {
            sql.append(" group by([ ");
            sql.append(startTime);
            sql.append(" ,");
            if (Long.parseLong(endTime) > System.currentTimeMillis()) {
                sql.append(System.currentTimeMillis());
            } else {
                sql.append(endTime);
            }
            sql.append("),");
            sql.append(period);
            sql.append(") ");
        }
        if (StringUtils.isNotEmpty(sort)) {
            sql.append(" order by time ");
            sql.append(sort);
        }
        return sql.toString();
    }


    /**
     * 切割楼层ID
     *
     * @param sql
     * @return
     */
    public String getFloorId(String sql) {
        String[] split = sql.split("\\.");
        String floorId = "";
        if (split.length == 6) {
            floorId = split[4];
        }
        return floorId;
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

    /***
     * 将0 1转换为对应的中文状态 例如：在线状态 1-转-在线 0-转-离线
     * @param property
     * @return
     */
    public String translateValue(String property, String value, Map<String, JSONArray> funcidMap) {
        JSONArray array = funcidMap.get(property);
        if (array != null) {
            for (Object object : array) {
                Map<String, String> map = JSONObject.parseObject(JSONObject.toJSONString(object), Map.class);
                if (map.get("code").equals(value.substring(0, value.length() - 2))) {
                    return map.get("name");
                }
            }
        }
        return value;
    }

    public String assemblingDmpSql(String deviceId, List<String> property) {
        long nowTime = System.currentTimeMillis() - 3600;
        String column = String.join(",", property);
        StringBuffer sql = new StringBuffer("select last ");
        sql.append(column);
        sql.append(" from ");
        sql.append(deviceId);
        sql.append(" where ");
        sql.append(" time>= ");
        sql.append(nowTime);
        return sql.toString();
    }

    public Integer queryDmpData(String deviceId, List<String> property) {
        String sql = assemblingDmpSql(deviceId, property);
        SessionPool sessionPool = iotdbConfig.getSessionPool();
        try (SessionDataSetWrapper sessionDataSetWrapper = sessionPool.executeQueryStatement(sql)) {
            List<String> columnNames = sessionDataSetWrapper.getColumnNames();
            if (CollectionUtil.isNotEmpty(columnNames)) {
                return columnNames.size();
            }
        } catch (Exception e) {
            log.error("查询dmp点位出现异常", e);
        }
        return 0;
    }

    /**
     * @param projectDeviceDto
     * @return java.util.List<com.redxun.datacenter.dto.ProjectPointDto>
     * @Description:根据设备点位批量查询实时值
     * @author cgd
     * @date 2023/8/14 7:25 PM
     */
    public List<ProjectPointDto> findDevicePointList(ProjectDeviceDto projectDeviceDto) {
        List<String> pathList = new ArrayList<>();
        String pointPre = "root.wanda." + projectDeviceDto.getProjectId() + ".";
        for (ProjectPointDto pointDto : projectDeviceDto.getData()) {
            String path = pointPre + pointDto.getObjectId() + "." + pointDto.getInfoCode();
            pathList.add(path);
            pointDto.setPath(path);
        }
        try (SessionDataSetWrapper sessionDataSetWrapper = iotdbConfig.getSessionPool().executeLastDataQuery(pathList)) {
            if (sessionDataSetWrapper == null) {
                log.info("未获取到iotdb连接");
                return new ArrayList<>();
            }
            IDataIterator iterator = sessionDataSetWrapper.iterator();
            while (iterator.next()) {
                for (ProjectPointDto pointDto : projectDeviceDto.getData()) {
                    if (pointDto.getPath().equals(iterator.getString("Timeseries"))) {
                        pointDto.setData(Float.parseFloat(iterator.getString("Value")));
                        break;
                    }
                }
            }
        } catch (Exception e) {
            log.error("根据设备点位批量查询实时值出现异常", e);
        }
        return projectDeviceDto.getData();
    }


}