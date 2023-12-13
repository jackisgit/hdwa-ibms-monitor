package com.redxun.monitor.core.service;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.lang.UUID;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.redxun.common.base.db.BaseDao;
import com.redxun.common.base.db.BaseService;
import com.redxun.common.base.entity.JsonResult;
import com.redxun.common.service.impl.SuperServiceImpl;
import com.redxun.core.feign.ConfigFeignClient;
import com.redxun.monitor.core.dto.xinke.DutyRecordSendMessage;
import com.redxun.monitor.core.entity.ShiftTypeConfig;
import com.redxun.monitor.core.mapper.ShiftTypeConfigMapper;
import com.redxun.monitor.job.PushXinkeUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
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

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @Autowired
    private PushXinkeUtils pushXinkeUtils;

    @Autowired
    private ConfigFeignClient configFeignClient;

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

    public JSONArray queryDutyRecordList() {
        // 发送时间
        DateTimeFormatter df = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        String sendTime = df.format(LocalDateTime.now());

        // 获取项目id
        Map<String, String> projectMap = configFeignClient.getProjectRelationMap();

        // 最后一次推送时间
        String lastPushTime = stringRedisTemplate.opsForValue().get(PushXinkeUtils.DUTY_RECORD_LASTPUSHTIME);
        List<DutyRecordSendMessage> dutyRecordList = getBaseMapper().queryDutyRecordList(lastPushTime);
        dutyRecordList.removeIf(dto -> !projectMap.keySet().contains(dto.getProjectId()));

        // 操作批次号
        Map<String, Integer> batchNoMap = new HashMap<>();
        dutyRecordList.stream().map(DutyRecordSendMessage::getProjectId).distinct().forEach(projectId -> {
            batchNoMap.put(projectId, pushXinkeUtils.getBatchNo(PushXinkeUtils.DUTY_RECORD_KEY, projectId));
        });

        // 遍历组装数据
        JSONArray result = new JSONArray();
        dutyRecordList.forEach(dto -> {
            dto.setMsgID(UUID.randomUUID().toString().replace("-", ""));
            dto.setSendTime(sendTime);
            dto.setBuildingCode(projectMap.get(dto.getProjectId()));
            dto.setBatchNo(batchNoMap.get(dto.getProjectId()));
            JSONObject jsonObject = JSONObject.parseObject(JSONObject.toJSONString(dto));
            jsonObject.put("class", jsonObject.remove("shiftName"));
            result.add(jsonObject);
        });
        stringRedisTemplate.opsForValue().set(PushXinkeUtils.DUTY_RECORD_LASTPUSHTIME, sendTime);
        return result;
    }
}
