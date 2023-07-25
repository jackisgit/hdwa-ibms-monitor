package com.redxun.monitor.core.service;

import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.hdwa.core.dto.logicalGrouping.LogicalObjectDTO;
import com.hdwa.core.service.impl.LogicalObjectServiceImpl;
import com.hdwa.core.utils.BeanDtoVoUtils;
import com.redxun.common.base.db.BaseDao;
import com.redxun.common.base.db.BaseService;
import com.redxun.common.base.entity.JsonPageResult;
import com.redxun.common.base.entity.JsonResult;
import com.redxun.common.service.impl.SuperServiceImpl;
import com.redxun.monitor.core.dto.LogicalGroupingDTO;
import com.redxun.monitor.core.entity.LogicalGrouping;
import com.redxun.monitor.core.mapper.LogicalGroupingMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;

/**
* [自定义对象类下的对象组]业务服务类
*/
@Service
public class LogicalGroupingServiceImpl extends SuperServiceImpl<LogicalGroupingMapper, LogicalGrouping> implements BaseService<LogicalGrouping> {

    @Autowired
    private LogicalGroupingMapper logicalGroupingMapper;

    @Autowired
    private LogicalObjectServiceImpl logicalObjectService;

    @Override
    public BaseDao<LogicalGrouping> getRepository() {
        return logicalGroupingMapper;
    }


    /***
     *
     * @param queryData
     * @return
     */
    public JsonResult<List<LogicalGroupingDTO>> queryLogicalGrouping(LogicalGroupingDTO queryData) {
        QueryWrapper<LogicalGrouping> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq(ObjectUtil.isNotEmpty(queryData.getGroupCode()), "group_code_", queryData.getGroupCode())
                .eq(ObjectUtil.isNotEmpty(queryData.getProjectId()), "project_id_", queryData.getProjectId())
                .eq(ObjectUtil.isNotEmpty(queryData.getIbmsSceneCode()), "ibms_scene_code_", queryData.getIbmsSceneCode())
                .eq(ObjectUtil.isNotEmpty(queryData.getIbmsClassCode()), "ibms_class_code_", queryData.getIbmsClassCode())
                .eq(ObjectUtil.isNotEmpty(queryData.getFirstCode()), "first_code_", queryData.getFirstCode())
                .eq(ObjectUtil.isNotEmpty(queryData.getSecondCode()), "second_code_", queryData.getSecondCode())
                .eq(ObjectUtil.isNotEmpty(queryData.getParentId()), "parent_id_", queryData.getParentId())
                .in(ObjectUtil.isNotEmpty(queryData.getLogicalGroupingIds()), "logical_grouping_id_", queryData.getLogicalGroupingIds())
                .eq(ObjectUtil.isNotEmpty(queryData.getFloorId()), "floor_id_", queryData.getFloorId())
                .like(ObjectUtil.isNotEmpty(queryData.getLogicalGroupingName()), "logical_grouping_name_", queryData.getLogicalGroupingName())
                .eq(ObjectUtil.isNotEmpty(queryData.getLogicalGroupingId()) && !queryData.getRecursive(), "logical_grouping_id_", queryData.getLogicalGroupingId())
                .and(ObjectUtil.isNotEmpty(queryData.getLogicalGroupingId()) && queryData.getRecursive(), item -> {
                    item.eq("logical_grouping_id_", queryData.getLogicalGroupingId()).or().eq("parent_id_", queryData.getLogicalGroupingId());
                }) .orderBy(true, true, "sequence_");
        List<LogicalGrouping> logicalGroupings = getBaseMapper().selectList(queryWrapper);
        List<LogicalGroupingDTO> logicalGroupingDTOS = BeanDtoVoUtils.listVo(logicalGroupings, LogicalGroupingDTO.class);
        return  JsonResult.Success().setData(logicalGroupingDTOS);
    }

    /***
     *
     * @param queryData
     * @return
     * @throws Exception
     */
    public JsonPageResult queryUngroupedDevices(LogicalGroupingDTO queryData) throws Exception {
        String groupCode = queryData.getGroupCode();
        String projectId = queryData.getProjectId();
        String ibmsSceneCode = queryData.getIbmsSceneCode();
        String ibmsClassCode = queryData.getIbmsClassCode();
        JSONArray allObjectArray = new JSONArray();
        //JSONArray allObjectArray = objectService.queryObjectList(groupCode, projectId, ibmsSceneCode, ibmsClassCode, null).getData(JSONArray.class);
        // 通过 groupCode, projectId, ibmsSceneCode, ibmsClassCode获取设备列表
        //TODO
        //查询所有该设备类型下的逻辑编组
        LogicalGroupingDTO param = new LogicalGroupingDTO();
        param.setGroupCode(groupCode);
        param.setProjectId(projectId);
        param.setIbmsSceneCode(ibmsSceneCode);
        param.setIbmsClassCode(ibmsClassCode);
        List<LogicalGroupingDTO> groupings = queryLogicalGrouping(param).getData();
        List<String> groupingIds = groupings.stream().map(LogicalGroupingDTO::getLogicalGroupingId).collect(Collectors.toList());
        //查询逻辑编组下所有设备
        LogicalObjectDTO LogicalObjectParam = new LogicalObjectDTO();
        LogicalObjectParam.setLogicalGroupingIds(groupingIds);
        List<LogicalObjectDTO> groupingLogicalObjects = logicalObjectService.listLogicalObjectDTO(LogicalObjectParam);
        List<String> groupingObjIds = groupingLogicalObjects.stream().map(LogicalObjectDTO::getObjId).collect(Collectors.toList());
        //筛选出不在逻辑编组下的设备
        List<JSONObject> notGroupingObjs = allObjectArray.stream().map(item -> (JSONObject) item).filter(item -> !groupingObjIds.contains(item.getString("id"))).collect(Collectors.toList());
        List<String> notGroupingObjIds = notGroupingObjs.stream().map(item -> item.getString("id")).collect(Collectors.toList());
        return null;
    }

    /**
     * 获取当前编组及其子编组(不会递归)的编组id
     *
     * @param id id
     * @return {@link java.util.List<java.lang.String>}
     * @author luogy
     * @since 2021/6/29 19:42
     */
    public List<String> selectChildByIdNotRecursive(String id) {
        List<LogicalGrouping> list = lambdaQuery().nested(ObjectUtil.isNotEmpty(id), item -> item.eq(LogicalGrouping::getLogicalGroupingId, id).or().eq(LogicalGrouping::getParentId, id))
                .list();
        return list.stream().map(LogicalGrouping::getLogicalGroupingId).collect(Collectors.toList());
    }
}
