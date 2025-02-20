package com.redxun.monitor.influx.service;

import cn.afterturn.easypoi.excel.ExcelExportUtil;
import cn.afterturn.easypoi.excel.entity.ExportParams;
import cn.afterturn.easypoi.excel.entity.enmus.ExcelType;
import cn.afterturn.easypoi.excel.entity.params.ExcelExportEntity;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.io.IoUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.poi.excel.ExcelUtil;
import cn.hutool.poi.excel.ExcelWriter;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.google.common.base.Joiner;
import com.redxun.common.base.entity.JsonResult;
import com.redxun.core.entity.DmpInParam;
import com.redxun.core.entity.ProjectDeviceDto;
import com.redxun.core.entity.ProjectPointDto;
import com.redxun.core.feign.ConfigFeignClient;
import com.redxun.core.feign.DmpFeignClient;
import com.redxun.core.util.date.DateUtils;
import com.redxun.monitor.core.dto.*;
import com.redxun.monitor.core.entity.ReportFormCommon;
import com.redxun.monitor.core.mapper.ReportFormCommonMapper;
import com.redxun.monitor.core.model.EquipListModel;
import com.redxun.monitor.core.model.PointInfoModel;
import com.redxun.monitor.feign.SystemDiagramClient;
import com.redxun.monitor.influx.entity.InfluxDBQueryPageParam;
import com.redxun.monitor.influx.entity.InfluxDBQueryParam;
import com.redxun.monitor.util.ConvertUtil;
import com.redxun.monitor.util.DateConvertUtil;
import com.redxun.monitor.util.IotDBUtil;
import org.apache.commons.lang3.StringUtils;
import org.apache.iotdb.isession.IDataIterator;
import org.apache.iotdb.session.pool.SessionDataSetWrapper;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.streaming.SXSSFSheet;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.net.URLEncoder;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

/**
 * 报表数据查询influx数据库
 *
 * @author abao
 * @since 2024/11/12
 */
@Service
public class InfluxDBReportFormCommonServiceImpl extends ServiceImpl<ReportFormCommonMapper, ReportFormCommon> {

    private final static Logger logger = LoggerFactory.getLogger(InfluxDBReportFormCommonServiceImpl.class);


    @Autowired
    private IotDBUtil iotDBUtil;

    @Autowired
    private DmpFeignClient dmpFeignClient;

    @Autowired
    private SystemDiagramClient systemDiagramClient;

    @Autowired
    private RedisTemplate redisTemplate;

    @Autowired
    private ConfigFeignClient configFeignClient;

    @Autowired
    private InfluxDBService influxDBService;

    @Autowired
    private InfluxDBUtil influxDBUtil;


    private static final Joiner JOINER = Joiner.on(":").skipNulls();

    /**
     * @description: 查询常用报表
     * @param: projectId
     * @param: projectCode
     */
    public JsonResult<ReportFormCommon> queryReportFormCommon(String projectId, String projectCode) {
        QueryWrapper<ReportFormCommon> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(ReportFormCommon::getProjectId, projectId).or().eq(ReportFormCommon::getProjectId, "0");
        queryWrapper.lambda().eq(ReportFormCommon::getGroupCode, projectCode);
        List<ReportFormCommon> reportFormCommons = getBaseMapper().selectList(queryWrapper);
        return JsonResult.Success().setData(reportFormCommons);
    }

    /**
     * @description: 通过设备类型-查询设备
     * @param: projectId
     * @param: projectCode
     */
    public JsonResult<EquipListModel> queryEquipListByClassCode(EquipListRequestDTO requestDto) {
        String classCode = requestDto.getClassCode();
        String projectId = requestDto.getProjectId();
        DmpInParam param = new DmpInParam();
        JSONObject criteria = new JSONObject();
        JSONObject jsonObject = new JSONObject();
        param.setProjectId(projectId);
        param.setCondition(criteria);
        JSONArray allDataResult = new JSONArray();
        for (String code : classCode.split(",")) {
            jsonObject.put("classCode", code);
            criteria.put("criteria", jsonObject);
            JSONArray dataResult = dmpFeignClient.listObjectDataFeign(param).getData();
            if (!CollectionUtils.isEmpty(dataResult)) {
                allDataResult.addAll(dataResult);
            }
        }
        List<EquipListModel> result = new ArrayList<>();
        if (!CollectionUtils.isEmpty(allDataResult)) {
            setEquip(projectId, allDataResult, result);
        }
        //排序，先排楼层 在排设备
        result.sort(Comparator.comparing(EquipListModel::getSort1).thenComparing(EquipListModel::getSort2));
        return JsonResult.Success().setData(result);
    }


    public JsonResult<EquipListModel> queryEquipList(EquipListRequestDTO requestDto) {
        String ibmsClassCode = requestDto.getIbmsClassCode();
        String ibmsSceneCode = requestDto.getIbmsSceneCode();
        String projectId = requestDto.getProjectId();
        DmpInParam param = new DmpInParam();
        JSONObject criteria = new JSONObject();
        JSONObject jsonObject = new JSONObject();
        param.setProjectId(projectId);
        param.setCondition(criteria);
        JSONArray allDataResult = new JSONArray();
        jsonObject.put("ibmsSceneCode", ibmsSceneCode);
        jsonObject.put("ibmsClassCode", ibmsClassCode);
        criteria.put("criteria", jsonObject);
        JSONArray dataResult = dmpFeignClient.listObjectDataFeign(param).getData();
        List<EquipListModel> result = new ArrayList<>();
        if (!CollectionUtils.isEmpty(dataResult)) {
            allDataResult.addAll(dataResult);
            setEquip(projectId, allDataResult, result);
        }
        //排序，先排楼层 在排设备
        result.sort(Comparator.comparing(EquipListModel::getSort1).thenComparing(EquipListModel::getSort2));
        return JsonResult.Success().setData(result);
    }

    /**
     * 设置属性
     *
     * @param projectId
     * @param allDataResult
     * @param result
     */
    private void setEquip(String projectId, JSONArray allDataResult, List<EquipListModel> result) {
        for (Object equipInfo : allDataResult) {
            JSONObject equipJsonObject = JSON.parseObject(JSON.toJSONString(equipInfo));
            EquipListModel model = new EquipListModel();
            model.setClassCode(equipJsonObject.getString("classCode"));
            model.setWdCode(equipJsonObject.getString("wdCode"));
            model.setName(equipJsonObject.getString("localName"));
            model.setObjectId(equipJsonObject.getString("id"));
            model.setSort1(equipJsonObject.get("sort1") == null ? 99 : equipJsonObject.getInteger("sort1"));
            model.setSort2(equipJsonObject.get("sort2") == null ? 9999 : equipJsonObject.getInteger("sort2"));
            model.setProjectId(projectId);
            result.add(model);
        }
    }


    /**
     * @description: 获取设备报表数据
     * @param: equipListRequestDto
     */
    public JsonResult queryReportFormData(ReportFormDataDTO equipListRequestDto) {
        JSONObject result = new JSONObject();
        String projectId = equipListRequestDto.getProjectId();
        String objectId = equipListRequestDto.getObjectId();
        Integer page = equipListRequestDto.getPage();
        Integer size = equipListRequestDto.getSize();

        InfluxDBQueryPageParam influxDBQueryPageParam = new InfluxDBQueryPageParam();
        influxDBQueryPageParam.setProjectId(projectId);
        influxDBQueryPageParam.setObjectId(objectId);
        influxDBQueryPageParam.setStartTime(equipListRequestDto.getStartTime());
        influxDBQueryPageParam.setEndTime(equipListRequestDto.getEndTime());
        influxDBQueryPageParam.setAvgTimeType(equipListRequestDto.getPeriod());
        influxDBQueryPageParam.setSortWay(equipListRequestDto.getSort());
        //先去掉数据补全
        influxDBQueryPageParam.setFillType(0);

        JSONArray header = new JSONArray();
        DmpInParam objectParam = new DmpInParam();
        objectParam.setId(objectId);
        objectParam.setProjectId(projectId);
        Object equipData = dmpFeignClient.getObjectDataByIdFeign(objectParam).getData();
        JSONObject equipJsonObject = JSON.parseObject(JSON.toJSONString(equipData));
        if (equipJsonObject != null && equipJsonObject.size() > 0) {
            String classCode = equipJsonObject.getString("classCode");
            equipListRequestDto.setClassCode(classCode);
            //meterMap: propertyName -> meter-funcid
            Map<String, String> meterMap = new HashMap<>(16);
            DmpInParam param = new DmpInParam();
            JSONObject condition = new JSONObject();
            condition.put("classCode", classCode);
            param.setProjectId(projectId);
            param.setCondition(condition);
            JSONArray pointData = dmpFeignClient.listPointDefinerFeign(param).getData();
            //默认添加时间字段
            PointInfoModel timeInfoPointDict = new PointInfoModel();
            timeInfoPointDict.setCode("time");
            timeInfoPointDict.setName("记录时间");
            timeInfoPointDict.setFormatter(DateConvertUtil.SDFSECOND);
            timeInfoPointDict.setSort("0");
            header.add(timeInfoPointDict);
            List<JSONObject> dataQueryDTOList = new ArrayList<>();
            if (equipData != null) {
                JSONObject equipDataJson = JSON.parseObject(JSON.toJSONString(equipData));
                Set<String> objInfoCodeSet = equipDataJson.keySet();
                result.put("objectName", equipDataJson.getString("localName"));
                if (!CollectionUtils.isEmpty(pointData)) {
                    //获取到动态信息点
                    Set<String> dictInfoCodeSet = pointData.stream().filter(e -> !(JSON.parseObject(JSON.toJSONString(e))).getString("typeName").contains("基础参数")).map(e -> (JSON.parseObject(JSON.toJSONString(e))).getString("code")).collect(Collectors.toSet());
                    Map<Object, Object> infoPointCodeMap = pointData.stream().collect(Collectors.toMap(e -> (JSON.parseObject(JSON.toJSONString(e))).getString("code"), item -> item, (k1, k2) -> k1));
                    //取交集，绑定信息点
                    Set<String> infoCodeSet = new HashSet<>(objInfoCodeSet);
                    infoCodeSet.retainAll(dictInfoCodeSet);
                    for (String infoCode : infoCodeSet) {
                        JSONObject tmpDataQueryDTO = new JSONObject();
                        meterMap.put(infoCode, equipDataJson.getString(infoCode));
                        tmpDataQueryDTO.put("infoCode", infoCode);
                        tmpDataQueryDTO.put("objectId", objectId);
                        dataQueryDTOList.add(tmpDataQueryDTO);
                        //完整信息点信息
                        JSONObject infoPoint = JSON.parseObject(JSON.toJSONString(infoPointCodeMap.get(infoCode)));
                        //返回的简要的信息点格式
                        PointInfoModel tmpInfoPointDict = new PointInfoModel();
                        tmpInfoPointDict.setCode(infoPoint.getString("code"));
                        tmpInfoPointDict.setName(infoPoint.getString("name"));
                        tmpInfoPointDict.setUnit(infoPoint.getString("unit"));
                        tmpInfoPointDict.setDataType(infoPoint.getString("dataType"));
                        tmpInfoPointDict.setFormatter(infoPoint.getString("formatter"));
                        tmpInfoPointDict.setSort(infoPoint.get("sort") == null ? "999" : infoPoint.getString("sort"));
                        header.add(tmpInfoPointDict);
                    }
                    equipListRequestDto.setProperty2Meter(meterMap);
                }
            }
            //排序
            List<JSONObject> jsonList = new ArrayList<>();
            for (int i = 0; i < header.size(); i++) {
                jsonList.add(header.getJSONObject(i));
            }
            jsonList.sort((o1, o2) -> {
                int sort1 = o1.getIntValue("sort");
                int sort2 = o2.getIntValue("sort");
                return Integer.compare(sort1, sort2);
            });
            result.put("header", jsonList);
        }
        //查询历史数据
        int totalSize = 0;
        List<Map<String, String>> list = new ArrayList<>();
        try {
            list = influxDBService.queryData(influxDBQueryPageParam);
        } catch (Exception e) {
            logger.error("分页查询influxDB异常：", e);
        }

        if (list != null && list.size() > 0) {
            //分页
            if (ObjectUtil.isNotEmpty(page) && ObjectUtil.isNotEmpty(size)) {
                totalSize = list.size();
                int skip = (page - 1) * size;
                list = list.stream().skip(skip).limit(size).collect(Collectors.toList());
            }

            //回显中文值
            Map<String, JSONArray> funcIdMap = influxDBUtil.queryFuncId(projectId, equipListRequestDto.getClassCode());
            list.forEach(map -> map.forEach((key, value) -> {
                if (StringUtils.isNotBlank(value)) {
                    map.put(key, InfluxDBUtil.translateValue(key, value, funcIdMap));
                }
            }));
        }
        result.put("dataList", list);
        result.put("totalSize", totalSize);
        if (equipJsonObject != null) {
            result.put("objectName", equipJsonObject.get("localName"));
        }
        return JsonResult.Success().setData(result);
    }


    /**
     * @description: 导出报表数据
     * @param: reportFormDataExportDto
     */
    public void exportReportFormData(ReportFormDataExportDTO reportFormDataExportDto, HttpServletResponse response) throws IOException {
        List<String> objectIds = reportFormDataExportDto.getObjectId();
        String projectId = reportFormDataExportDto.getProjectId();
        String classCode = reportFormDataExportDto.getClassCode();
        ReportFormDataDTO reportFormDataDto = new ReportFormDataDTO();
        BeanUtils.copyProperties(reportFormDataExportDto, reportFormDataDto);
        JSONArray arrayData;
        DmpInParam objectParam = new DmpInParam();
        if (CollectionUtils.isEmpty(objectIds)) {
            JSONObject criteria = new JSONObject();
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("classCode", classCode);
            criteria.put("criteria", jsonObject);
            objectParam.setProjectId(projectId);
            objectParam.setCondition(criteria);
            arrayData = dmpFeignClient.listObjectDataFeign(objectParam).getData();
        } else {
            objectParam.setIds(objectIds.toArray(new String[objectIds.size()]));
            objectParam.setProjectId(projectId);
            arrayData = dmpFeignClient.listObjectDataByIdsFeign(objectParam).getData();
        }
        List<EquipListModel> equipList = new ArrayList<>();
        for (Object data : arrayData) {
            JSONObject info = JSON.parseObject(JSON.toJSONString(data));
            EquipListModel mode = new EquipListModel();
            mode.setObjectId(info.getString("id"));
            mode.setName(info.getString("localName"));
            mode.setSort1(info.get("sort1") == null ? 99 : info.getInteger("sort1"));
            mode.setSort2(info.get("sort2") == null ? 9999 : info.getInteger("sort2"));
            equipList.add(mode);
        }
        //排序
        equipList.sort(Comparator.comparing(EquipListModel::getSort1).thenComparing(EquipListModel::getSort2));

        String xlsFileName = "运行记录表";
        ExcelWriter writer = ExcelUtil.getBigWriter();
        boolean firstSheet = true;
        //加入flag标识 防止名称重复
        int flag = 0;
        for (EquipListModel equip : equipList) {
            equip.setName(equip.getName().replaceAll("[/\\\\*.]", "_"));
            equip.setName(equip.getName().replaceAll("[\\[\\]]", ""));
            equip.setName(equip.getName().replaceAll(" ", ""));
            if (firstSheet) {
                writer.renameSheet(equip.getName() + "#" + flag);
                firstSheet = false;
            } else {
                writer.setSheet(equip.getName() + "#" + flag);
            }
            // 设置所有列为自动宽度，不考虑合并单元格
            SXSSFSheet sheet = (SXSSFSheet) writer.getSheet();
            sheet.trackAllColumnsForAutoSizing();
            String sheetName = sheet.getSheetName();
            logger.info("sheetName:" + sheetName);
            reportFormDataDto.setObjectId(equip.getObjectId());
            //默认升序列导出
            reportFormDataDto.setSort("asc");
            JsonResult jsonResult = queryReportFormData(reportFormDataDto);
            JSONObject jsonObject = (JSONObject) JSON.toJSON(jsonResult.getData());
            List<PointInfoModel> headers = JSON.parseArray(JSON.toJSONString(jsonObject.get("header")), PointInfoModel.class);
            List<String> headCodes = headers.stream().map(PointInfoModel::getCode).collect(Collectors.toList());
            JSONArray dataList = jsonObject.getJSONArray("dataList");
            if (!CollectionUtils.isEmpty(dataList)) {
                for (int i = 0; i < dataList.size(); i++) {
                    JSONObject data = dataList.getJSONObject(i);
                    for (String code : headCodes) {
                        if ("time".equals(code)) {
                            String time = ConvertUtil.Millis2FormatStr(data.getLongValue(code), "yyyy-MM-dd HH:mm");
                            data.put(code, time);
                        } else {
                            data.put(code, data.getOrDefault(code, ""));
                        }
                    }
                }
            }
            int mergeSize = headers.size() - 1 > 1 ? headers.size() - 1 : 2;
            writer.merge(mergeSize, "运行记录表");
            String startTime = ConvertUtil.transferDateFormat(reportFormDataDto.getStartTime(), "yyyyMMddHHmmss", "yyyy-MM-dd-HH-mm");
            String endTime = ConvertUtil.transferDateFormat(reportFormDataDto.getEndTime(), "yyyyMMddHHmmss", "yyyy-MM-dd-HH-mm");
            String describe = "报表生成时间段:" + startTime + "~" + endTime + "  设备名称：" + equip.getName();
            writer.merge(mergeSize, describe);
            ArrayList<String> headRow = new ArrayList<>();
            for (PointInfoModel header : headers) {
                String headerName = header.getName();
                if (StrUtil.isNotEmpty(header.getUnit())) {
                    headerName += "(" + header.getUnit() + ")";
                }
                headRow.add(headerName);
                writer.addHeaderAlias(header.getCode(), headerName);
            }
            writer.writeHeadRow(headRow);
            if (!CollectionUtils.isEmpty(dataList)) {
                writer.write(dataList, false);
            }
            for (int i = 0; i < headers.size(); i++) {
                // 调整每一列宽度
                sheet.autoSizeColumn((short) i);
                // 解决自动设置列宽中文失效的问题
                int columnWidth = Math.min((sheet.getColumnWidth(i) * 16 / 10), 30000);
                sheet.setColumnWidth(i, columnWidth);
            }
            ++flag;
        }

        //保存报表用户操作运行日志
        String operateDetail = "导出报表：" + xlsFileName;
//        logUtils.log(operateDetail, groupCode, projectId, LOG_REPORT_MANAGEMENT, LogConstant.SourceType.user);
        xlsFileName += DateUtils.formatNow("yyyy-MM-dd HHmmss") + ".xlsx";
        xlsFileName = URLEncoder.encode(xlsFileName, "UTF-8");
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet;charset=utf-8");
        response.setHeader("Content-Disposition", "attachment;filename=" + xlsFileName);
        ServletOutputStream out = response.getOutputStream();
        writer.flush(out, true);
        writer.close();
        IoUtil.close(out);
    }

    /**
     * @description: 查询楼层平均曲线（环境品质）
     * @param: queryReportHistoryCurveDto
     * @return: JsonResult
     */
    public JsonResult queryReportHistoryCureAvg(QueryReportHistoryCurveAvgDTO queryReportHistoryCurveDto) {
        //当天0点起
        LocalDate now = LocalDate.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMdd");
        String formattedDateTime = now.format(formatter) + "0000";
        Map<String, Object> data = new HashMap<>(16);
        try {
            queryReportHistoryCurveDto.getFloorObject().forEach(s -> {
                InfluxDBQueryPageParam influxDBQueryPageParam = new InfluxDBQueryPageParam();
                influxDBQueryPageParam.setProjectId(queryReportHistoryCurveDto.getProjectId());
                influxDBQueryPageParam.setPoint(queryReportHistoryCurveDto.getProperty());
                influxDBQueryPageParam.setStartTime(formattedDateTime);
                influxDBQueryPageParam.setObjectId(s);
                influxDBQueryPageParam.setAvgTimeType("15m");
                influxDBQueryPageParam.setTag(queryReportHistoryCurveDto.getClassCode());
                List<Map<String, String>> list = influxDBService.queryDataAvgGroupByTimeByTag(influxDBQueryPageParam);
                if (!list.isEmpty()) {
                    data.put(s, list);
                }
            });
        } catch (Exception e) {
            log.error("查询influxDB楼层平均数据失败", e);
        }
        return JsonResult.Success().setData(data);
    }

    /**
     * @description: 查询楼层温度 用于无温控点位的广场
     * @param: queryReportHistoryCurveDto
     * @return: JsonResult
     */
    public List<TemperatureControlDTO> queryFloorData(String projectId, Map<String, String> floorMap) {
        List<TemperatureControlDTO> temperatureList = new ArrayList<>();

        //当天0点起
        LocalDate now = LocalDate.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMdd");
        String formattedDateTime = now.format(formatter) + "0000";

        try {
            floorMap.forEach((key, value) -> {
                InfluxDBQueryPageParam influxDBQueryPageParam = new InfluxDBQueryPageParam();
                influxDBQueryPageParam.setProjectId(projectId);
                influxDBQueryPageParam.setPoint("temp");
                influxDBQueryPageParam.setTag("equipment");
                influxDBQueryPageParam.setStartTime(formattedDateTime);
                influxDBQueryPageParam.setObjectId(key);
                List<Map<String, String>> list = influxDBService.queryTempLastDataGroupByTag(influxDBQueryPageParam);

                BigDecimal sum = new BigDecimal(0);
                BigDecimal count = new BigDecimal(0);
                for (Map<String, String> map : list) {
                    BigDecimal valueBd = new BigDecimal(map.get("temp"));
                    sum = sum.add(valueBd);
                    count = count.add(BigDecimal.ONE);
                }

                if (count.compareTo(BigDecimal.ZERO) != 0 && sum.compareTo(BigDecimal.ZERO) != 0) {
                    MathContext mc = new MathContext(2, RoundingMode.HALF_UP);
                    BigDecimal result = sum.divide(count, mc);
                    TemperatureControlDTO temperature = new TemperatureControlDTO();
                    temperature.setColour(0);
                    temperature.setFloorName(floorMap.get(key));
                    temperature.setDataSign(result.doubleValue());
                    temperature.setFloorId(key);
                    temperatureList.add(temperature);
                }
            });
        } catch (Exception e) {
            log.error("查询influxDB楼层温度（无温控广场）失败", e);
        }
        return temperatureList;
    }

    /**
     * @description: 查询指定楼层历史温度 用于无温控点位的广场
     * @param: projectId
     * @return: JsonResult
     */
    public List<Map<String, String>> getHourlyTemperature(String projectId, String floorId) {
        //当天0点起
        LocalDate now = LocalDate.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMdd");
        String formattedDateTime = now.format(formatter) + "0000";

        List<Map<String, String>> list = new ArrayList<>();
        try {
            InfluxDBQueryPageParam influxDBQueryPageParam = new InfluxDBQueryPageParam();
            influxDBQueryPageParam.setProjectId(projectId);
            influxDBQueryPageParam.setPoint("temp");
            influxDBQueryPageParam.setStartTime(formattedDateTime);
            influxDBQueryPageParam.setObjectId(floorId);
            influxDBQueryPageParam.setAvgTimeType("15m");
            influxDBQueryPageParam.setResultTimeType(1);
            list = influxDBService.queryDataAvgGroupByTime(influxDBQueryPageParam);
            for (Map<String, String> map : list) {
                map.put("signData", map.get("temp"));
                map.put("time", map.get("time").substring(0, 16));
            }
        } catch (Exception e) {
            log.error("查询influxDB指定楼层历史温度（无温控广场）失败", e);
        }
        return list;
    }


    /**
     * @description: 查询单个点位历史曲线（趋势图）
     * @param: queryReportHistoryCurveDto
     * @return: JsonResult
     */
    public JsonResult queryReportHistoryCure(QueryReportHistoryCurveDTO queryReportHistoryCurveDto) {
        Instant instantStart = Instant.ofEpochMilli(queryReportHistoryCurveDto.getStartTime());
        Instant instantEnd = Instant.ofEpochMilli(queryReportHistoryCurveDto.getEndTime());
        LocalDateTime startTime = instantStart.atZone(ZoneId.systemDefault()).toLocalDateTime();
        LocalDateTime endTime = instantEnd.atZone(ZoneId.systemDefault()).toLocalDateTime();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
        List<Map<String, String>> list = new ArrayList<>();
        try {
            InfluxDBQueryPageParam influxDBQueryPageParam = new InfluxDBQueryPageParam();
            influxDBQueryPageParam.setProjectId(queryReportHistoryCurveDto.getProjectId());
            influxDBQueryPageParam.setObjectId(queryReportHistoryCurveDto.getObjectId());
            influxDBQueryPageParam.setPoint(queryReportHistoryCurveDto.getProperty());
            influxDBQueryPageParam.setStartTime(startTime.format(formatter));
            influxDBQueryPageParam.setEndTime(endTime.format(formatter));
            list = influxDBService.queryData(influxDBQueryPageParam);

        } catch (Exception e) {
            log.error("查询influxDB趋势图数据失败", e);
        }
        return JsonResult.Success().setData(list);
    }

    /**
     * @description: 系统图历史回放（冷热源）
     * @param: queryReportHistoryPlayback
     * @return: JsonResult
     */
    public JsonResult queryReportHistoryPlayback(ReportFormDataDTO reportFormDataDto) {
        JSONObject result = new JSONObject();
        String projectId = reportFormDataDto.getProjectId();
        String objectId = reportFormDataDto.getObjectId();
        String classCode = reportFormDataDto.getClassCode();

        InfluxDBQueryPageParam influxDBQueryPageParam = new InfluxDBQueryPageParam();
        influxDBQueryPageParam.setProjectId(projectId);
        influxDBQueryPageParam.setObjectId(objectId);
        influxDBQueryPageParam.setStartTime(reportFormDataDto.getStartTime());
        influxDBQueryPageParam.setEndTime(reportFormDataDto.getEndTime());

        JSONArray header = new JSONArray();
        //存放属性 propertyName -> meter-funcid
        Map<String, String> meterMap = new HashMap<>(16);
        DmpInParam objectParam = new DmpInParam();
        objectParam.setId(objectId);
        objectParam.setProjectId(projectId);
        Object equipData = dmpFeignClient.getObjectDataByIdFeign(objectParam).getData();
        DmpInParam param = new DmpInParam();
        JSONObject condition = new JSONObject();
        condition.put("classCode", classCode);
        param.setProjectId(projectId);
        param.setCondition(condition);
        JSONArray pointData = dmpFeignClient.listPointDefinerFeign(param).getData();
        try {
            List<JSONObject> dataQueryDTOList = new ArrayList<>();
            //默认添加时间字段
            PointInfoModel timeInfoPointDict = new PointInfoModel();
            timeInfoPointDict.setCode("time");
            timeInfoPointDict.setName("记录时间");
            timeInfoPointDict.setFormatter(DateConvertUtil.SDFSECOND);
            header.add(timeInfoPointDict);
            if (equipData != null) {
                JSONObject equipDataJson = JSON.parseObject(JSON.toJSONString(equipData));
                Set<String> objInfoCodeSet = equipDataJson.keySet();
                result.put("objectName", equipDataJson.getString("localName"));
                if (!CollectionUtils.isEmpty(pointData)) {
                    //获取到动态信息点
                    Set<String> dictInfoCodeSet = pointData.stream().filter(e -> !(JSON.parseObject(JSON.toJSONString(e))).getString("typeName").contains("基础参数")).map(e -> (JSON.parseObject(JSON.toJSONString(e))).getString("code")).collect(Collectors.toSet());
                    Map<Object, Object> infoPointCodeMap = pointData.stream().collect(Collectors.toMap(e -> (JSON.parseObject(JSON.toJSONString(e))).getString("code"), item -> item, (k1, k2) -> k1));
                    //取交集，绑定信息点
                    Set<String> infoCodeSet = new HashSet<>(objInfoCodeSet);
                    infoCodeSet.retainAll(dictInfoCodeSet);
                    for (String infoCode : infoCodeSet) {
                        JSONObject tmpDataQueryDTO = new JSONObject();
                        meterMap.put(infoCode, objectId);
                        tmpDataQueryDTO.put("infoCode", infoCode);
                        tmpDataQueryDTO.put("objectId", objectId);
                        dataQueryDTOList.add(tmpDataQueryDTO);
                        //完整信息点信息
                        JSONObject infoPoint = JSON.parseObject(JSON.toJSONString(infoPointCodeMap.get(infoCode)));
                        //返回的简要的信息点格式
                        PointInfoModel tmpInfoPointDict = new PointInfoModel();
                        tmpInfoPointDict.setCode(infoPoint.getString("code"));
                        tmpInfoPointDict.setName(infoPoint.getString("name"));
                        tmpInfoPointDict.setUnit(infoPoint.getString("unit"));
                        tmpInfoPointDict.setDataType(infoPoint.getString("dataType"));
                        tmpInfoPointDict.setFormatter(infoPoint.getString("formatter"));
                        header.add(tmpInfoPointDict);
                    }
                    reportFormDataDto.setProperty2Meter(meterMap);
                }
            }
        } catch (Exception e) {
            log.error("处理系统图历史回放头参数失败", e);
        }

        //查询历史数据
        List<Map<String, String>> list = new ArrayList<>();
        try {
            list = influxDBService.queryData(influxDBQueryPageParam);
        } catch (Exception e) {
            logger.error("查询系统图历史回放influxDB异常：", e);
        }

        result.put("totalSize", list.size());
        result.put("dataList", list);
        result.put("header", header);
        return JsonResult.Success().setData(result);
    }

    /**
     * @param reportFormDataDto
     * @return
     * @description: 系统图列表回放
     */
    public JsonResult<JSONArray> queryReportListPlayback(QueryReportListPlaybackDTO reportFormDataDto) {
        JSONArray resData = new JSONArray();

        Instant instantStart = Instant.ofEpochMilli(Long.parseLong(reportFormDataDto.getStartTime()));
        Instant instantEnd = Instant.ofEpochMilli(Long.parseLong(reportFormDataDto.getEndTime()));
        LocalDateTime startTime = instantStart.atZone(ZoneId.systemDefault()).toLocalDateTime();
        LocalDateTime endTime = instantEnd.atZone(ZoneId.systemDefault()).toLocalDateTime();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

        List<ReportFormDataDTO> listPlaybackDto = reportFormDataDto.getListPlaybackDto();
        for (ReportFormDataDTO dto : listPlaybackDto) {
            InfluxDBQueryPageParam influxDBQueryParam = new InfluxDBQueryPageParam();
            influxDBQueryParam.setProjectId(reportFormDataDto.getProjectId());
            influxDBQueryParam.setObjectId(dto.getObjectId());
            influxDBQueryParam.setPoint(dto.getPropertyName());
            influxDBQueryParam.setStartTime(startTime.format(formatter));
            influxDBQueryParam.setEndTime(endTime.format(formatter));

            Map<String, JSONArray> funcIdMap = influxDBUtil.queryFuncId(reportFormDataDto.getProjectId(), dto.getClassCode());
            //查询历史数据
            try {
                List<Map<String, String>> list = influxDBService.queryData(influxDBQueryParam);
                Map<String, String> map = new TreeMap<>();
                for (Map<String, String> stringStringMap : list) {
                    map.put(stringStringMap.get("time"), InfluxDBUtil.translateValue(dto.getPropertyName(), stringStringMap.get(dto.getPropertyName()), funcIdMap));
                }
                resData.add(map);
            } catch (Exception e) {
                logger.error("查询系统图历史回放列表influxDB异常：", e);
            }
        }
        return JsonResult.Success().setData(resData);
    }

    /**
     * 导出系统图列表回放数据
     *
     * @param reportFormDataDto
     * @param response
     */
    public void exportReportListPlayback(QueryReportListPlaybackDTO reportFormDataDto, HttpServletResponse response) {
        List<ReportFormDataDTO> listPlaybackDto = reportFormDataDto.getListPlaybackDto();
        JSONArray data = queryReportListPlayback(reportFormDataDto).getData();
        List<JSONObject> objectList = new ArrayList<>();
        AtomicInteger counter = new AtomicInteger(1);
        String projectId = reportFormDataDto.getProjectId();
        String systemCode = reportFormDataDto.getSystemCode();
        for (int i = 0; i < listPlaybackDto.size(); i++) {
            JSONObject jsonObject = new JSONObject();
            ReportFormDataDTO reportFormDataDTO = listPlaybackDto.get(i);
            String objectId = reportFormDataDTO.getObjectId();
            String classCode = reportFormDataDTO.getClassCode();
            String property = reportFormDataDTO.getPropertyName();
            String deviceName = queryDeviceByObjectId(projectId, objectId);
            String propertyName = queryPropertyByCode(projectId, classCode, property);
            Map<String, String> dataMap = (Map<String, String>) data.get(i);
            jsonObject.put("number", counter.getAndIncrement());
            jsonObject.put("deviceName", deviceName);
            jsonObject.put("property", propertyName);
            dataMap.forEach((key, value) -> {
                key = DateUtils.stampToDateByYearDayMon(Long.parseLong(key), "yyyy-MM-dd HH:mm:ss");
                jsonObject.put(key, value);
            });
            objectList.add(jsonObject);
        }
        String sysName = querySysNameByCode(projectId, systemCode);
        ExportParams exportParams = new ExportParams(sysName, "列表回放");
        exportParams.setType(ExcelType.XSSF);
        Workbook workbook = ExcelExportUtil.exportExcel(exportParams, getExcelStyle(), objectList);
        com.redxun.monitor.util.ExcelUtil.trackToEXCEL(response, workbook, sysName + "-列表回放");
    }


    private String queryPropertyByCode(String projectId, String classCode, String property) {
        DmpInParam param = new DmpInParam();
        JSONObject condition = new JSONObject();
        condition.put("classCode", classCode);
        param.setProjectId(projectId);
        param.setCondition(condition);
        JSONArray pointData = dmpFeignClient.listPointDefinerFeign(param).getData();
        for (Object data : pointData) {
            JSONObject pointInfo = JSON.parseObject(JSON.toJSONString(data));
            if (pointInfo.getString("code").equals(property)) {
                return pointInfo.getString("name");
            }
        }
        return null;
    }

    private String queryDeviceByObjectId(String projectId, String objectId) {
        DmpInParam objectParam = new DmpInParam();
        objectParam.setId(objectId);
        objectParam.setProjectId(projectId);
        Object equipData = dmpFeignClient.getObjectDataByIdFeign(objectParam).getData();
        JSONObject equipJsonObject = JSON.parseObject(JSON.toJSONString(equipData));
        return equipJsonObject.getString("localName");
    }

    private String querySysNameByCode(String projectId, String systemCode) {
        DmpInParam param = new DmpInParam();
        JSONObject criteria = new JSONObject();
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("localId", systemCode);
        criteria.put("criteria", jsonObject);
        param.setProjectId(projectId);
        param.setCondition(criteria);
        JSONArray data = dmpFeignClient.listObjectDataFeign(param).getData();
        if (CollectionUtil.isNotEmpty(data)) {
            JSONObject systemInfo = JSON.parseObject(JSON.toJSONString(data.get(0)));
            return systemInfo.getString("localName");
        }
        return null;
    }

    private List<ExcelExportEntity> getExcelStyle() {
        List<ExcelExportEntity> colList = new ArrayList<>();
        ExcelExportEntity colEntity = new ExcelExportEntity("序号", "number", 8);
        colEntity.setNeedMerge(true);
        colList.add(colEntity);

        colEntity = new ExcelExportEntity("设备名称", "deviceName", 16);
        colEntity.setNeedMerge(true);
        colList.add(colEntity);

        colEntity = new ExcelExportEntity("参数类型", "property", 12);
        colEntity.setNeedMerge(true);
        colList.add(colEntity);

        excelTimeHeader(colList);
        return colList;
    }

    public void excelTimeHeader(List<ExcelExportEntity> colList) {
        LocalDateTime currentTime = LocalDateTime.now();
        LocalDateTime startOfDay = currentTime.withHour(0).withMinute(0).withSecond(0).withNano(0);
        Duration interval = Duration.ofMinutes(15);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        LocalDateTime time = startOfDay;
        while (time.isBefore(currentTime)) {
            String formattedTime = time.format(formatter);
            ExcelExportEntity entity = new ExcelExportEntity(formattedTime, formattedTime, 20);
            colList.add(entity);
            time = time.plus(interval);
        }
    }

    /***
     *
     * @Description 查询DMP点位
     *
     * @return
     *
     *   {"ACCC":[
     *          {"root.wanda.Pj1101050001.eqId1":["runstatus","onlineStatus"]},
     *           {"root.wanda.Pj1101050001.eqId2":["runstatus","onlineStatus"]}
     *         ],
     *   "HYEC":[]}
     */
    public void queryDmp() {
        Map<String, String> projectMap = configFeignClient.getProjectRelationMap();
        if (CollectionUtil.isNotEmpty(projectMap)) {
            LocalDateTime now = LocalDateTime.now();
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMddHHmm");
            for (Map.Entry<String, String> entry : projectMap.entrySet()) {
                String projectId = entry.getKey();
                Map<String, Object> dmpPointMap = systemDiagramClient.getIotParam(projectId);
                if (dmpPointMap == null || !dmpPointMap.isEmpty()) {
                    if (dmpPointMap != null) {
                        for (String classCode : dmpPointMap.keySet()) {
                            Object pointInfo = dmpPointMap.get(classCode);
                            List<Map<String, Object>> pointInfoListMap = (List<Map<String, Object>>) pointInfo;
                            Integer size = 0;
                            for (Map<String, Object> pointMap : pointInfoListMap) {
                                for (String deviceId : pointMap.keySet()) {
                                    String[] split = deviceId.split("\\.");
                                    if (split.length == 4) {
                                        List<String> property = (List<String>) pointMap.get(deviceId);
                                        InfluxDBQueryParam param = new InfluxDBQueryParam();
                                        param.setStartTime(now.minusMinutes(60).format(formatter));
                                        param.setProjectId(projectId);
                                        param.setPointList(property);
                                        param.setObjectId(deviceId.substring(deviceId.lastIndexOf(".") + 1));
                                        size += influxDBService.queryColumnCount(param);
                                        redisTemplate.opsForValue().set(JOINER.join("DMP_POINT", projectId, classCode), size);
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    /***
     * 查询DMP点位个数
     * @param projectId
     * @return
     */
    public JsonResult queryDmpData(String projectId) {
        if (StringUtils.isEmpty(projectId)) {
            return JsonResult.Fail("projectId不能为空");
        }
        Set<String> keys = redisTemplate.keys(JOINER.join("DMP_POINT", projectId, "*"));
        Map<String, Integer> map = new HashMap<>(16);
        if (!CollectionUtils.isEmpty(keys)) {
            for (String key : keys) {
                String[] split = key.split(":");
                String classCode = split[2];
                Integer size = (Integer) redisTemplate.opsForValue().get(key);
                map.put(classCode, size);
            }
        }
        return JsonResult.Success().setData(map);
    }
}
