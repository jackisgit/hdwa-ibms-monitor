package com.redxun.monitor.core.service;

import cn.hutool.core.lang.Assert;
import cn.hutool.core.lang.tree.Tree;
import cn.hutool.core.lang.tree.TreeUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.redxun.common.base.db.BaseDao;
import com.redxun.common.base.db.BaseService;
import com.redxun.common.base.entity.JsonPageResult;
import com.redxun.common.base.entity.JsonResult;
import com.redxun.common.service.impl.SuperServiceImpl;
import com.redxun.core.dto.SystemOperationLogSaveDto;
import com.redxun.core.entity.DmpInParam;
import com.redxun.core.entity.DmpResult;
import com.redxun.core.feign.DmpFeignClient;
import com.redxun.core.util.common.ItvJsonUtil;
import com.redxun.monitor.core.dto.LogicalGroupingDTO;
import com.redxun.monitor.core.dto.LogicalObjectInfoDTO;
import com.redxun.monitor.core.entity.LogicalGrouping;
import com.redxun.monitor.core.mapper.LogicalGroupingMapper;
import com.redxun.monitor.util.ConvertLogicalGrouping;
import lombok.val;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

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

    @Autowired
    SystemOperationLogServiceImpl operationLogService;

    /***
     *
     * @param queryData
     * @return
     */
    public JsonResult<List<LogicalGroupingDTO>> queryLogicalGrouping(LogicalGroupingDTO queryData) {
        QueryWrapper<LogicalGrouping> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(ObjectUtil.isNotEmpty(queryData.getProjectId()), LogicalGrouping::getProjectId, queryData.getProjectId())
                .eq(ObjectUtil.isNotEmpty(queryData.getIbmsSceneCode()), LogicalGrouping::getIbmsSceneCode, queryData.getIbmsSceneCode())
                .eq(ObjectUtil.isNotEmpty(queryData.getIbmsClassCode()), LogicalGrouping::getIbmsClassCode, queryData.getIbmsClassCode())
                .eq(ObjectUtil.isNotEmpty(queryData.getFirstCode()), LogicalGrouping::getFirstCode, queryData.getFirstCode())
                .eq(ObjectUtil.isNotEmpty(queryData.getSecondCode()), LogicalGrouping::getSecondCode, queryData.getSecondCode())
                .eq(ObjectUtil.isNotEmpty(queryData.getParentId()), LogicalGrouping::getParentId, queryData.getParentId())
                .in(ObjectUtil.isNotEmpty(queryData.getLogicalGroupingIds()), LogicalGrouping::getLogicalGroupingId, queryData.getLogicalGroupingIds())
                .eq(ObjectUtil.isNotEmpty(queryData.getFloorId()), LogicalGrouping::getFloorId, queryData.getFloorId())
                .like(ObjectUtil.isNotEmpty(queryData.getLogicalGroupingName()), LogicalGrouping::getLogicalGroupingName, queryData.getLogicalGroupingName())
                .eq(ObjectUtil.isNotEmpty(queryData.getLogicalGroupingId()) && !queryData.getRecursive(), LogicalGrouping::getLogicalGroupingId, queryData.getLogicalGroupingId())
                .and(ObjectUtil.isNotEmpty(queryData.getLogicalGroupingId()) && queryData.getRecursive(), item -> {
                    item.eq(LogicalGrouping::getLogicalGroupingId, queryData.getLogicalGroupingId()).or().eq(LogicalGrouping::getParentId, queryData.getLogicalGroupingId());
                }) .orderBy(true, true, LogicalGrouping::getSequence);
        List<LogicalGrouping> logicalGroupings = getBaseMapper().selectList(queryWrapper);
        List<LogicalGroupingDTO> logicalGroupingDTOS = new ArrayList<>();
        for (LogicalGrouping sourceObject :logicalGroupings) {
            LogicalGroupingDTO targetObject = new LogicalGroupingDTO();
            BeanUtils.copyProperties(sourceObject, targetObject);
            logicalGroupingDTOS.add(targetObject);
        }
        return  JsonResult.Success().setData(logicalGroupingDTOS);
    }


    /**
     * 获取当前编组及其子编组(不会递归)的编组id
     *
     * @param id id
     * @return {@link java.util.List<java.lang.String>}
     * @date 2021/6/29 19:42
     */
    public List<String> selectChildByIdNotRecursive(String id) {
        List<LogicalGrouping> list = lambdaQuery().nested(ObjectUtil.isNotEmpty(id), item -> item.eq(LogicalGrouping::getLogicalGroupingId, id).or().eq(LogicalGrouping::getParentId, id))
                .list();
        return list.stream().map(LogicalGrouping::getLogicalGroupingId).collect(Collectors.toList());
    }


    /**
     *新加一级编组的时候 加一个parentId是0的参数。
     * 如果在指定一级编组下新加二级编组的时候，parentId就传一级编组ID
     * 如果在所有设备下新加二级编组的时候，parentId就不传
     */
    public JsonResult saveLogicalGrouping(LogicalGroupingDTO queryData) throws Exception {
        LogicalGrouping logicalGrouping=new LogicalGrouping();
        BeanUtils.copyProperties(queryData, logicalGrouping);
        if (!ObjectUtil.isAllEmpty(queryData.getFloorId(), queryData.getFloorName(), queryData.getFloorSequenceId())) {
            JSONObject groupExtra = ObjectUtil.isEmpty(queryData.getGroupExtra()) ? new JSONObject() : queryData.getGroupExtra();
            groupExtra.put("floorId", queryData.getFloorId());
            groupExtra.put("floorName", queryData.getFloorName());
            groupExtra.put("floorSequenceId", queryData.getFloorSequenceId());
            groupExtra.put("electricWellId", queryData.getElectricWellId());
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
        sendSdkPullDataMgsFeign(queryData.getProjectId());
        try {
            //添加用户操作日志
            String logDetail = StrUtil.format("user新增【{}】【{}】的逻辑分组：【{}】",queryData.getIbmsSceneName(), queryData.getIbmsClassName(), queryData.getLogicalGroupingName());
            SystemOperationLogSaveDto logSaveDto = new SystemOperationLogSaveDto();
            logSaveDto.setDetails(logDetail);
            logSaveDto.setUserId(queryData.getUserId());
            logSaveDto.setLogSource("user");
            logSaveDto.setGroupCode(queryData.getGroupCode());
            logSaveDto.setProjectId(queryData.getProjectId());
            logSaveDto.setModule("逻辑编组");
            logSaveDto.setSystemType("SZLJBZ");
            operationLogService.insertBatch(Arrays.asList(logSaveDto));
        } catch (Exception e) {
            log.error("添加操作日志异常：", e);
        }
        return JsonResult.Success().setData("编组保存成功");

    }

    public JsonResult deleteLogicalGrouping(LogicalGroupingDTO queryData) {
        List<String> groupList = queryData.getLogicalGroupingIds();
        boolean flag = deleteLogicalGroupingIds(groupList);
        if(!flag){
            return JsonResult.Fail("删除编组数据失败");
        }
        sendSdkPullDataMgsFeign(queryData.getProjectId());
        try {
            //添加用户操作日志
            String logDetail = StrUtil.format("user删除了【{}】【{}】的逻辑分组：【{}】",queryData.getIbmsSceneName(), queryData.getIbmsClassName(), queryData.getLogicalGroupingName());
            SystemOperationLogSaveDto logSaveDto = new SystemOperationLogSaveDto();
            logSaveDto.setDetails(logDetail);
            logSaveDto.setUserId(queryData.getUserId());
            logSaveDto.setLogSource("user");
            logSaveDto.setGroupCode(queryData.getGroupCode());
            logSaveDto.setProjectId(queryData.getProjectId());
            logSaveDto.setModule("逻辑编组");
            logSaveDto.setSystemType("SCLJBZ");
            operationLogService.insertBatch(Arrays.asList(logSaveDto));
        } catch (Exception e) {
            log.error("添加操作日志异常：", e);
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
                    List<String> logicalGroupIds = Arrays.asList(logicalGrouping.getLogicalGroupingId());
                    logicalObjectService.deleteByLogicalObjectIds(logicalGroupIds);
                }
            }
        }else {
            logicalObjectService.deleteByLogicalObjectIds(logicalGroupingIds);
        }
        return result;
    }

    public JsonResult updateLogicalGroupId(List<LogicalGroupingDTO> logicalGroupingDTOList) throws Exception {
        if(!CollectionUtils.isEmpty(logicalGroupingDTOList) && logicalGroupingDTOList.size() ==1) {
            //表示只有一个编辑
            LogicalGroupingDTO logicalGroupingDTO = logicalGroupingDTOList.get(0);
            List<String> deleteObjIds =  logicalGroupingDTO.getDelete();
            String logicalGroupingId =   logicalGroupingDTO.getLogicalGroupingId();
            if(!ObjectUtil.isAllEmpty(deleteObjIds, logicalGroupingId)){
                if(!CollectionUtils.isEmpty(deleteObjIds)){
                    boolean delFlag =  logicalObjectService.removeByLogicalGroupingObjIds(deleteObjIds,logicalGroupingId);
                    logicalObjectService.updateObjNum(logicalGroupingId);
                    Assert.isTrue(delFlag, "保存数据库失败");
                }
                //保存編輯對象
                if (ObjectUtil.isNotEmpty(logicalGroupingDTO.getAdd())) {
                    LogicalObjectInfoDTO logicalObjectDTO = new LogicalObjectInfoDTO();
                    logicalObjectDTO.setGroupCode(logicalGroupingDTO.getGroupCode());
                    logicalObjectDTO.setProjectId(logicalGroupingDTO.getProjectId());
                    logicalObjectDTO.setLogicalGroupingId(logicalGroupingDTO.getLogicalGroupingId());
                    logicalObjectDTO.setAdd(logicalGroupingDTO.getAdd());
                    logicalObjectService.updateLogicalObject(logicalObjectDTO);
                }
            }
        }
        try {
            for (LogicalGroupingDTO logicalGroupingDTO : logicalGroupingDTOList){
                LogicalGrouping logicalGrouping = new LogicalGrouping();
                BeanUtils.copyProperties(logicalGroupingDTO, logicalGrouping);
                updateById(logicalGrouping);
            }

        }catch (Exception e){
            return JsonResult.getFailResult("修改逻辑编组失败"+e.getMessage());
        }
        sendSdkPullDataMgsFeign(logicalGroupingDTOList.get(0).getProjectId());
        try {
            //添加日志
            String logDetail = StrUtil.format("user修改了【{}】【{}】的逻辑分组：【{}】",logicalGroupingDTOList.get(0).getIbmsSceneName(),logicalGroupingDTOList.get(0).getIbmsClassName(),logicalGroupingDTOList.get(0).getLogicalGroupingName());
            SystemOperationLogSaveDto logSaveDto = new SystemOperationLogSaveDto();
            final val queryData = logicalGroupingDTOList.get(0);
            logSaveDto.setDetails(logDetail);
            logSaveDto.setUserId(queryData.getUserId());
            logSaveDto.setLogSource("user");
            logSaveDto.setGroupCode(queryData.getGroupCode());
            logSaveDto.setProjectId(queryData.getProjectId());
            logSaveDto.setSystemType("XGLJBZ");
            logSaveDto.setModule("逻辑编组");
            operationLogService.insertBatch(Arrays.asList(logSaveDto));
        } catch (Exception e) {
            log.error("添加日志异常：", e);
        }
        return JsonResult.Success().setData("修改逻辑编组成功");
    }

    public List<LogicalGroupingDTO> listGroupingObject(LogicalGroupingDTO param) {
        List<LogicalGroupingDTO> logicalGroupList = queryLogicalGroupList(param);
        List<String> groupIdList = logicalGroupList.stream().map(LogicalGroupingDTO::getLogicalGroupingId).collect(Collectors.toList());
        List<LogicalObjectInfoDTO> logicalObjList = new ArrayList<>();
        if (!CollectionUtils.isEmpty(groupIdList)) {
            LogicalObjectInfoDTO objParam = new LogicalObjectInfoDTO();
            objParam.setLogicalGroupingIds(groupIdList);
            logicalObjList = logicalObjectService.listLogicalObjectDTO(objParam);
        }
        logicalObjList.removeIf(obj -> (StringUtils.isBlank(obj.getLocalId()) || StringUtils.isBlank(obj.getObjName())));

        Map<String, List<JSONObject>> objectMap = new HashMap<>();
        for (LogicalObjectInfoDTO obj : logicalObjList) {
            // 楼层筛选
            if (StringUtils.isNotBlank(param.getFloorId()) && !Objects.equals(param.getFloorId(), obj.getFloorId())) {
                continue;
            }
            // 关键字筛选
            if (StringUtils.isNotBlank(param.getKeyWord()) && !obj.getLocalId().contains(param.getKeyWord()) && !obj.getObjName().contains(param.getKeyWord())) {
                continue;
            }
            JSONObject jsonObject = JSONObject.parseObject(JSONObject.toJSONString(obj));
            String logicalGroupingId = obj.getLogicalGroupingId();
            if (objectMap.containsKey(logicalGroupingId)) {
                objectMap.get(logicalGroupingId).add(jsonObject);
            } else {
                objectMap.put(logicalGroupingId, new ArrayList<JSONObject>() {{
                    add(jsonObject);
                }});
            }
        }
        if (!ObjectUtil.isAllEmpty(param.getLogicalGroupingId(), param.getParentId())) {
            logicalGroupList = logicalGroupList.stream().filter(item -> {
                if (ObjectUtil.isNotEmpty(param.getLogicalGroupingId())) {
                    return param.getLogicalGroupingId().equals(item.getLogicalGroupingId());
                }
                return true;
            }).filter(item -> {
                if (ObjectUtil.isNotEmpty(param.getParentId())) {
                    return param.getParentId().equals(item.getParentId());
                }
                return true;
            }).collect(Collectors.toList());
        }
        for (LogicalGroupingDTO group : logicalGroupList) {
            group.setLogicalObjects(objectMap.get(group.getLogicalGroupingId()));
        }
        return logicalGroupList;
    }


    public List<LogicalGroupingDTO> queryLogicalGroupList(LogicalGroupingDTO param) {
        QueryWrapper<LogicalGrouping> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(ObjectUtil.isNotEmpty(param.getGroupCode()), LogicalGrouping::getGroupCode, param.getGroupCode())
                .eq(ObjectUtil.isNotEmpty(param.getProjectId()), LogicalGrouping::getProjectId, param.getProjectId())
                .eq(ObjectUtil.isNotEmpty(param.getIbmsSceneCode()), LogicalGrouping::getIbmsSceneCode, param.getIbmsSceneCode())
                .eq(ObjectUtil.isNotEmpty(param.getIbmsClassCode()), LogicalGrouping::getIbmsClassCode, param.getIbmsClassCode())
                .eq(ObjectUtil.isNotEmpty(param.getFirstCode()), LogicalGrouping::getFirstCode, param.getFirstCode())
                .eq(ObjectUtil.isNotEmpty(param.getSecondCode()), LogicalGrouping::getSecondCode, param.getSecondCode())
                .eq(ObjectUtil.isNotEmpty(param.getParentId()), LogicalGrouping::getParentId, param.getParentId())
                .in(ObjectUtil.isNotEmpty(param.getLogicalGroupingIds()), LogicalGrouping::getLogicalGroupingId, param.getLogicalGroupingIds())
                .eq(ObjectUtil.isNotEmpty(param.getFloorId()), LogicalGrouping::getFloorId, param.getFloorId())
                .like(ObjectUtil.isNotEmpty(param.getLogicalGroupingName()), LogicalGrouping::getLogicalGroupingName, param.getLogicalGroupingName())
                .eq(ObjectUtil.isNotEmpty(param.getLogicalGroupingId()) && !param.getRecursive(), LogicalGrouping::getLogicalGroupingId, param.getLogicalGroupingId())
                .and(ObjectUtil.isNotEmpty(param.getLogicalGroupingId()) && param.getRecursive(), item -> {
                    //逻辑编组只有两级的时候使用这个方式递归
                    item.eq(LogicalGrouping::getLogicalGroupingId, param.getLogicalGroupingId()).or().eq(LogicalGrouping::getParentId, param.getLogicalGroupingId());
                })
                .orderByAsc(LogicalGrouping::getSequence);

        List<LogicalGrouping> logicalGroupingList = logicalGroupingMapper.selectList(queryWrapper);
        List<LogicalGroupingDTO> logicalGroupingDTOList = ConvertLogicalGrouping.INSTANCE.convert2DTOList(logicalGroupingList);

        if (!CollectionUtils.isEmpty(logicalGroupingDTOList)) {
            for (LogicalGroupingDTO logicalGroupingDTO : logicalGroupingDTOList) {
                QueryWrapper<LogicalGrouping> querSecondLogicCount = new QueryWrapper<>();
                querSecondLogicCount.lambda().eq(LogicalGrouping::getParentId, logicalGroupingDTO.getLogicalGroupingId());
                Integer count = logicalGroupingMapper.selectCount(querSecondLogicCount);
                logicalGroupingDTO.setSecondLogicNum(count);
            }
        }

        if (param.getRecursive()) {
            String defaultParentId = "0";
            if (ObjectUtil.isNotEmpty(param.getLogicalGroupingId())) {
                defaultParentId = logicalGroupingDTOList.stream().filter(item -> param.getLogicalGroupingId().equals(item.getLogicalGroupingId())).findFirst().orElse(LogicalGroupingDTO.builder().parentId("0").build()).getParentId();
            }
            // parentiId数据库默认值0，code中不能有0，否则会导致死循环
            String parentId = ObjectUtil.isEmpty(param.getParentId()) ? defaultParentId : param.getParentId();
            // 得到parentId的下级
            List<Tree<String>> treeNodes = TreeUtil.build(logicalGroupingDTOList, parentId,
                    (treeNode, tree) -> {
                        tree.setId(treeNode.getLogicalGroupingId());
                        tree.setParentId(treeNode.getParentId());
                        tree.setName(treeNode.getLogicalGroupingName());
                        tree.setWeight(treeNode.getSequence());
                        // 扩展属性 ...
                        tree.putAll(JSONObject.parseObject(JSON.toJSONString(treeNode)));
                    });
            logicalGroupingDTOList = ItvJsonUtil.jsonToList(JSONObject.toJSONString(treeNodes), LogicalGroupingDTO.class);
        }
        return logicalGroupingDTOList;
    }

    public JsonResult queryFloor(String projectId, String buildingId) {
        DmpInParam param = new DmpInParam();
        JSONObject criteria = new JSONObject();
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("classCode", "floor");
        jsonObject.put("所属建筑-id", buildingId);
        criteria.put("criteria",jsonObject);
        param.setProjectId(projectId);
        param.setCondition(criteria);
        DmpResult<JSONArray> jsonArrayDmpResult = dmpFeignClient.listObjectDataFeign(param);
        return JsonResult.Success().setData(jsonArrayDmpResult.getData());
    }

    public JsonResult queryElectricWell(String projectId, String floorId) {
        DmpInParam param = new DmpInParam();
        JSONObject criteria = new JSONObject();
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("classCode", "GeneralZone");
        jsonObject.put("floorId", floorId);
        criteria.put("criteria",jsonObject);
        param.setProjectId(projectId);
        param.setCondition(criteria);
        DmpResult<JSONArray> jsonArrayDmpResult = dmpFeignClient.listObjectDataFeign(param);
        return JsonResult.Success().setData(jsonArrayDmpResult.getData());
    }


    /**
     * 查询楼层下的设备
     * @param projectId
     * @param floorId
     * @param classCode
     * @return
     */
    public JsonResult queryFloorEquipment(String projectId, String floorId,String classCode) {
        DmpInParam param = new DmpInParam();
        JSONObject criteria = new JSONObject();
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("classCode", classCode);
        jsonObject.put("floorId", floorId);
        criteria.put("criteria",jsonObject);
        param.setProjectId(projectId);
        param.setCondition(criteria);
        DmpResult<JSONArray> jsonArrayDmpResult = dmpFeignClient.listObjectDataFeign(param);
        return JsonResult.Success().setData(jsonArrayDmpResult.getData());
    }

    public JsonResult queryBuilding(String projectId) {
        DmpInParam param = new DmpInParam();
        JSONObject criteria = new JSONObject();
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("classCode", "building");
        criteria.put("criteria",jsonObject);
        param.setProjectId(projectId);
        param.setCondition(criteria);
        DmpResult<JSONArray> jsonArrayDmpResult = dmpFeignClient.listObjectDataFeign(param);
        return JsonResult.Success().setData(jsonArrayDmpResult.getData());
    }

    public void sendSdkPullDataMgsFeign(String projectId){
        DmpInParam dmpInParam = new DmpInParam();
        dmpInParam.setProjectId(projectId);
        dmpFeignClient.sendSdkPullDataMgsFeign(dmpInParam);
    }

    /***
     *  根据一级编组ID查询照明二级逻辑编组
     * @param queryData
     * @return
     */
    public JsonPageResult querySecondLogicalGrouping(LogicalGroupingDTO queryData) {
        QueryWrapper<LogicalGrouping> queryWrapper = new QueryWrapper<>();

        queryWrapper.lambda().eq(ObjectUtil.isNotEmpty(queryData.getProjectId()), LogicalGrouping::getProjectId, queryData.getProjectId())
                .eq(ObjectUtil.isNotEmpty(queryData.getIbmsSceneCode()), LogicalGrouping::getIbmsSceneCode, queryData.getIbmsSceneCode())
                .eq(ObjectUtil.isNotEmpty(queryData.getIbmsClassCode()), LogicalGrouping::getIbmsClassCode, queryData.getIbmsClassCode())
                .eq(ObjectUtil.isNotEmpty(queryData.getFirstCode()), LogicalGrouping::getFirstCode, queryData.getFirstCode())
                .eq(ObjectUtil.isNotEmpty(queryData.getSecondCode()), LogicalGrouping::getSecondCode, queryData.getSecondCode())
                .like(ObjectUtil.isNotEmpty(queryData.getParentId()),LogicalGrouping::getParentId, queryData.getParentId())
                .ne(ObjectUtil.isEmpty(queryData.getParentId()),LogicalGrouping::getParentId, "0")
                .in(ObjectUtil.isNotEmpty(queryData.getLogicalGroupingIds()), LogicalGrouping::getLogicalGroupingId, queryData.getLogicalGroupingIds())
                .eq(ObjectUtil.isNotEmpty(queryData.getFloorId()),LogicalGrouping::getFloorId , queryData.getFloorId())
                .like(ObjectUtil.isNotEmpty(queryData.getLogicalGroupingName()), LogicalGrouping::getLogicalGroupingName, queryData.getLogicalGroupingName())
                .eq(ObjectUtil.isNotEmpty(queryData.getLogicalGroupingId()) && !queryData.getRecursive(), LogicalGrouping::getLogicalGroupingId, queryData.getLogicalGroupingId())
                .and(ObjectUtil.isNotEmpty(queryData.getLogicalGroupingId()) && queryData.getRecursive(), item -> {
                    item.eq(LogicalGrouping::getLogicalGroupingId, queryData.getLogicalGroupingId()).or().eq(LogicalGrouping::getParentId, queryData.getLogicalGroupingId());
                }) .orderBy(true, true, LogicalGrouping::getSequence);
        List<LogicalGrouping> logicalGroupings = getBaseMapper().selectList(queryWrapper);
        List<LogicalGroupingDTO> logicalGroupingDTOS = new ArrayList<>();
        for (LogicalGrouping sourceObject :logicalGroupings) {
            LogicalGroupingDTO targetObject = new LogicalGroupingDTO();
            BeanUtils.copyProperties(sourceObject, targetObject);
            String parentId = sourceObject.getParentId();
            if (StringUtils.isNotEmpty(parentId)){
                List<String> logicalGroupingIds = Arrays.asList(parentId.split(","));
                targetObject.setLogicalGroupingIds(logicalGroupingIds);
            }
            logicalGroupingDTOS.add(targetObject);
        }
        Integer page = queryData.getPage();
        Integer size = queryData.getSize();
        int totalSize = logicalGroupingDTOS.size();
        Page<LogicalGroupingDTO> pageResult = null;
        if (page != null && size != null) {
            Integer skip = (page - 1) * size;
            logicalGroupingDTOS = logicalGroupingDTOS.stream().skip(skip).limit(size).collect(Collectors.toList());
            pageResult = new Page<>(page, size, totalSize);
        }
        pageResult.setRecords(logicalGroupingDTOS);
        JsonPageResult success = JsonPageResult.getSuccess("");
        success.setPageData(pageResult);
        return success;
    }

    public JsonResult updateSecondLogicalGrouping(LogicalGroupingDTO paramData) {
        try {
            List<String> logicalGroupingIds = paramData.getLogicalGroupingIds();
            String parentId = paramData.getParentId();
            for (String logicalGroupingId : logicalGroupingIds) {
                LogicalGrouping logicalGrouping = new LogicalGrouping();
                logicalGrouping.setLogicalGroupingId(logicalGroupingId);
                if (StringUtils.isEmpty(paramData.getParentId())) {
                    logicalGrouping.setParentId("");
                } else {
                    logicalGrouping.setParentId(parentId);
                }
                getBaseMapper().updateById(logicalGrouping);
            }
        } catch(Exception e){
           return JsonResult.Success().setData("修改成功");
        }
        return JsonResult.Success().setData("修改成功");
    }


    public JsonResult checkClassNumber(LogicalGrouping queryData) {
        QueryWrapper<LogicalGrouping> queryWrapper = new QueryWrapper<>();
        String firstCode = queryData.getFirstCode();
        String secondCode = (queryData.getSecondCode() == null) ? "" : queryData.getSecondCode();
        queryWrapper.lambda().eq(StringUtils.isNotEmpty(firstCode) ,LogicalGrouping::getFirstCode, firstCode)
                .eq(StringUtils.isNotEmpty(secondCode) ,LogicalGrouping::getSecondCode, secondCode)
                .eq(StringUtils.isEmpty(secondCode) ,LogicalGrouping::getSecondCode, "")
                .eq(StringUtils.isNotEmpty(queryData.getElectricWellId()) ,LogicalGrouping::getElectricWellId, queryData.getElectricWellId())
                .eq(StringUtils.isNotEmpty(queryData.getProjectId()) ,LogicalGrouping::getProjectId, queryData.getProjectId());
        Integer count = logicalGroupingMapper.selectCount(queryWrapper);
        if (count == 0){
            return JsonResult.Success().setData("验证通过");
        }
        return JsonResult.Success().setData(StrUtil.format(  "编码{}已存在", firstCode+secondCode));
    }
}