package com.redxun.monitor.core.service;

import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.redxun.common.base.db.BaseDao;
import com.redxun.common.base.db.BaseService;
import com.redxun.common.base.entity.JsonResult;
import com.redxun.common.service.impl.SuperServiceImpl;
import com.redxun.monitor.core.entity.ShiftTypeConfig;
import com.redxun.monitor.core.mapper.ShiftTypeConfigMapper;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import javax.annotation.Resource;

/**
* [交接班表]业务服务类
*/
@Service
public class ShiftTypeConfigServiceImpl extends SuperServiceImpl<ShiftTypeConfigMapper, ShiftTypeConfig> implements BaseService<ShiftTypeConfig> {

    @Resource
    private ShiftTypeConfigMapper shiftTypeConfigMapper;

    @Override
    public BaseDao<ShiftTypeConfig> getRepository() {
        return shiftTypeConfigMapper;
    }

    public JsonResult<List<ShiftTypeConfig>> queryShiftTypeConfig(ShiftTypeConfig shiftType) {
        QueryWrapper<ShiftTypeConfig> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("PROJECT_ID_", shiftType.getProjectId())
                .eq("VALID_", "1")
        .orderByAsc("SEQUENCE_");
        List<ShiftTypeConfig> shiftTypeConfigList = shiftTypeConfigMapper.selectList(queryWrapper);
        return JsonResult.Success().setData(shiftTypeConfigList);
    }

    public Map<String, String> queryShiftTypeConfigMap(ShiftTypeConfig shiftType) {
        QueryWrapper<ShiftTypeConfig> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("PROJECT_ID_", shiftType.getProjectId())
                .eq("VALID_", "1")
                .orderByAsc("SEQUENCE_");
        List<ShiftTypeConfig> shiftTypeConfigList = shiftTypeConfigMapper.selectList(queryWrapper);
        Map<String, String> shiftTypeMap = new HashMap<>();
        shiftTypeConfigList.forEach(shiftTypeConfig -> {
            shiftTypeMap.put(shiftTypeConfig.getShiftType(), shiftTypeConfig.getShiftName());
        });
        return shiftTypeMap;
    }

    public JsonResult saveShiftTypeConfig(ShiftTypeConfig shiftType) {
        try {
            if (Objects.isNull(shiftType.getSequence())) {
                List<ShiftTypeConfig> listJsonResult = queryShiftTypeConfig(shiftType).getData();
                Integer order = 1;
                if (CollectionUtil.isNotEmpty(listJsonResult)){
                    ShiftTypeConfig shiftTypeConfig = listJsonResult.get(listJsonResult.size() - 1);
                    order = shiftTypeConfig.getSequence()+1;
                }
                shiftType.setSequence(order);
            }
            shiftType.setValid(1);
            shiftTypeConfigMapper.insert(shiftType);
        }catch (Exception e){
            return JsonResult.getFailResult("保存班次失败"+e.getMessage());
        }
        return JsonResult.Success("保存班次成功");
    }

    public JsonResult updateShiftTypeConfig(List<ShiftTypeConfig> shiftTypeList) {
        try {
            updateBatchById(shiftTypeList);
        }catch (Exception e){
            return JsonResult.getFailResult("修改班次失败"+e.getMessage());
        }
        return JsonResult.Success("修改班次成功");
    }

    public JsonResult removeShiftTypeConfig(ShiftTypeConfig shiftType) {
        try {
            shiftType.setValid(0);
            shiftTypeConfigMapper.updateById(shiftType);
        }catch (Exception e){
            return JsonResult.getFailResult("删除班次失败"+e.getMessage());
        }
        return JsonResult.Success("删除班次成功");
    }
}
