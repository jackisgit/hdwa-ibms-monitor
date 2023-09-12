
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
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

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

   /* private boolean updateGroupObjectRelation(LogicalObjectInfoDTO objectDTO, List<String> deleteObjList, List<String> addObjList, List<String> updateObjList) throws Exception {
        boolean result = true;
        if (!ObjectUtil.isAllEmpty(deleteObjList, addObjList, updateObjList)) {
            LogicalGrouping groupDetail = logicalGroupingService.getById(objectDTO.getLogicalGroupingId());
            Assert.notNull(groupDetail, "记录 {} 未找到", objectDTO.getLogicalGroupingId());
            HashSet<String> updateObjNum = new HashSet<>();
            updateObjNum.add(objectDTO.getLogicalGroupingId());

            //添加关系前删除旧的关系（级联删除和父编组的关系）
            ArrayList<String> logicalGroupingIdList = new ArrayList<>();
            logicalGroupingIdList.add(objectDTO.getLogicalGroupingId());
            if (ObjectUtil.isNotEmpty(groupDetail.getParentId()) && !"0".equals(groupDetail.getParentId())) {
                logicalGroupingIdList.add(groupDetail.getParentId());
            }
            if (!ObjectUtil.isAllEmpty(deleteObjList, addObjList)) {
                ArrayList<String> deleteIds = new ArrayList<>();
                deleteIds.addAll(deleteObjList);
                deleteIds.addAll(addObjList);
                List<LogicalObjectInfo> list = lambdaQuery()
                        .eq(ObjectUtil.isNotEmpty(objectDTO.getGroupCode()), LogicalObjectInfo::getGroupCode, objectDTO.getGroupCode())
                        .eq(ObjectUtil.isNotEmpty(objectDTO.getProjectId()), LogicalObjectInfo::getProjectId, objectDTO.getProjectId())
                        .in(ObjectUtil.isNotEmpty(logicalGroupingIdList), LogicalObjectInfo::getLogicalGroupingId, logicalGroupingIdList)
                        .in(LogicalObjectInfo::getObjId, deleteIds)
                        .list();
                for (LogicalObjectInfo logicalObject : list) {
                    updateObjNum.add(logicalObject.getLogicalGroupingId());
                }
                this.removeByIds(list.stream().map(item -> item.getId()).collect(Collectors.toList()));
            }
            if (ObjectUtil.isNotEmpty(updateObjList)) {
                List<LogicalObjectInfo> list = lambdaQuery()
                        .eq(ObjectUtil.isNotEmpty(objectDTO.getGroupCode()), LogicalObjectInfo::getGroupCode, objectDTO.getGroupCode())
                        .eq(ObjectUtil.isNotEmpty(objectDTO.getProjectId()), LogicalObjectInfo::getProjectId, objectDTO.getProjectId())
                        .in(LogicalObjectInfo::getObjId, updateObjList)
                        .list();
                for (LogicalObjectInfo logicalObject : list) {
                    updateObjNum.add(logicalObject.getLogicalGroupingId());
                }
                this.removeByIds(list.stream().map(item -> item.getId()).collect(Collectors.toList()));
            }
            //逻辑编组添加对象
            if (ObjectUtil.isNotEmpty(addObjList)) {
                result= lambdaUpdate().set(LogicalObjectInfo::getLogicalGroupingId, objectDTO.getLogicalGroupingId())
                        .eq(ObjectUtil.isNotEmpty(objectDTO.getGroupCode()), LogicalObjectInfo::getGroupCode, objectDTO.getGroupCode())
                        .eq(ObjectUtil.isNotEmpty(objectDTO.getProjectId()), LogicalObjectInfo::getProjectId, objectDTO.getProjectId())
                        .in(LogicalObjectInfo::getObjId, addObjList).update();
            }
            for (String lgicalGroupingId : updateObjNum) {
                updateObjNum(lgicalGroupingId);
            }
        }
        return result;
    }*/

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
                for (String addObjId : addObjIds){
                    JSONObject groupExtraJson = new JSONObject();
                    DmpInParam objectParam = new DmpInParam();
                    objectParam.setId(addObjId);
                    objectParam.setProjectId(projectId);
                    Object objectInfo = dmpFeignClient.getObjectDataByIdFeign(objectParam).getData();
                    JSONObject info = JSON.parseObject(JSON.toJSONString(objectInfo));
                    LogicalObjectInfo logicalObject = new LogicalObjectInfo();
                    logicalObject.setProjectId(projectId);
                    logicalObject.setObjId(addObjId);
                    logicalObject.setLogicalGroupingId(logicalGroupingId);
                    logicalObject.setObjName(info.getString("wD_huiyunbendimingcheng"));
                    logicalObject.setLocalId(info.getString("localId"));
                    logicalObject.setObjType(info.getString("objType"));
                    groupExtraJson.put("buildId", info.getString("所在建筑-id"));
                    groupExtraJson.put("floorId", info.getString("所在楼层-id"));
                    groupExtraJson.put("floorName", info.getString("所在楼层-id"));
                    groupExtraJson.put("spaceId", info.getString(""));
                    groupExtraJson.put("buildName", info.getString(""));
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

    //批量删除
    public boolean deteleByLogicalGroupingObjIds(List<String> objIds, String logicalGroupingId) {
        boolean remove = lambdaUpdate().in(ObjectUtil.isNotEmpty(objIds), LogicalObjectInfo::getObjId, objIds)
                .eq(ObjectUtil.isNotEmpty(objIds), LogicalObjectInfo::getLogicalGroupingId, logicalGroupingId).remove();
        return remove;

    }

    public JsonResult queryLogicalLoopObjectDetails(LogicalObjectInfoDTO logicalObject) {
        //通过逻辑编组ID查询逻辑编组下设备
        List<LogicalObjectInfo> groupingLogicalObjects = listLogicalObjectDTOLocalId(logicalObject);
        String [] objIds = groupingLogicalObjects.stream()
                .map(LogicalObjectInfo::getObjId)
                .toArray(String[]::new);
        if (objIds!=null && objIds.length>0){
            //通过id获取位置信息
            DmpInParam dmpParam = new DmpInParam();
            dmpParam.setIds(objIds);
            dmpParam.setProjectId(logicalObject.getProjectId());
            DmpResult<JSONArray> jsonArrayDmpResult = dmpFeignClient.listObjectDataByIdsFeign(dmpParam);
            JSONArray data = jsonArrayDmpResult.getData();
            //TODO
            QueryWrapper<LogicalObjectInfo> queryWrapper = new QueryWrapper<>();
            List<String> childByIds = null;
            if(ObjectUtil.isNotEmpty(logicalObject.getLogicalGroupingId())){
                childByIds = logicalGroupingService.selectChildByIdNotRecursive(logicalObject.getLogicalGroupingId());
            }
            queryWrapper.eq(ObjectUtil.isNotEmpty(logicalObject.getProjectId()), "PROJECT_ID_", logicalObject.getProjectId())
                    .in(ObjectUtil.isNotEmpty(childByIds), "LOGICAL_GROUPING_ID_", childByIds)
                    .in(ObjectUtil.isNotEmpty(logicalObject.getLogicalGroupingIds()), "LOGICAL_GROUPING_ID_", logicalObject.getLogicalGroupingIds())
                    .eq(ObjectUtil.isNotEmpty(logicalObject.getFloorId()), "FLOOR_ID_", logicalObject.getFloorId());
            List<LogicalObjectInfo> logicalObjectInfos = logicalObjectInfoMapper.selectList(queryWrapper);
            //查询2级编组 1级编组
            return JsonResult.Success().setData(logicalObjectInfos);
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
                .filter(object-> StringUtils.isEmpty(floorId) ? true:(JSON.parseObject(JSON.toJSONString(object))).getString("所在楼层-id").equals(floorId))
                .filter(object-> StringUtils.isEmpty(objName) ? true:(JSON.parseObject(JSON.toJSONString(object))).getString("wD_huiyunbendimingcheng").contains(objName))
                .map(object -> (JSON.parseObject(JSON.toJSONString(object))).getString("id"))
                .collect(Collectors.toList());
        QueryWrapper<LogicalObjectInfo> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq(ObjectUtil.isNotEmpty(logicalObjectDTO.getProjectId()), "PROJECT_ID_", logicalObjectDTO.getProjectId())
                .eq(ObjectUtil.isNotEmpty(logicalObjectDTO.getFloorId()), "FLOOR_ID_", logicalObjectDTO.getFloorId())
                .and(ObjectUtil.isNotEmpty(logicalObjectDTO.getKeyWord()),q -> q.like("OBJ_NAME_", logicalObjectDTO.getKeyWord()));
        List<String> existIds = logicalObjectInfoMapper.selectList(queryWrapper).stream().map(result -> result.getObjId()).collect(Collectors.toList());
        String [] notExistIds = allIds.stream()
                .filter(all -> existIds.stream().noneMatch(existId -> existId.equals(all))).toArray(String[]::new);
        List<EquipListModel> equipList = new ArrayList<>();
        if (notExistIds.length>0){
            for (String notExistId :notExistIds){
                DmpInParam objectParam = new DmpInParam();
                objectParam.setId(notExistId);
                objectParam.setProjectId(projectId);
                Object objectInfo = dmpFeignClient.getObjectDataByIdFeign(objectParam).getData();
                JSONObject info = JSON.parseObject(JSON.toJSONString(objectInfo));
                EquipListModel equip = new EquipListModel();
                equip.setName(info.getString("wD_huiyunbendimingcheng"));
                equip.setLocalId(info.getString("localId"));
                equip.setObjectId(info.getString("id"));
                JSONObject floorObject = JSON.parseObject(JSON.toJSONString(info.getJSONArray("所在楼层").get(0)));
                equip.setFloorName(floorObject.getString("ibmsxianshibianma"));
                equip.setFloorId(floorObject.getString("id"));
                equipList.add(equip);
            }
        }
        //分页
        Integer page = logicalObjectDTO.getPage();
        Integer size = logicalObjectDTO.getSize();
        int totalSize = equipList.size();
        Page<EquipListModel> pageResult = null;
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
}