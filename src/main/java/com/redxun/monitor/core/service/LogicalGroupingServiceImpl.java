package com.redxun.monitor.core.service;

import ch.qos.logback.classic.jmx.MBeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.lang.Assert;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.redxun.common.tool.BeanUtil;
import com.redxun.core.entity.DmpInParam;
import com.redxun.core.entity.DmpResult;
import com.redxun.core.feign.DmpFeignClient;
import com.redxun.monitor.core.dto.LogicalObjectInfoDTO;
import com.redxun.common.base.db.BaseDao;
import com.redxun.common.base.db.BaseService;
import com.redxun.common.base.entity.JsonPageResult;
import com.redxun.common.base.entity.JsonResult;
import com.redxun.common.service.impl.SuperServiceImpl;
import com.redxun.monitor.core.dto.LogicalGroupingDTO;
import com.redxun.monitor.core.entity.LogicalGrouping;
import com.redxun.monitor.core.entity.LogicalObjectInfo;
import com.redxun.monitor.core.mapper.LogicalGroupingMapper;
import org.jetbrains.annotations.NotNull;
import org.jsoup.select.Evaluator;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.*;
import java.util.stream.Collectors;

/**
* [自定义对象类下的对象组]业务服务类
*/
@Service
@Transactional
public class LogicalGroupingServiceImpl extends SuperServiceImpl<LogicalGroupingMapper, LogicalGrouping> implements BaseService<LogicalGrouping> {

    @Autowired
    private LogicalGroupingMapper logicalGroupingMapper;

    @Autowired
    DmpFeignClient dmpFeignClient;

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
        queryWrapper.eq(ObjectUtil.isNotEmpty(queryData.getProjectId()), "PROJECT_ID_", queryData.getProjectId())
                .eq(ObjectUtil.isNotEmpty(queryData.getIbmsSceneCode()), "IBMS_SCENE_CODE_", queryData.getIbmsSceneCode())
                .eq(ObjectUtil.isNotEmpty(queryData.getIbmsClassCode()), "IBMS_CLASS_CODE_", queryData.getIbmsClassCode())
                .eq(ObjectUtil.isNotEmpty(queryData.getFirstCode()), "FIRST_CODE_", queryData.getFirstCode())
                .eq(ObjectUtil.isNotEmpty(queryData.getSecondCode()), "SECOND_CODE_", queryData.getSecondCode())
                .eq(ObjectUtil.isNotEmpty(queryData.getParentId()), "PARENT_ID_", queryData.getParentId())
                .in(ObjectUtil.isNotEmpty(queryData.getLogicalGroupingIds()), "LOGICAL_GROUPING_ID_", queryData.getLogicalGroupingIds())
                .eq(ObjectUtil.isNotEmpty(queryData.getFloorId()), "FLOOR_ID_", queryData.getFloorId())
                .like(ObjectUtil.isNotEmpty(queryData.getLogicalGroupingName()), "LOGICAL_GROUPING_NAME_", queryData.getLogicalGroupingName())
                .eq(ObjectUtil.isNotEmpty(queryData.getLogicalGroupingId()) && !queryData.getRecursive(), "LOGICAL_GROUPING_ID_", queryData.getLogicalGroupingId())
                .and(ObjectUtil.isNotEmpty(queryData.getLogicalGroupingId()) && queryData.getRecursive(), item -> {
                    item.eq("LOGICAL_GROUPING_ID_", queryData.getLogicalGroupingId()).or().eq("PARENT_ID_", queryData.getLogicalGroupingId());
                }) .orderBy(true, true, "SEQUENCE_");
        List<LogicalGrouping> logicalGroupings = getBaseMapper().selectList(queryWrapper);
        List<LogicalGroupingDTO> logicalGroupingDTOS = new ArrayList<>();
        for (LogicalGrouping sourceObject :logicalGroupings) {
            LogicalGroupingDTO targetObject = new LogicalGroupingDTO();
            BeanUtils.copyProperties(sourceObject, targetObject);
            logicalGroupingDTOS.add(targetObject);
        }
        for (LogicalGroupingDTO logicalGroupingDTO : logicalGroupingDTOS) {
            QueryWrapper<LogicalGrouping> querSecondLogicCount = new QueryWrapper<LogicalGrouping>();
            querSecondLogicCount.eq("PARENT_ID_",logicalGroupingDTO.getLogicalGroupingId());
            Integer count = getBaseMapper().selectCount(querSecondLogicCount);
            logicalGroupingDTO.setSecondLogicNum(count);
        }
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
        DmpInParam dmpParam = new DmpInParam();
        JSONObject condition = new JSONObject();
        condition.put("criteria","");
        dmpParam.setProjectId(projectId);
        dmpParam.setCondition(condition);
        JSONArray deviceData = new JSONArray();
        DmpResult<JSONArray> jsonArrayDmpResult = dmpFeignClient.listObjectDataFeign(dmpParam);
        if (jsonArrayDmpResult!=null && jsonArrayDmpResult.getData()!=null){
            deviceData = jsonArrayDmpResult.getData();
        }

        //JSONArray allObjectArray = objectService.queryObjectList(groupCode, projectId, ibmsSceneCode, ibmsClassCode, null).getData(JSONArray.class);
        /*************mock数据***********/
        //通过 groupCode, projectId, ibmsSceneCode, ibmsClassCode获取设备列表
//        JSONObject jsonObject = new JSONObject();
//        jsonObject.put("id","Eq1101050001f04af5f014604d4899cba4f03d3c0fda");
//        jsonObject.put("objName","F23-组合式空调机组-1");
//        JSONObject jsonObject2 = new JSONObject();
//        jsonObject2.put("id","Eq1101050001f04af5f014604d4899cba4f03d3c0fd1");
//        jsonObject2.put("objName","F21-组合式空调机组-2");
//        jectArray.add(jsonObject);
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
//        List<String> notGroupingObjIds = notGroupingObjs.stream().map(item -> item.getString("id")).collect(Collectors.toList());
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


    /**
     *
     */
    public JsonResult saveLogicalGrouping(LogicalGroupingDTO queryData) throws Exception {
        if (ObjectUtil.isEmpty(queryData.getParentId())) {
            queryData.setParentId("0");
        }
        LogicalGrouping logicalGrouping=new LogicalGrouping();
        BeanUtils.copyProperties(queryData, logicalGrouping);
        if (!ObjectUtil.isAllEmpty(queryData.getFloorId(), queryData.getFloorName(), queryData.getFloorSequenceId())) {
            JSONObject groupExtra = ObjectUtil.isEmpty(queryData.getGroupExtra()) ? new JSONObject() : queryData.getGroupExtra();
            groupExtra.put("floorId", queryData.getFloorId());
            groupExtra.put("floorName", queryData.getFloorName());
            groupExtra.put("floorSequenceId", queryData.getFloorSequenceId());
            logicalGrouping.setGroupExtra(groupExtra);
        }
        boolean result = save(logicalGrouping);
        if (result && ObjectUtil.isNotEmpty(queryData.getAdd())) {
            LogicalObjectInfoDTO logicalObjectDTO = new LogicalObjectInfoDTO();
            BeanUtils.copyProperties(logicalGrouping, logicalObjectDTO);
            logicalObjectDTO.setAdd(queryData.getAdd());
            logicalObjectDTO.setLogicalGroupingId(logicalGrouping.getLogicalGroupingId());
            logicalObjectService.updateLogicalObject(logicalObjectDTO);
        }
        return JsonResult.Success().setData("编组保存成功");

    }

    public JsonResult deleteLogicalGrouping(LogicalGroupingDTO queryData) {
        List<String> groupList = queryData.getLogicalGroupingIds();
        boolean flag = deleteLogicalGroupingIds(groupList);
        if(!flag){
            return JsonResult.Fail("删除编组数据失败");
        }
        return JsonResult.Success("删除编组数据成功");

}
    public boolean deleteLogicalGroupingIds(List<String> logicalGroupingIds) {
        boolean result = removeByIds(logicalGroupingIds);
        //批量删除
        if(logicalGroupingIds.size()==1){
            Map<String, Object> columnMap = new HashMap<>();
            columnMap.put("parent_id_",logicalGroupingIds.get(0));
            List<LogicalGrouping> lists =  getBaseMapper().selectByMap(columnMap);;
            if(CollectionUtils.isEmpty(lists)){
                //二级编组
                logicalObjectService.deleteByLogicalObjectIds(logicalGroupingIds);
            }else {
                for (LogicalGrouping logicalGrouping:lists) {
                    removeById(logicalGrouping.getLogicalGroupingId());
                    logicalObjectService.deleteByLogicalObjectIds(logicalGroupingIds);
                }
            }
        }else {
            logicalObjectService.deleteByLogicalObjectIds(logicalGroupingIds);
        }
        return result;
    }

    public JsonResult updateLogicalGroupId(List<LogicalGrouping> logicalGroupingList) throws Exception {
     /*   List<LogicalGrouping> logicalGroupingList=new ArrayList<>(logicalGroupingDtoList.size());
        LogicalGrouping logicalGrouping=new LogicalGrouping();
        for (LogicalGroupingDTO logicalGroupingDTO: logicalGroupingDtoList) {
            BeanUtils.copyProperties(logicalGroupingDTO,logicalGrouping);
            logicalGroupingList.add(logicalGrouping);
        }
        JsonResult result=JsonResult.getSuccessResult("更新编组信息成功！");
        //先删除编辑时候的对象，处理额外的照明编辑对象的情况
        if(logicalGroupingDtoList.size()>0) {
            //表示只有一个编辑
            LogicalGroupingDTO logicalGroupingDTO = logicalGroupingDtoList.get(0);
            BeanUtils.copyProperties(logicalGroupingDTO,logicalGrouping);
            boolean flag = updateById(logicalGrouping);
            List<String> deleteObjIds = logicalGroupingDTO.getDeleteObjIds();
            String logicalGroupingId = logicalGroupingDTO.getLogicalGroupingId();
            if (!ObjectUtil.isAllEmpty(deleteObjIds, logicalGroupingId)) {
                if (!CollectionUtils.isEmpty(deleteObjIds)) {
                    boolean delFlag = logicalObjectService.deteleByLogicalGroupingObjIds(deleteObjIds, logicalGroupingId);
                }
                //保存編輯對象
                if (ObjectUtil.isNotEmpty(logicalGroupingDTO.getAdd())) {
                    LogicalObjectInfoDTO logicalObjectDTOs = new LogicalObjectInfoDTO();
                    logicalObjectDTOs.setGroupCode(logicalGroupingDTO.getGroupCode());
                    logicalObjectDTOs.setProjectId(logicalGroupingDTO.getProjectId());
                    logicalObjectDTOs.setLogicalGroupingId(logicalGroupingId);
                    logicalObjectDTOs.setAdd(logicalGroupingDTO.getAdd());
                    logicalObjectService.updateLogicalObject(logicalObjectDTOs);
                }
            }
        }
        return  result;*/
        try {
            updateBatchById(logicalGroupingList);
        }catch (Exception e){
            return JsonResult.getFailResult("修改逻辑编组失败"+e.getMessage());
        }
        return JsonResult.Success().setData("修改逻辑编组成功");
    }

}