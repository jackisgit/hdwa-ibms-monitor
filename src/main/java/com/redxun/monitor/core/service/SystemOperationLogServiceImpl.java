package com.redxun.monitor.core.service;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.DatePattern;
import cn.hutool.core.lang.UUID;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.ExcelWriter;
import com.alibaba.excel.write.metadata.WriteSheet;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.nacos.api.config.annotation.NacosValue;
import com.google.common.base.Enums;
import com.redxun.api.feign.JpaasUserClient;
import com.redxun.common.base.entity.JsonResult;
import com.redxun.core.dto.SystemOperationLogSaveDto;
import com.redxun.core.enums.LogSystemType;
import com.redxun.core.enums.ProjectModule;
import com.redxun.core.feign.ConfigFeignClient;
import com.redxun.core.util.date.DateUtils;
import com.redxun.monitor.constants.SystemOperationLogConstant;
import com.redxun.monitor.core.dto.SystemOperationLogRequestDTO;
import com.redxun.monitor.core.dto.xinke.SysLogSendMessage;
import com.redxun.monitor.core.dto.xinke.UserLogSendMessage;
import com.redxun.monitor.core.entity.SystemOperationLog;
import com.redxun.monitor.core.entity.UserInfo;
import com.redxun.monitor.core.vo.SysLogExportVO;
import com.redxun.monitor.core.vo.SystemOperationLogVO;
import com.redxun.monitor.core.vo.UserLogExportVO;
import com.redxun.monitor.job.PushXinkeUtils;
import com.redxun.monitor.util.UserInfoUtil;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.elasticsearch.index.query.BoolQueryBuilder;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.search.sort.SortBuilders;
import org.elasticsearch.search.sort.SortOrder;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.elasticsearch.core.ElasticsearchRestTemplate;
import org.springframework.data.elasticsearch.core.query.IndexQuery;
import org.springframework.data.elasticsearch.core.query.IndexQueryBuilder;
import org.springframework.data.elasticsearch.core.query.NativeSearchQuery;
import org.springframework.data.elasticsearch.core.query.NativeSearchQueryBuilder;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author szj
 * @createTime 2023/9/7
 * @description 系统日志业务service
 */

@Service
@Slf4j
public class SystemOperationLogServiceImpl {

    @Autowired
    private ElasticsearchRestTemplate elasticsearchRestTemplate;

    @Autowired
    UserInfoUtil userInfoUtil;

    @Autowired
    JpaasUserClient userClient;

    @Value(value = "${wzt.huiyun.appId}")
    private String wztHuiyunAppId;

    @Value(value = "${wzt.tenantId}")
    private String wztTenantId;

    @Autowired
    private ConfigFeignClient configFeignClient;

    @Resource
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private PushXinkeUtils pushXinkeUtils;

    /**
     * 运行日志分页查询
     *
     * @param operationLogRequestDto
     * @return
     */
    public Map<String, Object> queryPage(SystemOperationLogRequestDTO operationLogRequestDto) {
        NativeSearchQuery searchQueryBuilder = buildMySearchQuery(operationLogRequestDto, true);
        final val search = elasticsearchRestTemplate.search(searchQueryBuilder, SystemOperationLog.class);
        long count = elasticsearchRestTemplate.count(searchQueryBuilder, SystemOperationLog.class);
        final val collect = search.get().map(item -> item.getContent()).collect(Collectors.toList());
        List<SystemOperationLogVO> logVoList = transforDict(collect);
        Map<String, Object> res = new HashMap<>();
        res.put("list", logVoList);
        res.put("total", count);
        return res;
    }

    private List<SystemOperationLogVO> transforDict(List<SystemOperationLog> logList) {
        List<SystemOperationLogVO> logVoList = new ArrayList<>();
        if (CollectionUtil.isNotEmpty(logList)) {
            for (SystemOperationLog log : logList) {
                SystemOperationLogVO operatorLogVo = new SystemOperationLogVO();
                BeanUtils.copyProperties(log, operatorLogVo);
                operatorLogVo.setLoginUserId(ObjectUtils.defaultIfNull(log.getUserId(), "-"));
                operatorLogVo.setLogUserName(ObjectUtils.defaultIfNull(log.getUserName(), "-"));
                operatorLogVo.setRoleName(ObjectUtils.defaultIfNull(log.getRoleName(), "-"));
                operatorLogVo.setIpAddress(ObjectUtils.defaultIfNull(log.getIpAddress(), "-"));
                operatorLogVo.setSceneCode(ObjectUtils.defaultIfNull(log.getIbmsSceneCode(), ""));
                operatorLogVo.setClassCode(ObjectUtils.defaultIfNull(log.getIbmsClassCode(), ""));
                operatorLogVo.setClassName(ObjectUtils.defaultIfNull(log.getIbmsClassName(), ""));
                operatorLogVo.setDeviceCode(ObjectUtils.defaultIfNull(log.getDeviceCode(), ""));
                operatorLogVo.setDeviceName(ObjectUtils.defaultIfNull(log.getDeviceName(), ""));
                operatorLogVo.setSystemModule(Enums.getIfPresent(ProjectModule.class, ObjectUtils.defaultIfNull(log.getIbmsSceneCode(), "")).isPresent() ? ProjectModule.getTextByCode(log.getIbmsSceneCode()) : "");
                operatorLogVo.setSystemType(Enums.getIfPresent(LogSystemType.class, ObjectUtils.defaultIfNull(log.getSystemType(), "")).isPresent() ? LogSystemType.getTextByCode(log.getSystemType()) : "");
                //todo 是否需要转换
                //operatorLogVo.setSceneName(nameMap.getOrDefault(log.getIbmsSceneCode(), ""));
                logVoList.add(operatorLogVo);
            }
        }
        return logVoList;
    }

    /**
     * 构建查询条件
     *
     * @return
     */
    private NativeSearchQuery buildMySearchQuery(SystemOperationLogRequestDTO operationLogRequestDto, boolean queryType) {

        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();

        boolQueryBuilder.must(QueryBuilders.termQuery("logSource", operationLogRequestDto.getSource()));
        if (StrUtil.isNotBlank(operationLogRequestDto.getProjectGroup())) {
            boolQueryBuilder.must(QueryBuilders.termQuery("groupCode", operationLogRequestDto.getProjectGroup()));
        }
        //projectId：登录时传的值为0
        if (StrUtil.isNotBlank(operationLogRequestDto.getProjectId())) {
            boolQueryBuilder.must(QueryBuilders.termQuery("projectId", operationLogRequestDto.getProjectId()));
        }
        boolQueryBuilder.must(QueryBuilders.rangeQuery("createTime").gte(operationLogRequestDto.getBeginTime()).lte(operationLogRequestDto.getEndTime()));

        if (StrUtil.isNotBlank(operationLogRequestDto.getDetails())) {
            BoolQueryBuilder typeQueryBuilder = new BoolQueryBuilder();
            if (SystemOperationLogConstant.LOG_SOURCE_USER.equals(operationLogRequestDto.getSource())) {
                boolQueryBuilder.must(typeQueryBuilder
                        .should(QueryBuilders.matchPhraseQuery("details", operationLogRequestDto.getDetails()))
                        .should(QueryBuilders.matchPhraseQuery("userName", operationLogRequestDto.getDetails())));
            } else {
                boolQueryBuilder.must(typeQueryBuilder
                        .should(QueryBuilders.matchPhraseQuery("details", operationLogRequestDto.getDetails()))
                        .should(QueryBuilders.matchPhraseQuery("deviceName", operationLogRequestDto.getDetails())));
            }
        }

        //系统日志多一个查询条件
        if (SystemOperationLogConstant.LOG_SOURCE_SYS.equals(operationLogRequestDto.getSource())) {
            if (StrUtil.isNotBlank(operationLogRequestDto.getClassCode())) {
                boolQueryBuilder.must(QueryBuilders.termQuery("ibmsClassCode", operationLogRequestDto.getClassCode()));
            }
            if (StrUtil.isNotBlank(operationLogRequestDto.getSceneCode())) {
                boolQueryBuilder.must(QueryBuilders.termQuery("ibmsSceneCode", operationLogRequestDto.getSceneCode()));
            }
        }

        NativeSearchQueryBuilder searchQueryBuilder = new NativeSearchQueryBuilder();

        int pageIndex = operationLogRequestDto.getPageIndex() == null ? 1 : operationLogRequestDto.getPageIndex();
        int pageSize = operationLogRequestDto.getPageSize() == null ? 20 : operationLogRequestDto.getPageSize();
        searchQueryBuilder.withSort(SortBuilders.fieldSort("createTime").order(SortOrder.DESC));
        if (queryType) {
            searchQueryBuilder.withPageable(PageRequest.of(pageIndex - 1, pageSize));
        }
        return searchQueryBuilder.withQuery(boolQueryBuilder).build();
    }

    /**
     * 日志导出
     *
     * @param operationLogRequestDto
     * @param response
     */
    public void logExport(SystemOperationLogRequestDTO operationLogRequestDto, HttpServletResponse response) throws IOException {
        NativeSearchQuery searchQueryBuilder = buildMySearchQuery(operationLogRequestDto, false);
        final val search = elasticsearchRestTemplate.search(searchQueryBuilder, SystemOperationLog.class);
        final val collect = search.get().map(item -> item.getContent()).collect(Collectors.toList());
        List<SystemOperationLogVO> logVoList = transforDict(collect);

        //设置 Excel 文件名和表格名
        String source = operationLogRequestDto.getSource();
        String sheetName = SystemOperationLogConstant.LOG_SOURCE_USER.equals(source) ? "用户操作日志" : "系统运行日志";
        String fileName = sheetName + DateUtils.formatStr(DatePattern.NORM_DATE_PATTERN, new Date()) + StringUtils.SPACE + DateUtils.formatStr(DatePattern.PURE_TIME_PATTERN, new Date()) + ".xlsx"; // 文件名称
        fileName = java.net.URLEncoder.encode(fileName, "UTF-8");
        response.addHeader("Content-Disposition", "attachment;filename=" + fileName);
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet;charset=utf-8");

        ExcelWriter excelWriter = EasyExcel.write(response.getOutputStream()).build();
        //用户操作日志
        if (SystemOperationLogConstant.LOG_SOURCE_USER.equals(source)) {
            List<UserLogExportVO> exportVoList = new ArrayList<>();
            for (int i = 0; i < logVoList.size(); i++) {
                UserLogExportVO vo = new UserLogExportVO();
                BeanUtils.copyProperties(logVoList.get(i), vo);
                exportVoList.add(vo);
            }
            WriteSheet writeSheet = EasyExcel.writerSheet(0, sheetName).head(UserLogExportVO.class).build();
            excelWriter.write(exportVoList, writeSheet);
        } else {
            List<SysLogExportVO> exportVoList = new ArrayList<>();
            for (int i = 0; i < logVoList.size(); i++) {
                SysLogExportVO vo = new SysLogExportVO();
                BeanUtils.copyProperties(logVoList.get(i), vo);
                exportVoList.add(vo);
            }
            WriteSheet writeSheet = EasyExcel.writerSheet(0, sheetName).head(SysLogExportVO.class).build();
            excelWriter.write(exportVoList, writeSheet);
        }
        excelWriter.finish();
    }

    /**
     * 运行日志批量保存
     *
     * @param logSaveDtoList
     * @return
     */
    @Async("ESBatchInsertTaskExecutor")
    public void insertBatch(List<SystemOperationLogSaveDto> logSaveDtoList) {
        List<IndexQuery> queryList = convertAndBuildLogEntity(logSaveDtoList);
        if (!CollectionUtils.isEmpty(queryList)) {
            elasticsearchRestTemplate.bulkIndex(queryList, elasticsearchRestTemplate.getIndexCoordinatesFor(SystemOperationLog.class));
        }
    }

    private List<IndexQuery> convertAndBuildLogEntity(List<SystemOperationLogSaveDto> logSaveDtoList) {
        List<IndexQuery> res = new ArrayList<>();
        if (CollectionUtil.isNotEmpty(logSaveDtoList)) {
            for (SystemOperationLogSaveDto logSaveDto : logSaveDtoList) {
                SystemOperationLog log = new SystemOperationLog();
                BeanUtils.copyProperties(logSaveDto, log);
                if (StrUtil.isBlank(log.getCreateTime())) {
                    log.setCreateTime(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss").format(LocalDateTime.now()));
                }
                log.setId(UUID.fastUUID().toString(true));
                //查询用户信息
                UserInfo userInfo = userInfoUtil.getUserInfoByUserId(logSaveDto.getUserId());
                if (ObjectUtils.isNotEmpty(userInfo)) {
                    JSONObject param = new JSONObject();
                    param.put("appId", wztHuiyunAppId);
                    param.put("userNo", userInfo.getUserNo());
                    param.put("tenantId", wztTenantId);
                    //查询角色信息
                    JsonResult roleByAppIdAndUserNo = userClient.getRoleByAppIdAndUserNo(param);
                    if (ObjectUtils.isNotEmpty(roleByAppIdAndUserNo)) {
                        List<Object> result = (List) roleByAppIdAndUserNo.getData();
                        if (!CollectionUtils.isEmpty(result)) {
                            JSONObject jsonObject = JSON.parseObject(JSON.toJSONString(result.get(0)));
                            log.setRoleName(jsonObject.getString("name"));
                        }
                    }
                    log.setUserId(userInfo.getUserNo());
                    log.setUserName(userInfo.getFullName());
                    log.setDetails(log.getDetails().replace("user", "【" + userInfo.getFullName() + "】（" + userInfo.getUserNo() + "）"));
                }
                IndexQuery build = new IndexQueryBuilder().withObject(log).build();
                res.add(build);
            }
        }
        return res;
    }

    /**
     * 保存导出日志
     *
     * @param operationLogRequestDto
     */
    @Async("ESBatchInsertTaskExecutor")
    public void insertExportLog(SystemOperationLogRequestDTO operationLogRequestDto, HttpServletRequest request) {
//        HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest();
        SystemOperationLogSaveDto log = new SystemOperationLogSaveDto(request, operationLogRequestDto.getProjectGroup(),
                operationLogRequestDto.getProjectId(), operationLogRequestDto.getLoginUserId(), SystemOperationLogConstant.LOG_SOURCE_USER, LogSystemType.exportFile.name(), ProjectModule.reportforms.name(), operationLogRequestDto.getDetails());
        insertBatch(Arrays.asList(log));
    }

    /**
     * 查询用户操作日志
     *
     * @return
     */
    public List<UserLogSendMessage> queryUserLogList() {
        // 发送时间
        DateTimeFormatter df = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        String sendTime = df.format(LocalDateTime.now());

        // 获取项目id
        Map<String, String> projectMap = configFeignClient.getProjectRelationMap();

        String lastPushTime = (String) redisTemplate.opsForValue().get("DMP:USER_LOG:USERLOG_uniqueNo_lastPushTime");
        SystemOperationLogRequestDTO requestDto = new SystemOperationLogRequestDTO();
        if (StrUtil.isBlank(lastPushTime)) {
            requestDto.setBeginTime(df.format(LocalDateTime.of(LocalDate.now(), LocalTime.of(0, 0))));
            requestDto.setEndTime(sendTime);
        } else {
            requestDto.setBeginTime(ObjectUtil.defaultIfBlank(lastPushTime, df.format(LocalDateTime.of(LocalDate.now(), LocalTime.of(0, 0)))));
            requestDto.setEndTime(sendTime);
        }
        requestDto.setSource(SystemOperationLogConstant.LOG_SOURCE_USER);
        requestDto.setProjectGroup("WD");
        requestDto.setPageIndex(1);
        requestDto.setPageSize(10000);
        NativeSearchQuery searchQueryBuilder = buildMySearchQuery(requestDto, true);
        final val search = elasticsearchRestTemplate.search(searchQueryBuilder, SystemOperationLog.class);
        final val collect = search.get().map(item -> item.getContent()).collect(Collectors.toList());
        // 遍历组装数据
        List<UserLogSendMessage> res = new ArrayList<>();
        if (CollectionUtil.isNotEmpty(collect)) {
            // 操作批次号
            Map<String, Integer> batchNoMap = new HashMap<>();
            collect.stream().map(SystemOperationLog::getProjectId).distinct().forEach(projectId -> {
                batchNoMap.put(projectId, pushXinkeUtils.getBatchNo("DMP:USER_LOG:USERLOG_uniqueNo_", projectId));
            });
            for (SystemOperationLog log : collect) {
                String wdProjectId = projectMap.get(log.getProjectId());
                if (StringUtils.isNotBlank(wdProjectId)) {
                    UserLogSendMessage dto = new UserLogSendMessage();
                    dto.setMsgID(UUID.randomUUID().toString().replace("-", ""));
                    dto.setSendTime(sendTime);
                    dto.setBuildingCode(wdProjectId);
                    dto.setBatchNo(batchNoMap.get(log.getProjectId()));
                    dto.setOperationTime(log.getCreateTime());
                    dto.setCTX(log.getUserId());
                    dto.setIpAddress(ObjectUtils.defaultIfNull(log.getIpAddress(), "-"));
                    dto.setOperationDesc(log.getDetails());
                    dto.setOperationClass("用户操作日志");
                    res.add(dto);
                }
            }
        }
        redisTemplate.opsForValue().set("DMP:USER_LOG:USERLOG_uniqueNo_lastPushTime", sendTime);
        return res;
    }

    /**
     * 查询系统运行日志
     *
     * @return
     */
    public List<SysLogSendMessage> querySystemLogList() {
        // 发送时间
        DateTimeFormatter df = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        String sendTime = df.format(LocalDateTime.now());

        // 获取项目id
        Map<String, String> projectMap = configFeignClient.getProjectRelationMap();

        String lastPushTime = (String) redisTemplate.opsForValue().get("DMP:SYS_LOG:SYSLOG_uniqueNo_lastPushTime");
        SystemOperationLogRequestDTO requestDto = new SystemOperationLogRequestDTO();
        if (StrUtil.isBlank(lastPushTime)) {
            requestDto.setBeginTime(df.format(LocalDateTime.of(LocalDate.now(), LocalTime.of(0, 0))));
            requestDto.setEndTime(sendTime);
        } else {
            requestDto.setBeginTime(ObjectUtil.defaultIfBlank(lastPushTime, df.format(LocalDateTime.of(LocalDate.now(), LocalTime.of(0, 0)))));
            requestDto.setEndTime(sendTime);
        }
        requestDto.setPageIndex(1);
        requestDto.setPageSize(10000);
        requestDto.setSource(SystemOperationLogConstant.LOG_SOURCE_SYS);
        NativeSearchQuery searchQueryBuilder = buildMySearchQuery(requestDto, false);
        final val search = elasticsearchRestTemplate.search(searchQueryBuilder, SystemOperationLog.class);
        final val collect = search.get().map(item -> item.getContent()).collect(Collectors.toList());
        // 遍历组装数据
        List<SysLogSendMessage> res = new ArrayList<>();
        if (CollectionUtil.isNotEmpty(collect)) {
            // 操作批次号
            Map<String, Integer> batchNoMap = new HashMap<>();
            collect.stream().map(SystemOperationLog::getProjectId).distinct().forEach(projectId -> {
                batchNoMap.put(projectId, pushXinkeUtils.getBatchNo("DMP:SYS_LOG:SYSLOG_uniqueNo_", projectId));
            });
            final val systemCodeMap = pushXinkeUtils.getSystemCodeMap();
            for (SystemOperationLog log : collect) {
                String deviceCode = log.getDeviceCode();
                String systemCode = deviceCode;
                if (StrUtil.isNotBlank(deviceCode) && deviceCode.indexOf("-") != -1) {
                    deviceCode = deviceCode.substring(deviceCode.indexOf("-") + 1, deviceCode.lastIndexOf("-"));
                    systemCode = systemCodeMap.get(deviceCode);
                }
                if (StringUtils.isNotBlank(systemCode)) {
                    SysLogSendMessage dto = new SysLogSendMessage();
                    dto.setMsgID(UUID.randomUUID().toString().replace("-", ""));
                    dto.setSendTime(sendTime);
                    dto.setBuildingCode(projectMap.get(log.getProjectId()));
                    dto.setBatchNo(batchNoMap.get(log.getProjectId()));
                    dto.setRecordTime(log.getCreateTime());
                    dto.setSystemCode(systemCode);
                    dto.setDeviceCnName(log.getDeviceName());
                    dto.setDeviceUID("");
                    dto.setDescription(log.getDetails());
                    dto.setOperationTime(log.getCreateTime());
                    res.add(dto);
                }
            }
        }
        redisTemplate.opsForValue().set("DMP:SYS_LOG:SYSLOG_uniqueNo_lastPushTime", sendTime);
        return res;
    }
}
