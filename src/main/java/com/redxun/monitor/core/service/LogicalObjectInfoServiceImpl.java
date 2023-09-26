
package com.redxun.monitor.core.service;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.lang.Assert;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.redxun.api.feign.OrgPosClient;
import com.redxun.common.base.entity.JsonPage;
import com.redxun.common.base.entity.JsonPageResult;
import com.redxun.common.base.entity.JsonResult;
import com.redxun.core.entity.DmpInParam;
import com.redxun.core.entity.DmpResult;
import com.redxun.core.feign.DmpFeignClient;
import com.redxun.monitor.core.dto.LogicalGroupingDTO;
import com.redxun.monitor.core.dto.LogicalObjectInfoDTO;
import com.redxun.common.base.db.BaseDao;
import com.redxun.common.base.db.BaseService;
import com.redxun.common.service.impl.SuperServiceImpl;;
import com.redxun.monitor.core.entity.LogicalGrouping;
import com.redxun.monitor.core.entity.LogicalObjectInfo;
import com.redxun.monitor.core.mapper.LogicalObjectInfoMapper;
import com.redxun.monitor.core.model.EquipListModel;
import com.redxun.monitor.util.ConvertLogicalObject;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import java.util.*;
import java.util.stream.Collectors;
import javax.annotation.Resource;

/**
* [逻辑编组对象表]业务服务类
*/
@Service
public class LogicalObjectInfoServiceImpl extends SuperServiceImpl<LogicalObjectInfoMapper, LogicalObjectInfo> implements BaseService<LogicalObjectInfo> {

    @Resource
    private LogicalObjectInfoMapper logicalObjectInfoMapper;

    @Override
    public BaseDao<LogicalObjectInfo> getRepository() {
        return logicalObjectInfoMapper;
    }

    @Autowired
    LogicalGroupingServiceImpl logicalGroupingService;

    @Autowired
    private DmpFeignClient dmpFeignClient;


    public List<LogicalObjectInfoDTO> listLogicalObjectInfoDTO(LogicalObjectInfoDTO logicalObjectParam) {
        QueryWrapper<LogicalObjectInfo> queryWrapper = new QueryWrapper<LogicalObjectInfo>();
        List<String> childIds = new ArrayList<>();
        if (ObjectUtil.isNotEmpty(logicalObjectParam.getLogicalGroupingId())) {
            childIds = logicalGroupingService.selectChildByIdNotRecursive(logicalObjectParam.getLogicalGroupingId());
            Assert.isTrue(ObjectUtil.isNotEmpty(childIds), "编组记录未找到");
        }
        queryWrapper.eq(ObjectUtil.isNotEmpty(logicalObjectParam.getGroupCode()), "group_code", logicalObjectParam.getGroupCode())
                .eq(ObjectUtil.isNotEmpty(logicalObjectParam.getProjectId()), "project_id_", logicalObjectParam.getProjectId())
                .in(ObjectUtil.isNotEmpty(childIds), "logical_grouping_id_", childIds)
                .in(ObjectUtil.isNotEmpty(logicalObjectParam.getLogicalGroupingIds()), "logical_grouping_id_", logicalObjectParam.getLogicalGroupingIds())
                .eq(ObjectUtil.isNotEmpty(logicalObjectParam.getFloorId()), "floor_id_", logicalObjectParam.getFloorId());
        List<LogicalObjectInfo> logicalGroupings = getBaseMapper().selectList(queryWrapper);
        return null;
    }

    public JsonResult updateLogicalObject(LogicalObjectInfoDTO objectDTO) throws Exception {
        List<String> deleteObjIdList = ObjectUtil.isEmpty(objectDTO.getDelete()) ? new ArrayList<>() : objectDTO.getDelete();
        List<String> addObjList = ObjectUtil.isEmpty(objectDTO.getAdd()) ? new ArrayList<>() : objectDTO.getAdd();
        List<String> updateObjList = ObjectUtil.isEmpty(objectDTO.getUpdate()) ? new ArrayList<>() : objectDTO.getUpdate();
        //过滤掉前端控件问题误传的楼层对象
        addObjList = addObjList.stream().filter(item -> !item.startsWith("Fl") && !item.startsWith("Bd")).collect(Collectors.toList());
        updateObjList = updateObjList.stream().filter(item -> !item.startsWith("Fl") && !item.startsWith("Bd")).collect(Collectors.toList());
        if (deleteObjIdList.size()>0 || addObjList.size()>0  || updateObjList.size()>0 ){
            updateGroupObjectRelation(objectDTO, deleteObjIdList, addObjList, updateObjList);
        }
        return JsonResult.getSuccessResult("更新编组信息成功");
    }

    private boolean updateGroupObjectRelation(LogicalObjectInfoDTO objectDTO, List<String> deleteObjIds, List<String> addObjIds, List<String> updateObjIds) throws Exception {
        boolean result = true;
        if(!ObjectUtil.isAllEmpty(deleteObjIds, addObjIds, updateObjIds)){
            String logicalGroupingId = objectDTO.getLogicalGroupingId();
            String projectId = objectDTO.getProjectId();
            LogicalGrouping groupDetail = logicalGroupingService.getById(logicalGroupingId);
            Assert.notNull(groupDetail, "记录 {} 未找到", logicalGroupingId);
            HashSet<String> updateObjNumLogicalGroupingIdSet = new HashSet<>();
            updateObjNumLogicalGroupingIdSet.add(logicalGroupingId);

            //添加关系前删除旧的关系（级联删除和父编组的关系）
            ArrayList<String> logicalGroupingIdList = new ArrayList<>();
            logicalGroupingIdList.add(logicalGroupingId);
            if(ObjectUtil.isNotEmpty(groupDetail.getParentId()) && !"0".equals(groupDetail.getParentId())){
                logicalGroupingIdList.add(groupDetail.getParentId());
            }
            if(!ObjectUtil.isAllEmpty(deleteObjIds, addObjIds) ){
                ArrayList<String> deleteIds = new ArrayList<>();
                deleteIds.addAll(deleteObjIds);
                deleteIds.addAll(addObjIds);
                List<LogicalObjectInfo> list = lambdaQuery()
                        .eq(ObjectUtil.isNotEmpty(projectId), LogicalObjectInfo::getProjectId, projectId)
                        .in(ObjectUtil.isNotEmpty(logicalGroupingIdList), LogicalObjectInfo::getLogicalGroupingId, logicalGroupingIdList)
                        .in(ObjectUtil.isNotEmpty(deleteIds), LogicalObjectInfo::getObjId, deleteIds)
                        .list();
                for (LogicalObjectInfo logicalObject : list) {
                    updateObjNumLogicalGroupingIdSet.add(logicalObject.getLogicalGroupingId());
                }
                this.removeByIds(list.stream().map(item->item.getId()).collect(Collectors.toList()));
            }
            if(ObjectUtil.isNotEmpty(updateObjIds)){
                List<LogicalObjectInfo> list = lambdaQuery()
                        .eq(ObjectUtil.isNotEmpty(projectId), LogicalObjectInfo::getProjectId, projectId)
                        .in(ObjectUtil.isNotEmpty(updateObjIds), LogicalObjectInfo::getObjId, updateObjIds)
                        .list();
                for (LogicalObjectInfo logicalObject : list) {
                    updateObjNumLogicalGroupingIdSet.add(logicalObject.getLogicalGroupingId());
                }
                this.removeByIds(list.stream().map(item->item.getId()).collect(Collectors.toList()));
            }
            List<LogicalObjectInfo> LogicalObjects = new ArrayList<>();
            addObjIds.addAll(updateObjIds);
            if(ObjectUtil.isNotEmpty(addObjIds)){
                DmpInParam objectParam = new DmpInParam();
                objectParam.setIds(addObjIds.toArray(new String[addObjIds.size()]));
                objectParam.setProjectId(projectId);
                JSONArray arrayData = dmpFeignClient.listObjectDataByIdsFeign(objectParam).getData();
                for (Object data : arrayData){
                    JSONObject groupExtraJson = new JSONObject();
                    JSONObject info = JSON.parseObject(JSON.toJSONString(data));
                    LogicalObjectInfo logicalObject = new LogicalObjectInfo();
                    logicalObject.setProjectId(projectId);
                    logicalObject.setObjId(info.getString("id"));
                    logicalObject.setLogicalGroupingId(logicalGroupingId);
                    logicalObject.setObjName(info.getString("localName"));
                    logicalObject.setLocalId(info.getString("localId"));
                    logicalObject.setObjType(info.getString("objType"));
                    groupExtraJson.put("buildId", info.getString("buildingId"));
                    groupExtraJson.put("buildName", info.getString("buildingName"));
                    groupExtraJson.put("floorId", info.getString("floorId"));
                    groupExtraJson.put("floorName", info.getString("floorName"));
                    groupExtraJson.put("spaceId", info.getString("spaceId"));
                    groupExtraJson.put("spaceName", info.getString("spaceName"));
                    logicalObject.setGroupExtra(groupExtraJson);
                    LogicalObjects.add(logicalObject);
                }
                result = saveBatch(LogicalObjects);
            }
            for (String groupingId : updateObjNumLogicalGroupingIdSet) {
                updateObjNum(groupingId);
            }
        }
        return result;
    }


    private void updateObjNum(String lgicalGroupingId) {
        //更新编组对象数量
        LogicalGrouping groupDetail = logicalGroupingService.getById(lgicalGroupingId);
        Integer count = lambdaQuery().eq(LogicalObjectInfo::getLogicalGroupingId, lgicalGroupingId).count();
        LogicalGrouping logicalGrouping = new LogicalGrouping();
        logicalGrouping.setLogicalGroupingId(lgicalGroupingId);
        logicalGrouping.setObjNum(count);
        logicalGroupingService.updateById(logicalGrouping);
        if (ObjectUtil.isNotEmpty(groupDetail.getParentId()) && !"0".equals(groupDetail.getParentId())) {
            //更新父编组对象数量
            List<LogicalGrouping> list = logicalGroupingService.lambdaQuery().nested(q -> q.eq(LogicalGrouping::getLogicalGroupingId, groupDetail.getParentId()).or().eq(LogicalGrouping::getParentId, groupDetail.getParentId())).select(LogicalGrouping::getLogicalGroupingId).list();
            list.add(logicalGrouping);
            List<String> logicalGroupingIds = list.stream().map(LogicalGrouping::getLogicalGroupingId).collect(Collectors.toList());
            Integer parentCount = lambdaQuery().in(LogicalObjectInfo::getLogicalGroupingId, logicalGroupingIds).count();
            LogicalGrouping logicalGroupingParent = new LogicalGrouping();
            logicalGroupingParent.setLogicalGroupingId(groupDetail.getParentId());
            logicalGroupingParent.setObjNum(parentCount);
            logicalGroupingService.updateById(logicalGroupingParent);
        }
    }

    public boolean deleteByLogicalObjectIds(List<String> logicalGroupingIds) {
        boolean remove = lambdaUpdate().in(ObjectUtil.isNotEmpty(logicalGroupingIds), LogicalObjectInfo::getLogicalGroupingId, logicalGroupingIds).remove();
        return remove;
    }

    public JsonResult queryLogicalLoopObjectDetails(LogicalObjectInfoDTO logicalObject) {
        //通过逻辑编组ID查询逻辑编组下设备
        List<LogicalObjectInfo> groupingLogicalObjects = listLogicalObjectDTOLocalId(logicalObject);
        String [] objIds = groupingLogicalObjects.stream()
                .map(LogicalObjectInfo::getObjId)
                .toArray(String[]::new);
        if (objIds !=null && objIds.length>0){
            //通过id获取位置信息
            DmpInParam dmpParam = new DmpInParam();
            dmpParam.setIds(objIds);
            dmpParam.setProjectId(logicalObject.getProjectId());
            DmpResult<JSONArray> jsonArrayDmpResult = dmpFeignClient.listObjectDataByIdsFeign(dmpParam);
            JSONArray data = jsonArrayDmpResult.getData();
            //TODO
/*            QueryWrapper<LogicalObjectInfo> queryWrapper = new QueryWrapper<>();
            List<String> childByIds = null;
            if(ObjectUtil.isNotEmpty(logicalObject.getLogicalGroupingId())){
                childByIds = logicalGroupingService.selectChildByIdNotRecursive(logicalObject.getLogicalGroupingId());
            }
            queryWrapper.eq(ObjectUtil.isNotEmpty(logicalObject.getProjectId()), "PROJECT_ID_", logicalObject.getProjectId())
                    .in(ObjectUtil.isNotEmpty(childByIds), "LOGICAL_GROUPING_ID_", childByIds)
                    .in(ObjectUtil.isNotEmpty(logicalObject.getLogicalGroupingIds()), "LOGICAL_GROUPING_ID_", logicalObject.getLogicalGroupingIds())
                    .eq(ObjectUtil.isNotEmpty(logicalObject.getFloorId()), "FLOOR_ID_", logicalObject.getFloorId());
            List<LogicalObjectInfo> logicalObjectInfos = logicalObjectInfoMapper.selectList(queryWrapper);*/
            //查询2级编组 1级编组
            return JsonResult.Success().setData(data);
        }

        return JsonResult.Success().setData(null);

       }

    public List<LogicalObjectInfo> listLogicalObjectDTOLocalId(LogicalObjectInfoDTO record) {
        QueryWrapper<LogicalObjectInfo> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq(ObjectUtil.isNotEmpty(record.getProjectId()), "PROJECT_ID_", record.getProjectId())
        .in(ObjectUtil.isNotEmpty(record.getLogicalGroupingId()), "LOGICAL_GROUPING_ID_", logicalGroupingService.selectChildByIdNotRecursive(record.getLogicalGroupingId()))
        .in(ObjectUtil.isNotEmpty(record.getLogicalGroupingIds()), "LOGICAL_GROUPING_ID_", record.getLogicalGroupingIds())
        .in(ObjectUtil.isNotEmpty(record.getObjIds()), "OBJ_ID_", record.getObjIds())
        .eq(ObjectUtil.isNotEmpty(record.getFloorId()), "FLOOR_ID_", record.getFloorId())
        .nested(ObjectUtil.isNotEmpty(record.getKeyWord()),q -> q.like("OBJ_NAME_", record.getKeyWord())
        .or().eq("LOCAL_ID_", record.getKeyWord()));
        List<LogicalObjectInfo> logicalGroupingList = logicalObjectInfoMapper.selectList(queryWrapper);
        return logicalGroupingList;

    }

    public JsonPageResult queryLogicalObject(LogicalObjectInfoDTO logicalObjectDTO) {
        IPage<LogicalObjectInfo> memberPage = new Page<>(logicalObjectDTO.getPage(), logicalObjectDTO.getSize(), true);
        QueryWrapper<LogicalObjectInfo> queryWrapper = new QueryWrapper<>();
        List<String> childByIds = null;
        if(ObjectUtil.isNotEmpty(logicalObjectDTO.getLogicalGroupingId())){
            childByIds = logicalGroupingService.selectChildByIdNotRecursive(logicalObjectDTO.getLogicalGroupingId());
        }
        queryWrapper.eq(ObjectUtil.isNotEmpty(logicalObjectDTO.getProjectId()), "PROJECT_ID_", logicalObjectDTO.getProjectId())
                .in(ObjectUtil.isNotEmpty(childByIds), "LOGICAL_GROUPING_ID_", childByIds)
                .in(ObjectUtil.isNotEmpty(logicalObjectDTO.getLogicalGroupingIds()), "LOGICAL_GROUPING_ID_", logicalObjectDTO.getLogicalGroupingIds())
                .eq(ObjectUtil.isNotEmpty(logicalObjectDTO.getFloorId()), "FLOOR_ID_", logicalObjectDTO.getFloorId())
                .and(ObjectUtil.isNotEmpty(logicalObjectDTO.getKeyWord()),q -> q.like("OBJ_NAME_", logicalObjectDTO.getKeyWord()).or().like("LOCAL_ID_", logicalObjectDTO.getKeyWord()));
        IPage pageList = this.getBaseMapper().selectPage(memberPage, queryWrapper);
        JsonPageResult result = JsonPageResult.getSuccess("");
        result.setPageData(pageList);
        return result;
    }

    public JsonPageResult queryLogicalObjectNotGrouping(LogicalObjectInfoDTO logicalObjectDTO) {
        String projectId = logicalObjectDTO.getProjectId();
        String ibmsClassCode = logicalObjectDTO.getIbmsClassCode();
        String ibmsSceneCode = logicalObjectDTO.getIbmsSceneCode();
        String floorId = logicalObjectDTO.getFloorId();
        String objName = logicalObjectDTO.getObjName();
        String keyWord = logicalObjectDTO.getKeyWord();
        DmpInParam param = new DmpInParam();
        JSONObject criteria = new JSONObject();
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("ibmsClassCode", ibmsClassCode);
        jsonObject.put("ibmsSceneCode", ibmsSceneCode);
        criteria.put("criteria",jsonObject);
        param.setProjectId(projectId);
        param.setCondition(criteria);
        JSONArray allDataResult = dmpFeignClient.listObjectDataFeign(param).getData();
        //所有设备的ids
        List<String> allIds = allDataResult.stream()
                .filter(object-> StringUtils.isEmpty(floorId) ? true:(JSON.parseObject(JSON.toJSONString(object))).getString("floorId").equals(floorId))
                .filter(object-> StringUtils.isEmpty(keyWord) ? true:(JSON.parseObject(JSON.toJSONString(object))).getString("localName").contains(keyWord))
                .map(object -> (JSON.parseObject(JSON.toJSONString(object))).getString("id"))
                .collect(Collectors.toList());
        QueryWrapper<LogicalObjectInfo> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq(ObjectUtil.isNotEmpty(logicalObjectDTO.getProjectId()), "PROJECT_ID_", logicalObjectDTO.getProjectId())
                .eq(ObjectUtil.isNotEmpty(logicalObjectDTO.getFloorId()), "FLOOR_ID_", logicalObjectDTO.getFloorId())
                .and(ObjectUtil.isNotEmpty(logicalObjectDTO.getKeyWord()),q -> q.like("OBJ_NAME_", keyWord));
        List<String> existIds = logicalObjectInfoMapper.selectList(queryWrapper).stream().map(result -> result.getObjId()).collect(Collectors.toList());
        String [] notExistIds = allIds.stream()
                .filter(all -> existIds.stream().noneMatch(existId -> existId.equals(all))).toArray(String[]::new);
        List<JSONObject> equipList = new ArrayList<>();
        if (notExistIds.length>0){
            DmpInParam objectParam = new DmpInParam();
            objectParam.setIds(notExistIds);
            objectParam.setProjectId(projectId);
            JSONArray arrayData = dmpFeignClient.listObjectDataByIdsFeign(objectParam).getData();
            for (Object objectInfo : arrayData){
                JSONObject info = JSON.parseObject(JSON.toJSONString(objectInfo));
                JSONObject equip = new JSONObject();
                equip.put("objName", info.getString("localName"));
                equip.put("localId", info.getString("localId"));
                equip.put("localName", info.getString("localName"));
                equip.put("objectId", info.getString("id"));
                equip.put("lightLocate", info.getString("lightLocate"));
                equip.put("floorId", info.getString("floorId"));
                equip.put("floorName", info.getString("floorName"));
                equipList.add(equip);
            }
        }
        //分页
        Integer page = logicalObjectDTO.getPage();
        Integer size = logicalObjectDTO.getSize();
        int totalSize = equipList.size();
        Page<JSONObject> pageResult = null;
        if (page != null && size != null) {
            Integer skip = (page - 1) * size;
            equipList = equipList.stream().skip(skip).limit(size).collect(Collectors.toList());
            pageResult = new Page<>(page, size, totalSize);
        }
        pageResult.setRecords(equipList);
        JsonPageResult success = JsonPageResult.getSuccess("");
        success.setPageData(pageResult);
        return success;
    }

    public JsonResult queryLightingObject(LogicalObjectInfoDTO logicalObjectDTO) {
        String projectId = logicalObjectDTO.getProjectId();
        String logicalGroupingId = logicalObjectDTO.getLogicalGroupingId();
        List<JSONObject> notGroupIngobjectList = queryLogicalObjectNotGrouping(logicalObjectDTO).getResult().getData();
        for (JSONObject object : notGroupIngobjectList) {
            object.put("checked", "uncheck");
        }
        if (ObjectUtil.isNotEmpty(logicalGroupingId)) {
            List<LogicalObjectInfo> logicalObjectDTOS = queryLogicalObject(logicalObjectDTO).getResult().getData();
            Map<String,LogicalObjectInfo> idToLobjMap = logicalObjectDTOS.stream().collect(Collectors.toMap(LogicalObjectInfo::getObjId, lobj -> lobj));
            String [] groupingObjIds = logicalObjectDTOS.stream().map(item -> item.getObjId()).toArray(String[]::new);
            DmpInParam dmpInParam = new DmpInParam();
            dmpInParam.setProjectId(logicalObjectDTO.getProjectId());
            dmpInParam.setIds(groupingObjIds);
            JSONArray data = dmpFeignClient.listObjectDataByIdsFeign(dmpInParam).getData();
            List<JSONObject> groupIngobjectList = data.stream().map(item -> JSONObject.parseObject(JSON.toJSONString(item))).map(item -> {
                JSONObject object = new JSONObject();
                if(idToLobjMap.containsKey(item.getString("id")) && !ObjectUtils.isEmpty(idToLobjMap.get(item.getString("id")) )){
                    LogicalObjectInfo lObject = idToLobjMap.get(item.getString("id"));
                    object.put("floorId",lObject.getFloorId());
                    object.put("floorName",lObject.getFloorName());
                    object.put("buildId",lObject.getBuildId());
                    object.put("buildName",lObject.getBuildName());
                    object.put("spaceId",lObject.getSpaceId());
                    object.put("spaceName",lObject.getSpaceName());
                    object.put("lightLocate",item.getString("lightLocate"));
                    object.put("objectId",item.getString("id"));
                }
                object.put("logicalGroupingId", logicalGroupingId);
                object.put("checked", "checked");
                return object;
            }).collect(Collectors.toList());
            notGroupIngobjectList.addAll(groupIngobjectList);
        }
        if(org.apache.commons.lang.StringUtils.isNotBlank(logicalObjectDTO.getFloorId())){
            //按照楼层筛选回路
            notGroupIngobjectList =  notGroupIngobjectList.stream().filter(item -> logicalObjectDTO.getFloorId().equals(((JSONObject)item).getString("floorId"))).collect(Collectors.toList());
        }
        Map<String, List<JSONObject>> lightLocate = notGroupIngobjectList.stream().collect(Collectors.groupingBy(item -> item.getString("lightLocate")));
        DmpInParam dmpInParam = new DmpInParam();
        JSONObject condition = new JSONObject();
        condition.put("code","lightLocate");
        condition.put("classCode","SELTCC");
        dmpInParam.setProjectId(projectId);
        dmpInParam.setCondition(condition);
        JSONArray data = dmpFeignClient.listPointDefinerFeign(dmpInParam).getData();
        ArrayList<JSONObject> objResult = new ArrayList<>();
        if (data.size() == 1) {
            JSONObject jsonObject = JSON.parseObject(JSON.toJSONString(data.get(0)));
            JSONArray dataSource = jsonObject.getJSONArray("dataSource");
            Map<String, String> lightLocateCodeNameMap = dataSource.stream().map(item -> JSONObject.parseObject(JSON.toJSONString(item))).collect(Collectors.toMap(item -> item.getString("code"), item -> item.getString("name")));
            for (Map.Entry<String, List<JSONObject>> entry : lightLocate.entrySet()) {
                JSONObject tmp = new JSONObject();
                tmp.put("code", entry.getKey());
                tmp.put("name", lightLocateCodeNameMap.get(entry.getKey()));
                tmp.put("children", entry.getValue());
                objResult.add(tmp);
            }
        }
        return JsonResult.Success().setData(objResult);
    }


    public Integer selectCountByEquipType(String projectId, String ibmsSceneCode, String ibmsClassCode) {
        return baseMapper.selectCountByEquipType(projectId, ibmsSceneCode, ibmsClassCode);
    }

    public List<LogicalObjectInfoDTO> listLogicalObjectDTO(LogicalObjectInfoDTO record) {
        QueryWrapper<LogicalObjectInfo> queryWrapper = new QueryWrapper<>();
        List<String> childIds = new ArrayList<>();
        if (ObjectUtil.isNotEmpty(record.getLogicalGroupingId())) {
            childIds = logicalGroupingService.selectChildByIdNotRecursive(record.getLogicalGroupingId());
            Assert.isTrue(ObjectUtil.isNotEmpty(childIds), "编组记录未找到");
        }
        queryWrapper.lambda().eq(ObjectUtil.isNotEmpty(record.getGroupCode()), LogicalObjectInfo::getGroupCode, record.getGroupCode())
                .eq(ObjectUtil.isNotEmpty(record.getProjectId()), LogicalObjectInfo::getProjectId, record.getProjectId())
                .in(ObjectUtil.isNotEmpty(childIds), LogicalObjectInfo::getLogicalGroupingId, childIds)
                .in(ObjectUtil.isNotEmpty(record.getLogicalGroupingIds()), LogicalObjectInfo::getLogicalGroupingId, record.getLogicalGroupingIds())
                .eq(ObjectUtil.isNotEmpty(record.getFloorId()), LogicalObjectInfo::getFloorId, record.getFloorId())
                .and(ObjectUtil.isNotEmpty(record.getKeyWord()), q -> q.like(LogicalObjectInfo::getObjName, record.getKeyWord()).or().eq(LogicalObjectInfo::getLocalId, record.getKeyWord()));
        List<LogicalObjectInfo> logicalObjects = logicalObjectInfoMapper.selectList(queryWrapper);
        return ConvertLogicalObject.INSTANCE.convert2DTOList(logicalObjects);
    }
}