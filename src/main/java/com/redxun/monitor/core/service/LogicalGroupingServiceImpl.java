package com.redxun.monitor.core.service;

import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.redxun.monitor.core.dto.LogicalObjectInfoDTO;
import com.redxun.common.base.db.BaseDao;
import com.redxun.common.base.db.BaseService;
import com.redxun.common.base.entity.JsonPageResult;
import com.redxun.common.base.entity.JsonResult;
import com.redxun.common.service.impl.SuperServiceImpl;
import com.redxun.monitor.core.dto.LogicalGroupingDTO;
import com.redxun.monitor.core.entity.LogicalGrouping;
import com.redxun.monitor.core.mapper.LogicalGroupingMapper;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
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
    private LogicalObjectInfoServiceImpl logicalObjectService;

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
        List<LogicalGroupingDTO> logicalGroupingDTOS = new ArrayList<>();
        BeanUtils.copyProperties(logicalGroupings, logicalGroupingDTOS);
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
        /*************mock数据***********/
        // 通过 groupCode, projectId, ibmsSceneCode, ibmsClassCode获取设备列表
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("id","Eq1101050001f04af5f014604d4899cba4f03d3c0fda");
        jsonObject.put("objName","F23-组合式空调机组-1");
        JSONObject jsonObject2 = new JSONObject();
        jsonObject2.put("id","Eq1101050001f04af5f014604d4899cba4f03d3c0fd1");
        jsonObject2.put("objName","F21-组合式空调机组-2");
        allObjectArray.add(jsonObject);
         /**********mock数据*************/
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
        LogicalObjectInfoDTO LogicalObjectParam = new LogicalObjectInfoDTO();
        LogicalObjectParam.setLogicalGroupingIds(groupingIds);
        List<LogicalObjectInfoDTO> groupingLogicalObjects = logicalObjectService.listLogicalObjectInfoDTO(LogicalObjectParam);
        List<String> groupingObjIds = groupingLogicalObjects.stream().map(LogicalObjectInfoDTO::getObjId).collect(Collectors.toList());
        //筛选出不在逻辑编组下的设备
        List<JSONObject> notGroupingObjs = allObjectArray.stream().map(item -> (JSONObject) item).filter(item -> !groupingObjIds.contains(item.getString("id"))).collect(Collectors.toList());
        List<String> notGroupingObjIds = notGroupingObjs.stream().map(item -> item.getString("id")).collect(Collectors.toList());
        /*************mock数据***********/

        /**********mock数据*************/
        //分页
        Integer page = queryData.getPage();
        Integer size = queryData.getSize();
        int totalSize = notGroupingObjs.size();
        Page<JSONObject> pageResult = null;
        if (page != null && size != null) {
            Integer skip = (page - 1) * size;
            notGroupingObjs = notGroupingObjs.stream().skip(skip).limit(size).collect(Collectors.toList());
            pageResult = new Page<>(page, size, totalSize);
        }else {
            pageResult = new Page<>(1,totalSize);
        }
        pageResult.setRecords(notGroupingObjs);
        JsonPageResult jsonResult = JsonPageResult.getSuccess("返回数据成功!");
        jsonResult.setPageData(pageResult);
        return jsonResult;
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
