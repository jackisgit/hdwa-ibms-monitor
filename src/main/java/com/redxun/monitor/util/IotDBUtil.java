package com.redxun.monitor.util;


import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.redxun.monitor.config.IotdbConfig;
import com.redxun.monitor.constants.DataConstant;
import com.redxun.monitor.core.dto.ReportFormDataDto;
import io.swagger.models.auth.In;
import org.apache.commons.lang.StringUtils;
import org.apache.iotdb.isession.IDataIterator;
import org.apache.iotdb.rpc.IoTDBConnectionException;
import org.apache.iotdb.rpc.StatementExecutionException;
import org.apache.iotdb.session.SessionDataSet;
import org.apache.iotdb.session.pool.SessionDataSetWrapper;
import org.apache.iotdb.session.pool.SessionPool;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.text.ParseException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class IotDBUtil {

    @Autowired
    IotdbConfig iotdbConfig;
    


    private String groupCode = "WD";

    private final static Logger logger = LoggerFactory.getLogger(IotDBUtil.class);

    public List<Map<String, String>> queryData(String sql, ReportFormDataDto equipListRequestDto) {
        Map<String, String> property2Meter = equipListRequestDto.getProperty2Meter();
        String projectId = equipListRequestDto.getProjectId();
        String deviceId = equipListRequestDto.getObjectId();
        //TODO 通过projectId, classCode获取点位信息
        Map<String, JSONArray> funcidMap = new HashMap<>() ;// queryFuncId(projectId, classCode);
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





    public List<Map<String, String>> queryDataOriginal(String sql, ReportFormDataDto equipListRequestDto) {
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

    public List<Map<String, String>> queryGroupByData(String sql, ReportFormDataDto equipListRequestDto) {
        Map<String, String> property2Meter = equipListRequestDto.getProperty2Meter();
        String projectId = equipListRequestDto.getProjectId();
        String classCode = equipListRequestDto.getClassCode();
        //TODO 通过projectId, classCode获取点位信息
        Map<String, JSONArray> funcidMap = new HashMap<>() ;// queryFuncId(projectId, classCode);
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
                //空值过滤
//                if(ConvertUtil.checkObjAllFieldsIsNull(devicePointsMap)){
//                    continue;
//                }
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

//    public JSONObject queryCurveAvgData(List<String> sqlList, QueryReportHistoryCurveAvgDto queryReportHistoryCurveDto) {
//        SessionDataSetWrapper sessionDataSetWrapper = null;
//        String property = queryReportHistoryCurveDto.getProperty();
//        JSONObject jsonObject = new JSONObject();
//        SessionPool sessionPool = iotdbConfig.getSessionPool();
//        try {
//            for (String sql : sqlList) {
//                List<Map<String, String>> list = new ArrayList<>();
//                logger.info("查询sql语句为" + sql);
//                //获取楼层ID
//                String floorId = getFloorId(sql);
//                sessionDataSetWrapper = sessionPool.executeQueryStatement(sql);
//                List<String> columnNames = sessionDataSetWrapper.getColumnNames();
//                IDataIterator iterator = sessionDataSetWrapper.iterator();
//                while (iterator.next()) {
//                    String columnName = queryReportHistoryCurveDto.getProperty();
//                    Map<String, String> devicePointsMap = new HashMap<>();
//                    devicePointsMap.put("time", iterator.getString("Time"));
//                    if (columnNames.contains(columnName)) {
//                        String value = iterator.getString(columnName);
//                        if (StringUtils.isBlank(value)) {
//                            value = "0";
//                        }
//                        devicePointsMap.put(property, value);
//                    } else {
//                        devicePointsMap.put(property, "0");
//                    }
//                    list.add(devicePointsMap);
//                }
//                jsonObject.put(floorId, list);
//                sessionDataSetWrapper.close();
//            }
//        } catch (IoTDBConnectionException e) {
//            e.printStackTrace();
//        } catch (StatementExecutionException e) {
//            e.printStackTrace();
//        } catch (Exception e) {
//            e.printStackTrace();
//        } finally {
//        }
//        return jsonObject;
//    }
//
//    public List<Map<String, String>> queryCurveData(String sql, QueryReportHistoryCurveDto queryReportHistoryCurveDto) {
//        SessionDataSetWrapper sessionDataSetWrapper = null;
//        String property = queryReportHistoryCurveDto.getProperty();
//        List<Map<String, String>> list = new ArrayList<>();
//        SessionPool sessionPool = iotdbConfig.getSessionPool();
//        try {
//            sessionDataSetWrapper = sessionPool.executeQueryStatement(sql);
//            List<String> columnNames = sessionDataSetWrapper.getColumnNames();
//            IDataIterator iterator = sessionDataSetWrapper.iterator();
//            while (iterator.next()) {
//                Map<String, String> devicePointsMap = new HashMap<>();
//                String columnName = queryReportHistoryCurveDto.getProperty();
//                devicePointsMap.put("time", iterator.getString("Time"));
//                if (columnNames.contains(columnName)) {
//                    String value = iterator.getString(columnName);
//                    if (StringUtils.isBlank(value)) {
//                        value = "0";
//                    }
//                    devicePointsMap.put(property, value);
//                } else {
//                    devicePointsMap.put(property, "0");
//                }
//                list.add(devicePointsMap);
//            }
//        } catch (IoTDBConnectionException e) {
//            e.printStackTrace();
//        } catch (StatementExecutionException e) {
//            e.printStackTrace();
//        } catch (Exception e) {
//            e.printStackTrace();
//        } finally {
//            sessionDataSetWrapper.close();
//        }
//        return list;
//    }
//
//
//    public List<Map<String, String>> queryListPlaybackData(List<Map<String, String>> listSqlMap, QueryReportHistoryListPlaybackDto queryReportHistoryCurveDto) {
//        SessionDataSetWrapper sessionDataSetWrapper = null;
//        List<Map<String, String>> resultList = new ArrayList<>();
//        SessionPool sessionPool = iotdbConfig.getSessionPool();
//        String projectId = queryReportHistoryCurveDto.getProjectId();
//        try {
//            for (Map<String, String> sqlMap : listSqlMap) {
//                Map<String, JSONArray> funcidMap = queryFuncId(projectId, sqlMap.get("classCode"));
//                String sql = sqlMap.get("sql");
//                logger.info("查询sql语句为" + sql);
//                sessionDataSetWrapper = sessionPool.executeQueryStatement(sql);
//                List<String> columnNames = sessionDataSetWrapper.getColumnNames();
//                IDataIterator iterator = sessionDataSetWrapper.iterator();
//                String eqAndProperty = sqlMap.get(sql);
//                String[] split = eqAndProperty.split("&");
//                String objectId = split[0];
//                String property = split[1];
//                Map<String, String> devicePointsMap = new HashMap<>();
//                ;
//                while (iterator.next()) {
//                    String value = "0";
//                    if (columnNames.contains(property)) {
//                        value = iterator.getString(property);
//                        if (StringUtils.isBlank(value)) {
//                            value = "0";
//                        }
//                        if (StringUtils.isNotBlank(value)) {
//                            value = translateValue(property, value, funcidMap);
//                        }
//                    } else {
//                        devicePointsMap.put(iterator.getString("Time"), "0");
//                    }
//                    devicePointsMap.put(iterator.getString("Time"), value);
//                    perfectParams(queryReportHistoryCurveDto.getProjectId(), objectId, property, devicePointsMap);
//                }
//                resultList.add(devicePointsMap);
//                sessionDataSetWrapper.close();
//            }
//        } catch (IoTDBConnectionException e) {
//            e.printStackTrace();
//        } catch (StatementExecutionException e) {
//            e.printStackTrace();
//        } catch (Exception e) {
//            e.printStackTrace();
//        } finally {
////            sessionDataSetWrapper.close();
////            sessionPool.closeResultSet(sessionDataSetWrapper);
//        }
//        return resultList;
//    }
//
//
//    public List<String> assemblingCurveAvgSql(QueryReportHistoryCurveAvgDto queryReportHistoryCurveDto) throws ParseException {
//        List<String> sqlList = new ArrayList<>();
//        String projectId = queryReportHistoryCurveDto.getProjectId();
//        String property = queryReportHistoryCurveDto.getProperty();
//        String classCode = queryReportHistoryCurveDto.getClassCode();
//        List<String> floorObject = queryReportHistoryCurveDto.getFloorObject();
//        Long sameTime = ConvertUtil.getSameDayTime();
//        Long nowTime = ConvertUtil.geNowDayTime();
//        for (String floorId : floorObject) {
//            StringBuffer sql = new StringBuffer("select ");
//            sql.append("AVG(");
//            sql.append(property);
//            sql.append(")");
//            sql.append("as " + property);
//            sql.append(" from ");
//            sql.append(DataConstant.IOTDB_ROOT + ".");
//            sql.append(DataConstant.IOTDB_GROUP + ".");
//            sql.append(projectId + ".");
//            sql.append(classCode + ".");
//            sql.append(floorId + ".* ");
//            sql.append("group by ([");
//            sql.append(sameTime);
//            sql.append(",");
//            sql.append(nowTime);
//            sql.append("),15m),level = 4");
//            sqlList.add(sql.toString());
//        }
//        return sqlList;
//    }
//
//    public String assemblingCurveSql(QueryReportHistoryCurveDto queryReportHistoryCurveDto) throws ParseException {
//        String projectId = queryReportHistoryCurveDto.getProjectId();
//        String property = queryReportHistoryCurveDto.getProperty();
//        String objectId = queryReportHistoryCurveDto.getObjectId();
//        Long startTime = queryReportHistoryCurveDto.getStartTime();
//        Long endTime = queryReportHistoryCurveDto.getEndTime();
////        String sameTime = String.valueOf(ConvertUtil.getSameDayTime());
////        String nowTime = String.valueOf(ConvertUtil.geNowDayTime());
//        StringBuffer sql = new StringBuffer("select ");
//        sql.append(property);
//        sql.append(" as " + property);
//        sql.append(" from ");
//        sql.append(DataConstant.IOTDB_ROOT + ".");
//        sql.append(DataConstant.IOTDB_GROUP + ".");
//        sql.append(projectId + ".");
//        sql.append(objectId);
//        if (startTime != null && endTime != null) {
//            sql.append(" where ");
//            sql.append("time>=");
//            sql.append(startTime);
//            sql.append(" and time<=");
//            sql.append(endTime);
//        }
//        return sql.toString();
//    }
//
//    public List<Map<String, String>> assemblingListPlaybackSql(QueryReportHistoryListPlaybackDto queryReportHistoryCurveDto) {
//        String projectId = queryReportHistoryCurveDto.getProjectId();
//        List<ListPlaybackDto> listPlaybackDto = queryReportHistoryCurveDto.getListPlaybackDto();
//        String startTime = queryReportHistoryCurveDto.getStartTime();
//        String endTime = queryReportHistoryCurveDto.getEndTime();
//        List<Map<String, String>> sqlListMap = new ArrayList<>();
//        for (ListPlaybackDto playback : listPlaybackDto) {
//            Map<String, String> sqlMap = new HashMap<>();
//            String property = playback.getProperty();
//            String objectId = playback.getObjectId();
//            StringBuffer sql = new StringBuffer("select ");
//            sql.append(property);
//            sql.append(" as " + property);
//            sql.append(" from ");
//            sql.append(DataConstant.IOTDB_ROOT + ".");
//            sql.append(DataConstant.IOTDB_GROUP + ".");
//            sql.append(projectId + ".");
//            sql.append(objectId);
//            if (StringUtils.isNotBlank(startTime) && StringUtils.isNotBlank(endTime)) {
//                sql.append(" where ");
//                sql.append("time>=");
//                sql.append(startTime);
//                sql.append(" and time<=");
//                sql.append(endTime);
//            }
//            sqlMap.put(sql.toString(), objectId + "&" + property);
//            sqlMap.put("sql", sql.toString());
//            sqlMap.put("objectId", objectId + "&" + property);
//            sqlMap.put("classCode", playback.getClassCode());
//            sqlListMap.add(sqlMap);
//        }
//        return sqlListMap;
//    }
//
    public String assemblingQuerySql(ReportFormDataDto equipListRequestDto) {
        String startTime = equipListRequestDto.getStartTime();
        String endTime = equipListRequestDto.getEndTime();
        String projectId = equipListRequestDto.getProjectId();
        String deviceId = equipListRequestDto.getObjectId();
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
        sql.append(" order by time desc");
        return sql.toString();
    }


    public String assemblingGroupByQuerySql(ReportFormDataDto equipListRequestDto) {
        String startTime = equipListRequestDto.getStartTime();
        String endTime = equipListRequestDto.getEndTime();
        String projectId = equipListRequestDto.getProjectId();
        String deviceId = equipListRequestDto.getObjectId();
        String period = equipListRequestDto.getPeriod();
        if (StringUtils.isNotBlank(period) && period.equals("30min")) {
            period = "30m";
        }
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
        //group by([1674576000000 ,1674748740000 ),1h) without null any
        if (StringUtils.isNotBlank(startTime) && StringUtils.isNotBlank(endTime)) {
            sql.append(" group by([ ");
            sql.append(startTime);
            sql.append(" ,");
            if (Long.valueOf(endTime) > System.currentTimeMillis()) {
                sql.append(System.currentTimeMillis());
            } else {
                sql.append(endTime);
            }
            sql.append("),");
            sql.append(period);
            sql.append(") ");
//            sql.append("without null any");
        }
//        sql.append(" order by time desc");
        return sql.toString();
    }
//
//
//    public String assemblingCurveFlow(QueryReportHistoryCurveDto queryReportHistoryCurveDto) {
//        String projectId = queryReportHistoryCurveDto.getProjectId();
//        String property = queryReportHistoryCurveDto.getProperty();
//        String objectId = queryReportHistoryCurveDto.getObjectId();
//        String weekTime = String.valueOf(ConvertUtil.getWeekAwayTime());
//        String nowTime = String.valueOf(ConvertUtil.geNowDayTime());
//        StringBuffer sql = new StringBuffer("select  MAX_VALUE(");
//        sql.append(property);
//        sql.append(")");
//        sql.append(" as " + property);
//        sql.append(" from ");
//        sql.append(DataConstant.IOTDB_ROOT + ".");
//        sql.append(DataConstant.IOTDB_GROUP + ".");
//        sql.append(projectId + ".");
//        sql.append(objectId);
//        if (StringUtils.isNotBlank(weekTime) && StringUtils.isNotBlank(nowTime)) {
//            sql.append(" group by ([ ");
//            sql.append(weekTime);
//            sql.append(",");
//            sql.append(nowTime);
//            sql.append("),24h)");
//        }
//        return sql.toString();
//    }
//
//    /**
//     * 切割楼层ID
//     *
//     * @param sql
//     * @return
//     */
//    public String getFloorId(String sql) {
//        String[] split = sql.split("\\.");
//        String floorId = "";
//        if (split.length == 6) {
//            floorId = split[4];
//        }
//        return floorId;
//    }
//
//
//    public void perfectParams(String projectId, String objectId, String property, Map<String, String> devicePointsMap) throws Exception {
//        String classCode = objectService.queryClassCode(groupCode, projectId, objectId);
//        QueryFuncId queryFuncId = new QueryFuncId();
//        FuncIdQueryDTO funcIdQueryDTO = new FuncIdQueryDTO();
//        funcIdQueryDTO.setClassCode(classCode);
//        funcIdQueryDTO.setCode(property);
//        queryFuncId.setCriteria(funcIdQueryDTO);
//        FuncIdUrParam funcIdUrParam = new FuncIdUrParam();
//        funcIdUrParam.setProjectId(projectId);
//        funcIdUrParam.setGroupCode(groupCode);
//    }
//
//    /**
//     * 返回Map key是点位code value是dataSource
//     *
//     * @param projectId
//     * @param classCode
//     */
//    public Map<String, JSONArray> queryFuncId(String projectId, String classCode) {
//        FuncIdUrParam funcIdUrParam = new FuncIdUrParam();
//        funcIdUrParam.setProjectId(projectId);
//        funcIdUrParam.setGroupCode(groupCode);
//        FuncIdQueryDTO criteria = new FuncIdQueryDTO();
//        QueryFuncId queryFuncId = new QueryFuncId();
//        criteria.setClassCode(classCode);
//        queryFuncId.setCriteria(criteria);
//        DmpResult<JSONArray> dmpResult = rwdServerClient.queryFuncId(funcIdUrParam, queryFuncId);
//        JSONArray dataArray = dmpResult.getData();
//        Map<String, JSONArray> funcidMap = new HashMap<>();
//        for (Object data : dataArray) {
//            FuncidDef funcidDef = JSON.parseObject(JSON.toJSONString(data), FuncidDef.class);
//            if (funcidDef.getDataSource() != null) {
//                funcidMap.put(funcidDef.getCode(), funcidDef.getDataSource());
//            }
//        }
//        return funcidMap;
//    }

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

}