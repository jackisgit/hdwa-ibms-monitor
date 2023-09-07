
package com.redxun.monitor.core.service;

import cn.hutool.core.lang.Assert;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.redxun.common.base.entity.JsonResult;
import com.redxun.monitor.core.dto.LogicalObjectInfoDTO;
import com.redxun.common.base.db.BaseDao;
import com.redxun.common.base.db.BaseService;
import com.redxun.common.service.impl.SuperServiceImpl;;
import com.redxun.monitor.core.entity.LogicalGrouping;
import com.redxun.monitor.core.entity.LogicalObjectInfo;
import com.redxun.monitor.core.mapper.LogicalObjectInfoMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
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
        boolean result = updateGroupObectRelation(objectDTO, deleteObjIdList, addObjList, updateObjList);
        return JsonResult.getSuccessResult("更新编组信息成功");
    }

    private boolean updateGroupObectRelation(LogicalObjectInfoDTO objectDTO, List<String> deleteObjList, List<String> addObjList, List<String> updateObjList) throws Exception {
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

    public JsonResult queryLogicalObjectDTO(LogicalObjectInfoDTO logicalObject) {
        QueryWrapper<LogicalObjectInfo> queryWrapper = new QueryWrapper<>();
        List<String> childByIds = null;
        if(ObjectUtil.isNotEmpty(logicalObject.getLogicalGroupingId())){
            childByIds = logicalGroupingService.selectChildByIdNotRecursive(logicalObject.getLogicalGroupingId());
        }
        queryWrapper.eq(ObjectUtil.isNotEmpty(logicalObject.getProjectId()), "", logicalObject.getProjectId())
                .in(ObjectUtil.isNotEmpty(childByIds), "", childByIds)
                .in(ObjectUtil.isNotEmpty(logicalObject.getLogicalGroupingIds()), "", logicalObject.getLogicalGroupingIds())
                .eq(ObjectUtil.isNotEmpty(logicalObject.getFloorId()), "", logicalObject.getFloorId());
        List<LogicalObjectInfo> logicalObjectInfos = logicalObjectInfoMapper.selectList(queryWrapper);
        return JsonResult.Success().setData(logicalObjectInfos);
    }
}