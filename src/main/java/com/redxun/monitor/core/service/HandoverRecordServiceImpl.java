package com.redxun.monitor.core.service;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.io.IoUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.poi.excel.ExcelUtil;
import cn.hutool.poi.excel.ExcelWriter;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.nacos.api.config.annotation.NacosValue;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.redxun.api.feign.OrgPosClient;
import com.redxun.common.base.db.BaseDao;
import com.redxun.common.base.db.BaseService;
import com.redxun.common.base.entity.JsonPageResult;
import com.redxun.common.base.entity.JsonResult;
import com.redxun.common.service.impl.SuperServiceImpl;
import com.redxun.core.dto.SystemOperationLogSaveDto;
import com.redxun.core.util.date.DateUtils;
import com.redxun.monitor.core.dto.HandoverRecordDTO;
import com.redxun.monitor.core.dto.UserDTO;
import com.redxun.monitor.core.entity.HandoverRecord;
import com.redxun.monitor.core.entity.HandoverRecordComment;
import com.redxun.monitor.core.entity.ShiftTypeConfig;
import com.redxun.monitor.core.mapper.HandoverRecordMapper;
import com.redxun.monitor.util.ConvertUtil;
import com.redxun.monitor.util.DateConvertUtil;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.xssf.streaming.SXSSFSheet;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.time.LocalDateTime;
import java.util.*;

/**
 * [交接班记录表]业务服务类
 */
@Service
public class HandoverRecordServiceImpl extends SuperServiceImpl<HandoverRecordMapper, HandoverRecord> implements BaseService<HandoverRecord> {

    @Resource
    private HandoverRecordMapper handoverRecordMapper;

    @Autowired
    private ShiftTypeConfigServiceImpl shiftTypeConfigService;

    @Autowired
    private OrgPosClient orgPosClient;

    @Value(value = "${wzt.tenantId}")
    private String wztTenantId;

    @Autowired
    SystemOperationLogServiceImpl operationLogService;

    @Override
    public BaseDao<HandoverRecord> getRepository() {
        return handoverRecordMapper;
    }

    /**
     * 查询交接班记录
     *
     * @param handoverRecordDto
     * @return
     */
    public JsonPageResult queryHandoverRecord(HandoverRecordDTO handoverRecordDto) {
        IPage<HandoverRecord> memberPage = new Page<>(handoverRecordDto.getPage(), handoverRecordDto.getSize(), true);
        QueryWrapper<HandoverRecord> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(StringUtils.isNotEmpty(handoverRecordDto.getProjectId()), HandoverRecord::getProjectId, handoverRecordDto.getProjectId())
                .eq(StringUtils.isNotEmpty(handoverRecordDto.getHandoverState()), HandoverRecord::getHandoverState, handoverRecordDto.getHandoverState())
                .eq(StringUtils.isNotEmpty(handoverRecordDto.getHandoverPersonId()), HandoverRecord::getHandoverPersonId, handoverRecordDto.getHandoverPersonId())
                .eq(StringUtils.isNotEmpty(handoverRecordDto.getShiftType()), HandoverRecord::getShiftType, handoverRecordDto.getShiftType())
                .eq(StringUtils.isNotEmpty(handoverRecordDto.getHandoverShiftId()), HandoverRecord::getHandoverShiftId, handoverRecordDto.getHandoverShiftId())
                .eq(StringUtils.isNotEmpty(handoverRecordDto.getRecipientId()), HandoverRecord::getRecipientId, handoverRecordDto.getRecipientId())
                .eq(HandoverRecord::getValid, "1")
                .orderByDesc(HandoverRecord::getHandoverTime)
                .like(StringUtils.isNotEmpty(handoverRecordDto.getHandoverContent()), HandoverRecord::getHandoverContent, handoverRecordDto.getHandoverContent());
        if (!Objects.isNull(handoverRecordDto.getStartTime()) && !Objects.isNull(handoverRecordDto.getEndTime())) {
            queryWrapper.lambda().between(HandoverRecord::getHandoverTime, handoverRecordDto.getStartTime(), handoverRecordDto.getEndTime());
        }
        IPage<HandoverRecord> handoverRecordPage = handoverRecordMapper.selectPage(memberPage, queryWrapper);
        IPage<HandoverRecordDTO> handoverShiftPage = ConvertUtil.pageVo(handoverRecordPage, HandoverRecordDTO.class);
        ShiftTypeConfig shiftType = new ShiftTypeConfig();
        shiftType.setProjectId(handoverRecordDto.getProjectId());
        Map<String, String> data = shiftTypeConfigService.queryShiftTypeConfigMap(shiftType);
        Map<String, String> handoverShiftStateMap = new HashMap<>(16);
        //:0-待接班；1-已接班
        handoverShiftStateMap.put("0", "待接班");
        handoverShiftStateMap.put("1", "接班成功");
        handoverShiftPage.getRecords().forEach(handoverRecord -> {
            handoverRecord.setShiftName(data.get(handoverRecord.getShiftType()));
            handoverRecord.setHandoverStateName(handoverShiftStateMap.get(handoverRecord.getHandoverState()));
        });
        JsonPageResult result = JsonPageResult.getSuccess("");
        result.setPageData(handoverShiftPage);
        return result;
    }

    /**
     * 接班记录保存
     *
     * @param handoverRecordDto
     * @return
     */
    public JsonResult<HandoverRecordDTO> saveHandoverRecord(HandoverRecordDTO handoverRecordDto) {
        HandoverRecord handoverRecord = new HandoverRecord();
        BeanUtils.copyProperties(handoverRecordDto, handoverRecord);
        if (StringUtils.isNotEmpty(handoverRecordDto.getHandoverPersonId())) {
            String userName = getUserName(handoverRecordDto.getHandoverPersonId());
            handoverRecord.setHandoverPersonName(userName);
        }
        handoverRecord.setHandoverState("0");
        handoverRecord.setHandoverTime(new Date());
        try {
            handoverRecordMapper.insert(handoverRecord);
            //添加交班日志
            ShiftTypeConfig shiftType = new ShiftTypeConfig();
            shiftType.setProjectId(handoverRecordDto.getProjectId());
            Map<String, String> data = shiftTypeConfigService.queryShiftTypeConfigMap(shiftType);
            String nowDate = DateUtils.formatNow("yyyy-MM-dd");
            SystemOperationLogSaveDto logSaveDto = new SystemOperationLogSaveDto();
            logSaveDto.setLogSource("user");
            logSaveDto.setGroupCode("WD");
            logSaveDto.setUserId(handoverRecordDto.getPersonId());
            logSaveDto.setProjectId(handoverRecordDto.getProjectId());
            logSaveDto.setModule("交接班");
            logSaveDto.setSystemType("JIAOBAN");
            StringBuffer details = new StringBuffer();
            details.append("user").append("增加了【").append(nowDate).append("】【").append(data.get(handoverRecordDto.getShiftType()))
                    .append("】交接记录");
            logSaveDto.setDetails(details.toString());
            operationLogService.insertBatch(Collections.singletonList(logSaveDto));
        } catch (Exception e) {
            return JsonResult.Fail("交班失败");
        }
        return JsonResult.Success().setData("交班成功");
    }

    /**
     * 编辑交接班记录
     *
     * @param handoverRecord
     * @return
     */
    public JsonResult<HandoverRecordDTO> updateHandoverRecord(HandoverRecord handoverRecord) {
        try {
            handoverRecordMapper.updateById(handoverRecord);
        } catch (Exception e) {
            return JsonResult.getFailResult("编辑交接班记录失败" + e.getMessage());
        }
        return JsonResult.Success("编辑交接班记录成功");
    }

    /**
     * 添加批注
     *
     * @param handoverRecord
     * @return
     */
    public JsonResult addAnnotation(HandoverRecordDTO handoverRecord) {
        try {
            QueryWrapper<HandoverRecord> queryWrapper = new QueryWrapper<>();
            queryWrapper.lambda().eq(HandoverRecord::getHandoverShiftId, handoverRecord.getHandoverShiftId());
            HandoverRecord handoverRecordResult = handoverRecordMapper.selectOne(queryWrapper);
            JSONArray commentList = handoverRecordResult.getComments();
            commentList = CollectionUtil.isEmpty(commentList) ? new JSONArray() : commentList;
            HandoverRecordComment comment = new HandoverRecordComment();
            comment.setCommentDetail(handoverRecord.getCommentDetail());
            comment.setCommentTime(ConvertUtil.getNewDateTime());
            comment.setPersonId(handoverRecord.getPersonId());
            comment.setPersonName(getUserName(handoverRecord.getPersonId()));
            commentList.add(comment);
            UpdateWrapper<HandoverRecord> updateWrapper = new UpdateWrapper<>();
            updateWrapper.lambda().set(HandoverRecord::getComments, JSONObject.toJSONString(commentList))
                    .eq(HandoverRecord::getHandoverShiftId, handoverRecord.getHandoverShiftId());
            update(updateWrapper);
        } catch (Exception e) {
            return JsonResult.Fail("批注失败");
        }
        return JsonResult.Success().setData("批注成功");
    }


    /**
     * 根据userId获取用户名
     *
     * @param userId
     * @return
     */
    private String getUserName(String userId) {
        JsonResult userInfo = orgPosClient.getUserInfo("", userId, wztTenantId, "");
        log.warn("查询交班人员信息为：" + userInfo);
        if (userInfo != null && userInfo.getData() != null) {
            // 将 JSON 字符串转换为 List<User> 对象
            List<UserDTO> userList = JSON.parseArray(JSON.toJSONString(userInfo.getData()), UserDTO.class);
            log.warn("转为list：" + userList);
            log.warn("交班人员：" + userList.get(0).getFullName());
            return userList.get(0).getFullName();
        }
        return "";
    }

    /**
     * 查询交班人、接班人
     *
     * @param handoverRecord
     * @return
     */
    public JsonResult queryHandoverUser(HandoverRecordDTO handoverRecord) {
        Map<String, List<UserDTO>> userList = new HashMap<>(16);
        String projectId = handoverRecord.getProjectId();
        Date startTime = handoverRecord.getStartTime();
        Date endTime = handoverRecord.getEndTime();
        //交班人
        List<UserDTO> handoverUser = handoverRecordMapper.selectHandoverUser(projectId, startTime, endTime);
        //接班人
        List<UserDTO> recipientUser = handoverRecordMapper.selectRecipientUser(projectId, startTime, endTime);
        userList.put("handoverUser", handoverUser);
        userList.put("recipientUser", recipientUser);
        return JsonResult.Success().setData(userList);
    }

    /**
     * 保存接班记录
     *
     * @param handoverRecord
     * @return
     */
    public JsonResult saveRecipientRecord(HandoverRecordDTO handoverRecord) {
        HandoverRecord record = new HandoverRecord();
        record.setHandoverShiftId(handoverRecord.getHandoverShiftId());
        record.setRecipientName(getUserName(handoverRecord.getPersonId()));
        record.setRecipientId(handoverRecord.getPersonId());
        record.setRecipientTime(handoverRecord.getRecipientTime());
        record.setHandoverState("1");
        try {
            handoverRecordMapper.updateById(record);
            //添加操作日志
            ShiftTypeConfig shiftType = new ShiftTypeConfig();
            shiftType.setProjectId(handoverRecord.getProjectId());
            Map<String, String> data = shiftTypeConfigService.queryShiftTypeConfigMap(shiftType);
            String recipientTime = DateUtils.formatStr("yyyy-MM-dd", handoverRecord.getRecipientTime());
            SystemOperationLogSaveDto logSaveDto = new SystemOperationLogSaveDto();
            logSaveDto.setLogSource("user");
            logSaveDto.setGroupCode("WD");
            logSaveDto.setUserId(handoverRecord.getPersonId());
            logSaveDto.setProjectId(handoverRecord.getProjectId());
            logSaveDto.setModule("交接班");
            logSaveDto.setSystemType("JIEBAN");
            StringBuffer details = new StringBuffer();
            details.append("user").append("接班【").append(recipientTime).append("】【").append(data.get(handoverRecord.getShiftType()))
                    .append("】");
            logSaveDto.setDetails(details.toString());
            operationLogService.insertBatch(Collections.singletonList(logSaveDto));
        } catch (Exception e) {
            return JsonResult.Fail("接班失败");
        }
        return JsonResult.Success().setData("接班成功");

    }

    /**
     * 导出交接班记录
     *
     * @param handoverRecord
     * @param response
     * @throws IOException
     */
    public void exportHandoverRecord(HandoverRecordDTO handoverRecord, HttpServletResponse response) throws IOException {
        JsonPageResult result = queryHandoverRecord(handoverRecord);
        List<HandoverRecordDTO> listRecord = new ArrayList<>();
        if (result != null && result.getResult() != null) {
            listRecord = result.getResult().getData();
        }
        JSONObject fields = new JSONObject();
        fields.put("remark", "备注");
        fields.put("comments", "批注");
        fields.put("shiftName", "班次");
        fields.put("shiftType", "班次");
        fields.put("recipientId", "接班人Id");
        fields.put("handoverTime", "交班时间");
        fields.put("handoverAlarm", "报警处理交接内容");
        fields.put("handoverState", "交接班状态");
        fields.put("recipientName", "接班人名称");
        fields.put("recipientTime", "接班时间");
        fields.put("handoverContent", "交班工作内容");
        fields.put("handoverShiftId", "交接班记录唯一标识");
        fields.put("handoverPersonId", "交班人id");
        fields.put("handoverStateName", "交接班状态");
        fields.put("handoverPersonName", "交班人");
        JSONArray headers = new JSONArray();
        headers.add("shiftName");
        headers.add("handoverTime");
        headers.add("handoverPersonName");
        headers.add("recipientTime");
        headers.add("recipientName");
        headers.add("handoverAlarm");
        headers.add("handoverContent");
        headers.add("remark");
        headers.add("comments");
        headers.add("handoverStateName");
        String name = "交接班";
        LocalDateTime now = LocalDateTime.now();
        String xlsFileName = StrUtil.format("{}-{}.xlsx", name, DateConvertUtil.format(now, "yyyy-MM-dd"));
        ExcelWriter writer = ExcelUtil.getBigWriter();
        // 设置所有列为自动宽度，不考虑合并单元格
        SXSSFSheet sheet = (SXSSFSheet) writer.getSheet();
        sheet.trackAllColumnsForAutoSizing();
        List<String> rowHead = new ArrayList<>();
        for (int i = 0; i < headers.size(); i++) {
            String headerCode = headers.getString(i);
            String headerName = fields.getString(headerCode);
            writer.addHeaderAlias(headerCode, headerName);
            rowHead.add(headerName);
        }
        int mergeSize = headers.size() > 2 ? headers.size() - 1 : 2;
        writer.merge(mergeSize, "交接班记录表");
        String formatNow = DateConvertUtil.format(now, "yyyy/MM/dd");
        String describe = "报表类型:交接班 {} 导出时间:{}";
        describe = StrUtil.format(describe, System.lineSeparator(), formatNow);
        writer.merge(mergeSize, describe);
        //isWriteKeyAsHead为true的时候自动添加表头，与writeHeadRow不能同时存在，否则为双表头
        writer.writeHeadRow(rowHead);
        //表头冻结
        writer.setOnlyAlias(true);
        //setOnlyAlias必须在Write之前添加，否则总会在第一列多产生一个表头，也就是是说事后诸葛亮是不生效的
        writer.write(listRecord, false);
        // 此方法必须在指定列数据完全写出后调用才有效
        //   writer.autoSizeColumnAll();  write方法中列数量变成了-1，导致autoSizeColumnAll不生效
        for (int i = 0; i < headers.size(); i++) {
            // 调整每一列宽度
            sheet.autoSizeColumn((short) i);
            // 解决自动设置列宽中文失效的问题
            int columnWidth = Math.min((sheet.getColumnWidth(i) * 16 / 10), 30000);
            sheet.setColumnWidth(i, columnWidth);
        }
        xlsFileName = URLEncoder.encode(xlsFileName, "UTF-8");
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet;charset=utf-8");
        response.setHeader("Content-Disposition", "attachment;filename=" + xlsFileName);
        ServletOutputStream out = response.getOutputStream();
        writer.flush(out, true);
        writer.close();
        IoUtil.close(out);
    }

}
