package com.redxun.monitor.core.service;

import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Joiner;
import com.redxun.common.base.entity.JsonResult;
import com.redxun.monitor.core.dto.GroupControlDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

/**
 * @description: 空调末端群组控制
 * @author: liurs
 * @date: 2023/09/19 17:06
 * @version: V1.0
 */
@Service
public class GroupControlServiceImpl {

    @Autowired
    RedisTemplate<String,Object> redisTemplate;

    private static final Joiner joiner = Joiner.on(":").skipNulls();


    public JsonResult saveBatchGroupControl(GroupControlDTO groupControlDto) {
        String projectId = groupControlDto.getProjectId();
        String logicalGroupId = groupControlDto.getObjectId();
        String ibmsClassCode = groupControlDto.getIbmsClassCode();
        String ibmsSceneCode = groupControlDto.getIbmsSceneCode();
        JSONObject jsonObject = groupControlDto.getJsonObject();
        try {
            redisTemplate.opsForValue().set(joiner.join("EQUIP_GROUP_CONTROL",projectId, ibmsClassCode, ibmsSceneCode, logicalGroupId), jsonObject);
        }catch (Exception e){
            e.printStackTrace();
            return JsonResult.Fail().setData("保存失败");
        }
        return JsonResult.Success().setData("保存成功");
    }

    public JsonResult queryGroupControl(GroupControlDTO groupControlDto) {
        String projectId = groupControlDto.getProjectId();
        String logicalGroupId = groupControlDto.getObjectId();
        String ibmsClassCode = groupControlDto.getIbmsClassCode();
        String ibmsSceneCode = groupControlDto.getIbmsSceneCode();
        JSONObject jsonObject ;
        try {
            jsonObject = (JSONObject) redisTemplate.opsForValue().get(joiner.join("EQUIP_GROUP_CONTROL",projectId, ibmsClassCode, ibmsSceneCode, logicalGroupId));
        }catch (Exception e){
            e.printStackTrace();
            return JsonResult.Fail().setData("查询失败");
        }
        return JsonResult.Success().setData(jsonObject);
    }

    public JsonResult saveBatchFloorControl(GroupControlDTO groupControlDto) {
        String projectId = groupControlDto.getProjectId();
        String floorId = groupControlDto.getObjectId();
        String ibmsClassCode = groupControlDto.getIbmsClassCode();
        String ibmsSceneCode = groupControlDto.getIbmsSceneCode();
        JSONObject jsonObject = groupControlDto.getJsonObject();
        try {
            redisTemplate.opsForValue().set(joiner.join("EQUIP_GROUP_CONTROL",projectId, ibmsClassCode, ibmsSceneCode, floorId), jsonObject);
        }catch (Exception e){
            e.printStackTrace();
            return JsonResult.Fail().setData("保存失败");
        }
        return JsonResult.Success().setData("保存成功");
    }

    public JsonResult queryFloorControl(GroupControlDTO groupControlDto) {
        String projectId = groupControlDto.getProjectId();
        String floorId = groupControlDto.getObjectId();
        String ibmsClassCode = groupControlDto.getIbmsClassCode();
        String ibmsSceneCode = groupControlDto.getIbmsSceneCode();
        JSONObject jsonObject;
        try {
            jsonObject = (JSONObject) redisTemplate.opsForValue().get(joiner.join("EQUIP_GROUP_CONTROL",projectId, ibmsClassCode, ibmsSceneCode, floorId));
        }catch (Exception e){
            e.printStackTrace();
            return JsonResult.Fail().setData("查询失败");
        }
        return JsonResult.Success().setData(jsonObject);
    }
}
