package com.redxun.monitor.core.service;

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
import com.redxun.common.base.entity.JsonResult;
import com.redxun.core.entity.DmpInParam;
import com.redxun.core.entity.DmpResult;
import com.redxun.core.feign.DmpFeignClient;
import com.redxun.core.util.date.DateUtils;
import com.redxun.monitor.core.dto.*;
import com.redxun.monitor.core.entity.ReportFormCommon;
import com.redxun.monitor.core.mapper.ReportFormCommonMapper;
import com.redxun.monitor.core.model.ClassInfoModel;
import com.redxun.monitor.core.model.EquipListModel;
import com.redxun.monitor.core.model.PointInfoModel;
import com.redxun.monitor.feign.DevicePointClient;
import com.redxun.monitor.util.ConvertUtil;
import com.redxun.monitor.util.DateConvertUtil;
import com.redxun.monitor.util.IotDBUtil;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.xssf.streaming.SXSSFSheet;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
* [常用报表]业务服务类
*/
@Service
public class ReportFormCommonServiceImpl extends ServiceImpl<ReportFormCommonMapper, ReportFormCommon> {

    private final static Logger logger = LoggerFactory.getLogger(ReportFormCommonServiceImpl.class);


    @Autowired
    private IotDBUtil iotDBUtil;

    @Autowired
    private DmpFeignClient dmpFeignClient;

    /**
     * @description: 查询常用报表
     * @param: projectId
     * @param: projectCode
     * @author LiuRS
     * @date: 2023/8/1 10:45
     */
    public JsonResult<ReportFormCommon> queryReportFormCommon(String projectId, String projectCode) {
        QueryWrapper<ReportFormCommon> queryWrapper = new QueryWrapper();
        queryWrapper.eq("PROJECT_ID_", projectId).or().eq("PROJECT_ID_", "0");
        queryWrapper.eq("GROUP_CODE_", projectCode);
        List<ReportFormCommon> reportFormCommons = getBaseMapper().selectList(queryWrapper);
        return JsonResult.Success().setData(reportFormCommons);
    }

    /**
     * @description: 通过设备类型-查询设备
     * @param: projectId
     * @param: projectCode
     * @author LiuRS
     * @date: 2023/8/1 10:45
     */
    public JsonResult<EquipListModel> queryEquipListByClassCode(EquipListRequestDTO requestDto) {
        //调用设备查询接口 返回设备信息列表
        //TODO
        //		{
        //			"classCode":"ACATAH",
        //			"wdCode":"AHU",
        //			"updateApp":"datacenter",
        //			"updateTime":1688522886000,
        //			"createApp":"datacenter",
        //			"grouping":1,
        //			"localId":"1",
        //			"virtualInfoCodes":[],
        //			"valid":1,
        //			"createTime":1665734236000,
        //			"name":"F10-组合式空调机组",
        //			"id":"Eq11010500019be1af26b6db4e4ea58e9287212b178b",
        //			"projectId":"Pj2102110210",
        //			"objType":"equipment"
        //		}
        List<String> classCodeList = new ArrayList<>();
        EquipListModel model = new EquipListModel();
        model.setClassCode("ACATAH");
        model.setWdCode("AHU");
        model.setName("F10-组合式空调机组");
        model.setObjectId("Eq11010500019be1af26b6db4e4ea58e9287212b178b");
        model.setProjectId("Pj2102110210");
        List<EquipListModel> result = new ArrayList<>();
        result.add(model);
        return JsonResult.Success().setData(result);
    }


    /**
     * @description: 获取设备报表数据
     * @param: equipListRequestDto
     * @return:
     * @author LiuRS
     * @date: 2023/8/1 15:18
     */
    public JsonResult queryReportFormData(ReportFormDataDto equipListRequestDto) {
        JSONObject result = new JSONObject();
        String groupCode = equipListRequestDto.getGroupCode();
        String projectId = equipListRequestDto.getProjectId();
        String objectId = equipListRequestDto.getObjectId();
        Integer page = equipListRequestDto.getPage();
        Integer size = equipListRequestDto.getSize();
        JSONArray header = new JSONArray();
        //首先根据groupCode、projectId、设备ID获取设备信息 TODO
        JSONObject pointJson = new JSONObject();
        pointJson.put("objectId", "Eq11010500019be1af26b6db4e4ea58e9287212b178b");
        pointJson.put("classCode", "ACATAH");
        pointJson.put("returnAirTemp", "Eq11010500019be1af26b6db4e4ea58e9287212b178b-1001");
        pointJson.put("faultStatus", "Eq11010500019be1af26b6db4e4ea58e9287212b178b-1002");
        pointJson.put("objectName", "组合空调-1002");
        //查询iotdb获取数据
        if (pointJson != null && pointJson.size() > 0) {
            // String classCode = pointJson.getString("classCode");
            //存放属性 propertyName -> meter-funcid
            Map<String, String> meterMap = new HashMap<>();
            //根据groupCode、projectId、classCode获取点位信息 TODO
            List<EquipPointDTO> infoPointList = new ArrayList<>();
            //默认添加一个时间
            EquipPointDTO timeInfoPoint = new EquipPointDTO();
            timeInfoPoint.setCode("time");
            timeInfoPoint.setName("记录时间");
            timeInfoPoint.setFormatter(DateUtils.FMT_YYYYMMDDHHMMSS);
            header.add(timeInfoPoint);
            EquipPointDTO timeInfoPoint1 = new EquipPointDTO();
            timeInfoPoint1.setCode("returnAirTemp");
            timeInfoPoint1.setDataType("DOUBLE");
            timeInfoPoint1.setName("回风温度");
            timeInfoPoint1.setUnit("℃");
            EquipPointDTO timeInfoPoint2 = new EquipPointDTO();
            timeInfoPoint2.setCode("faultStatus");
            timeInfoPoint2.setDataType("BOOLEAN");
            timeInfoPoint2.setName("故障状态");
            infoPointList.add(timeInfoPoint1);
            infoPointList.add(timeInfoPoint2);
            if (!CollectionUtils.isEmpty(infoPointList)) {
                for (EquipPointDTO infoCode : infoPointList) {
                    String propertyCode = infoCode.getCode();
                    String meter = pointJson.getString(infoCode.getCode());
                    meterMap.put(propertyCode, meter);
                    header.add(infoCode);
                }
                equipListRequestDto.setProperty2Meter(meterMap);
            }
            //TODO
            //		{
            //            {
            //                "code":"returnAirTemp",
            //                    "dataType":"DOUBLE",
            //                    "name":"回风温度",
            //                    "unit":"℃"
            //            },
            //            {
            //                "code":"faultStatus",
            //                    "dataType":"BOOLEAN",
            //                    "name":"故障状态"
            //            }
            //		}
            result.put("header", header);
        }
        //查询历史数据
        String period = equipListRequestDto.getPeriod();
        List<Map<String, String>> list = new ArrayList<>();
        Integer totalSize = 0;
        try {
            //注释原来查询逻辑
            String querySql = "";
            if (StringUtils.isNotEmpty(period) && period.equals("5m")) {
                querySql = iotDBUtil.assemblingQuerySql(equipListRequestDto);
                list = iotDBUtil.queryData(querySql, equipListRequestDto);
            } else {
                querySql = iotDBUtil.assemblingGroupByQuerySql(equipListRequestDto);
                list = iotDBUtil.queryGroupByData(querySql, equipListRequestDto);
            }
        } catch (Exception e) {
            logger.info("查询iotDB异常：",e.getMessage());
        }
        if (list != null && list.size() > 0) {
            if (ObjectUtil.isNotEmpty(page) && ObjectUtil.isNotEmpty(size)) {
                totalSize = list.size();
                int skip = (page - 1) * size;
                list = list.stream().skip(skip).limit(size).collect(Collectors.toList());
            }
        }
        result.put("dataList", list);
        result.put("totalSize", totalSize);
        result.put("objectName", pointJson.get("objectName"));
        return JsonResult.Success().setData(result);
    }


    /**
     * @description: 导出报表数据
     * @param: reportFormDataExportDto
     * @return:
     * @author LiuRS
     * @date: 2023/8/1 15:18
     */
    public void exportReportFormData(ReportFormDataExportDto reportFormDataExportDto, HttpServletResponse response) throws IOException {
        List<String> objectIds = reportFormDataExportDto.getObjectId();
        String projectId = reportFormDataExportDto.getProjectId();
        String classCode = reportFormDataExportDto.getClassCode();
        ReportFormDataDto reportFormDataDto = new ReportFormDataDto();
        BeanUtils.copyProperties(reportFormDataExportDto, reportFormDataDto);
        String xlsFileName = "";
        //TODO 通过设备ids获取设备信息
        List<EquipListModel> equipList = new ArrayList<>();
        EquipListModel mode = new EquipListModel();
        mode.setObjectId("Eq11010500019be1af26b6db4e4ea58e9287212b178b");
        mode.setName("KW_1F_4");
        EquipListModel mode1 = new EquipListModel();
        mode1.setObjectId("Eq210211021025ec0249e4fe47ee9f0a283c81beaf7d");
        mode1.setName("KW_1F_3");
        equipList.add(mode);
        equipList.add(mode1);
        //TODO 通过设备类型获取设备类型详细信息
        ClassInfoModel classInfo = new ClassInfoModel();
        classInfo.setCode("ACATAH");
        classInfo.setName("空调机组");
        String name = classInfo.getName();
        ExcelWriter writer = ExcelUtil.getBigWriter();
        boolean firstSheet = true;
        for (EquipListModel equip : equipList) {
            if (firstSheet) {
                writer.renameSheet(name + equip.getName());
                firstSheet = false;
            } else {
                writer.setSheet(name + equip.getName());
            }
            // 设置所有列为自动宽度，不考虑合并单元格
            SXSSFSheet sheet = (SXSSFSheet) writer.getSheet();
            sheet.trackAllColumnsForAutoSizing();
            reportFormDataDto.setObjectId(equip.getObjectId());
            JsonResult jsonResult = queryReportFormData(reportFormDataDto);
            JSONObject jsonObject = (JSONObject) JSON.toJSON(jsonResult.getData());
            List<PointInfoModel> headers= JSON.parseArray(JSON.toJSONString(jsonObject.get("header")), PointInfoModel.class);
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
            String startTime = ConvertUtil.transferDateFormat(reportFormDataDto.getStartTime(),  "yyyyMMddHHmmss", "yyyy-MM-dd-HH-mm");
            String endTime = ConvertUtil.transferDateFormat(reportFormDataDto.getEndTime(),  "yyyyMMddHHmmss", "yyyy-MM-dd-HH-mm");
            String describe = "报表生成时间段:" + startTime + "~" + endTime + "  设备名称：" + equip.getName();
            writer.merge(mergeSize, describe);
            ArrayList<String> headRow = new ArrayList();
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
                int columnWidth = (sheet.getColumnWidth(i) * 16 / 10) > 30000 ? 30000 : (sheet.getColumnWidth(i) * 16 / 10);
                sheet.setColumnWidth(i, columnWidth);
            }
        }

        //保存报表用户操作运行日志
        String operateDetail = "导出报表：" + xlsFileName;
//        logUtils.log(operateDetail, groupCode, projectId, LOG_REPORT_MANAGEMENT, LogConstant.SourceType.user);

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
     * @return:
     */
    public JsonResult queryReportHistoryCureAvg(QueryReportHistoryCurveAvgDto queryReportHistoryCurveDto) {
        JSONObject jsonObject = null;
        try {
            //获取多个楼层sql
            List<String> querySql = iotDBUtil.assemblingCurveAvgSql(queryReportHistoryCurveDto);
            jsonObject = iotDBUtil.queryCurveAvgData(querySql, queryReportHistoryCurveDto);
        } catch (Exception e) {
            e.printStackTrace();
        }

        return JsonResult.Success().setData(jsonObject);
    }

    /**
     * @description: 查询单个点位历史曲线（趋势图）
     * @param: queryReportHistoryCurveDto
     * @return:
     */
    public JsonResult queryReportHistoryCure(QueryReportHistoryCurveDto queryReportHistoryCurveDto) {
        List<Map<String, String>> list = null;
        try {
            String querySql = iotDBUtil.assemblingCurveSql(queryReportHistoryCurveDto);
            list = iotDBUtil.queryCurveData(querySql, queryReportHistoryCurveDto);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return JsonResult.Success().setData(list);
    }

    public JsonResult queryReportHistoryPlayback(ReportFormDataDto reportFormDataDto) {
        String groupCode = reportFormDataDto.getGroupCode();
        JSONObject result = new JSONObject();
        String projectId = reportFormDataDto.getProjectId();
        String objectId = reportFormDataDto.getObjectId();
        String classCode = reportFormDataDto.getClassCode();
        //分页按照时间处理
        JSONObject rsultMap = new JSONObject();
        LocalDateTime startLdt = DateConvertUtil.parse(reportFormDataDto.getStartTime());
        LocalDateTime endLdt = DateConvertUtil.parse(reportFormDataDto.getEndTime());
        //分页参数
        Integer size = reportFormDataDto.getSize();
        Integer page = reportFormDataDto.getPage();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
        String startDate = startLdt.format(formatter);
        String endDate = endLdt.format(formatter);
        JSONArray header = new JSONArray();
        //存放属性 propertyName -> meter-funcid
        Map<String, String> meterMap = new HashMap<>();
        List<Map<String, String>> list = null;
        DmpInParam objectParam = new DmpInParam();
        objectParam.setId(objectId);
        objectParam.setProjectId(projectId);
        Object objectData = dmpFeignClient.getObjectDataByIdFeign(objectParam).getData();
        EquipListModel equipData = JSON.parseObject(JSON.toJSONString(objectData), EquipListModel.class);
        DmpInParam param = new DmpInParam();
        JSONObject condition = new JSONObject();
        condition.put("classCode", classCode);
        param.setProjectId(projectId);
        param.setCondition(condition);
        JSONArray data = dmpFeignClient.listPointDefinerFeign(param).getData();
        try {
            List<PointInfoModel> pointData= JSON.parseArray(JSON.toJSONString(data), PointInfoModel.class);

        List<JSONObject> dataQueryDTOList = new ArrayList<>();
        //默认添加时间字段
        PointInfoModel timeInfoPointDict = new PointInfoModel();
        timeInfoPointDict.setCode("time");
        timeInfoPointDict.setName("记录时间");
        timeInfoPointDict.setFormatter(DateConvertUtil.SDFSECOND);
        header.add(timeInfoPointDict);
        if (equipData !=null){
//            Set<String> objInfoCodeSet = equipData.keySet();
            if (!CollectionUtils.isEmpty(pointData)) {
                //获取到动态信息点
                Set<String> dictInfoCodeSet = pointData.stream().filter( e-> {
                    boolean filter = ! e.getFirstTag().contains("设定参数");
                    return filter;
                }).map(PointInfoModel::getCode).collect(Collectors.toSet());
                Map<String, PointInfoModel> infoPointCodeMap = pointData.stream().collect(Collectors.toMap(PointInfoModel::getCode, item -> item, (k1, k2) -> k1));
                //取交集，绑定信息点
                Set<String> infoCodeSet = new HashSet<>();
//                infoCodeSet.addAll(objInfoCodeSet);
                infoCodeSet.retainAll(dictInfoCodeSet);
                for (String infoCode : infoCodeSet) {
                    JSONObject tmpDataQueryDTO = new JSONObject();
                    meterMap.put(infoCode, objectId);
                    tmpDataQueryDTO.put("infoCode",infoCode);
                    tmpDataQueryDTO.put("objectId",objectId);
                    dataQueryDTOList.add(tmpDataQueryDTO);
                    //完整信息点信息
                    PointInfoModel infoPointDictDTO = infoPointCodeMap.get(infoCode);
                    //返回的简要的信息点格式
                    PointInfoModel tmpInfoPointDict = new PointInfoModel();
                    tmpInfoPointDict.setCode(infoPointDictDTO.getCode());
                    tmpInfoPointDict.setName(infoPointDictDTO.getName());
                    tmpInfoPointDict.setUnit(infoPointDictDTO.getUnit());
                    tmpInfoPointDict.setDataType(infoPointDictDTO.getDataType());
                    tmpInfoPointDict.setFormatter(infoPointDictDTO.getFormatter());
                    header.add(tmpInfoPointDict);
                }
                reportFormDataDto.setProperty2Meter(meterMap);
            }
        }
        }catch (Exception e){
            e.printStackTrace();
        }
        //查询历史数据
        try {
            //注释原来查询逻辑
            String querySql = "";
            querySql = iotDBUtil.assemblingQuerySql(reportFormDataDto);
            list = iotDBUtil.queryDataOriginal(querySql, reportFormDataDto);
        } catch (Exception e) {

        }
        /*if (objJson != null && objJson.size() > 0) {
            Set<String> objInfoCodeSet = objJson.keySet();
            String classCode = objJson.getString("classCode");
            //查询字典信息点
            List<InfoPointDictDTO> infoPointDictDTOList = dictService.queryInfoPointDictList(groupCode, projectId, classCode);
            List<DataQueryDTO> dataQueryDTOList = new ArrayList<>();
            //默认添加时间字段
            InfoPointDictDTO timeInfoPointDict = new InfoPointDictDTO();
            timeInfoPointDict.setCode("time");
            timeInfoPointDict.setName("记录时间");
            timeInfoPointDict.setFormatter(DateUtils.SDFSECOND);
            header.add(timeInfoPointDict);
            if (!CollectionUtils.isEmpty(infoPointDictDTOList)) {
                //获取到动态信息点
                Set<String> dictInfoCodeSet = infoPointDictDTOList.stream().filter(o -> {
                    boolean filter = !EnumCategory.STATIC.equals(o.getCategory());
                    filter = !StringUtil.getString(o.getFirstTag()).contains("设定参数") && filter;
                    return filter;
                }).map(InfoPointDictDTO::getCode).collect(Collectors.toSet());
                Map<String, InfoPointDictDTO> infoPointCodeMap = infoPointDictDTOList.stream().collect(Collectors.toMap(InfoPointDictDTO::getCode, item -> item, (k1, k2) -> k1));
                //取交集，绑定信息点
                Set<String> infoCodeSet = new HashSet<>();
                infoCodeSet.addAll(objInfoCodeSet);
                infoCodeSet.retainAll(dictInfoCodeSet);
                for (String infoCode : infoCodeSet) {
                    DataQueryDTO tmpDataQueryDTO = new DataQueryDTO();
                    String meter = objJson.getString(infoCode);
                    meterMap.put(infoCode, meter);
                    tmpDataQueryDTO.setInfoCode(infoCode);
                    tmpDataQueryDTO.setObjectId(objectId);
                    dataQueryDTOList.add(tmpDataQueryDTO);
                    //完整信息点信息
                    InfoPointDictDTO infoPointDictDTO = infoPointCodeMap.get(infoCode);
                    //返回的简要的信息点格式
                    InfoPointDictDTO tmpInfoPointDict = new InfoPointDictDTO();
                    tmpInfoPointDict.setCode(infoPointDictDTO.getCode());
                    tmpInfoPointDict.setName(infoPointDictDTO.getName());
                    tmpInfoPointDict.setUnit(infoPointDictDTO.getUnit());
                    tmpInfoPointDict.setDataType(infoPointDictDTO.getDataType());
                    tmpInfoPointDict.setFormatter(infoPointDictDTO.getFormatter());
                    header.add(tmpInfoPointDict);
                }
                queryReportHistoryDataDto.setProperty2Meter(meterMap);
            }
            //查询历史数据
            try {
                //注释原来查询逻辑
                String querySql = "";
                querySql = iotDBUtil.assemblingQuerySql(queryReportHistoryDataDto);
                list = iotDBUtil.queryDataOriginal(querySql, queryReportHistoryDataDto);
            } catch (Exception e) {

            }
        }*/
        List<Map<String, String>> resultlist = null;
        int totalSize = 0;
        if (list != null && list.size() > 0) {
            resultlist = list.stream().map(item -> (Map<String, String>) item).sorted(Comparator.comparing(item -> item.get("time"))).collect(Collectors.toList());
            totalSize = resultlist.size();
            if (ObjectUtil.isNotEmpty(page) && ObjectUtil.isNotEmpty(size)) {
                int skip = (page - 1) * size;
                resultlist = resultlist.stream().skip(skip).limit(size).collect(Collectors.toList());
            }
        }
        result.put("totalSize", totalSize);
        result.put("dataList", resultlist);
        result.put("header", header);
//        result.put("objectName", objJson.getString("name"));
        return null;
    }
}
