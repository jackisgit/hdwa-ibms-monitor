package com.redxun.monitor.core.service;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import com.google.common.base.Enums;
import com.redxun.monitor.constants.SystemOperationLogConstant;
import com.redxun.monitor.core.dto.SystemOperationLogRequestDto;
import com.redxun.monitor.core.entity.SystemOperationLog;
import com.redxun.monitor.core.vo.SystemOperationLogVo;
import com.redxun.monitor.enums.LogSystemType;
import com.redxun.monitor.enums.ProjectModule;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.apache.commons.lang3.ObjectUtils;
import org.elasticsearch.index.query.BoolQueryBuilder;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.search.sort.SortBuilders;
import org.elasticsearch.search.sort.SortOrder;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.elasticsearch.core.ElasticsearchRestTemplate;
import org.springframework.data.elasticsearch.core.query.NativeSearchQuery;
import org.springframework.data.elasticsearch.core.query.NativeSearchQueryBuilder;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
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

    /**
     * 运行日志分页查询
     * @param operationLogRequestDto
     * @return
     */
    public Map<String, Object> queryPage(SystemOperationLogRequestDto operationLogRequestDto) {
        NativeSearchQuery searchQueryBuilder = buildMySearchQuery(operationLogRequestDto);
        final val search = elasticsearchRestTemplate.search(searchQueryBuilder, SystemOperationLog.class);
        long count = elasticsearchRestTemplate.count(searchQueryBuilder, SystemOperationLog.class);
        final val collect = search.get().map(item -> item.getContent()).collect(Collectors.toList());
        return transforDict(count, collect);
    }

    private Map<String, Object> transforDict(long count, List<SystemOperationLog> logList) {
        Map<String, Object> res = new HashMap<>();
        List<SystemOperationLogVo> logVoList = new ArrayList<>();
        if (CollectionUtil.isNotEmpty(logList)) {
            for (SystemOperationLog log : logList) {
                SystemOperationLogVo operatorLogVo = new SystemOperationLogVo();
                BeanUtils.copyProperties(log, operatorLogVo);
                operatorLogVo.setLoginUserId(ObjectUtils.defaultIfNull(log.getUserId(), "-").toString());
                operatorLogVo.setUserName(ObjectUtils.defaultIfNull(log.getUserName(), "-").toString());
                operatorLogVo.setRoleName(ObjectUtils.defaultIfNull(log.getRoleName(), "-").toString());
                operatorLogVo.setIpAddress(ObjectUtils.defaultIfNull(log.getIpAddress(), "-").toString());
                operatorLogVo.setSceneCode(ObjectUtils.defaultIfNull(log.getIbmsSceneCode(), "").toString());
                operatorLogVo.setClassCode(ObjectUtils.defaultIfNull(log.getIbmsClassCode(), "").toString());
                operatorLogVo.setClassName(ObjectUtils.defaultIfNull(log.getIbmsClassName(), "").toString());
                operatorLogVo.setDeviceCode(ObjectUtils.defaultIfNull(log.getDeviceCode(), "").toString());
                operatorLogVo.setDeviceName(ObjectUtils.defaultIfNull(log.getDeviceName(), "").toString());
                operatorLogVo.setSystemModule(Enums.getIfPresent(ProjectModule.class, ObjectUtils.defaultIfNull(log.getIbmsSceneCode(), "")).isPresent() ? ProjectModule.getTextByCode(log.getIbmsSceneName()) : "");
                operatorLogVo.setSystemType(Enums.getIfPresent(LogSystemType.class, ObjectUtils.defaultIfNull(log.getSystemType(), "")).isPresent() ? LogSystemType.getTextByCode(log.getSystemType()) : "");
                //todo 是否需要转换
                //operatorLogVo.setSceneName(nameMap.getOrDefault(log.getIbmsSceneCode(), ""));
                logVoList.add(operatorLogVo);
            }
        }
        res.put("list", logVoList);
        res.put("total", count);
        return res;
    }

    /**
     * 构建查询条件
     * @return
     */
    private NativeSearchQuery buildMySearchQuery(SystemOperationLogRequestDto operationLogRequestDto) {

        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();

        boolQueryBuilder.must(QueryBuilders.termQuery("logSource", operationLogRequestDto.getSource()));
        boolQueryBuilder.must(QueryBuilders.termQuery("groupCode", operationLogRequestDto.getProjectGroup()));
        //projectId：登录时传的值为0
        boolQueryBuilder.must(QueryBuilders.termQuery("projectId", operationLogRequestDto.getProjectId()));
        boolQueryBuilder.must(QueryBuilders.rangeQuery("createTime").gte(operationLogRequestDto.getBeginTime()).lte(operationLogRequestDto.getEndTime()));

        if (StrUtil.isNotBlank(operationLogRequestDto.getDetails())) {
            if (SystemOperationLogConstant.LOG_SOURCE_USER.equals(operationLogRequestDto.getSource())) {
                boolQueryBuilder.must(QueryBuilders.queryStringQuery(operationLogRequestDto.getDetails()).field("details").field("userName"));
            } else {
                boolQueryBuilder.must(QueryBuilders.queryStringQuery(operationLogRequestDto.getDetails()).field("details").field("deviceName"));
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
        searchQueryBuilder.withSort(SortBuilders.fieldSort("createTime").order(SortOrder.DESC))
                .withPageable(PageRequest.of(pageIndex - 1, pageSize));
        return searchQueryBuilder.withQuery(boolQueryBuilder).build();
    }
}
