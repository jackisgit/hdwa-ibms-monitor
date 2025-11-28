package com.redxun.monitor.core.service;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.redxun.common.base.db.BaseDao;
import com.redxun.common.base.db.BaseService;
import com.redxun.common.service.impl.SuperServiceImpl;
import com.redxun.core.constant.alarm.CommonConstant;
import com.redxun.core.entity.ConfigSysModuleDto;
import com.redxun.core.entity.DmpInParam;
import com.redxun.core.entity.DmpResult;
import com.redxun.core.entity.GroupProjectParam;
import com.redxun.core.feign.ConfigFeignClient;
import com.redxun.core.feign.DmpFeignClient;
import com.redxun.monitor.core.entity.TemplateInfo;
import com.redxun.monitor.core.mapper.TemplateInfoMapper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

/**
 * [数据分析-模版信息]业务服务类
 */
@Service
public class TemplateInfoServiceImpl extends SuperServiceImpl<TemplateInfoMapper, TemplateInfo> implements BaseService<TemplateInfo> {

    @Resource
    private TemplateInfoMapper templateInfoMapper;

    @Resource
    private ConfigFeignClient configFeignClient;

    @Resource
    private DmpFeignClient dmpFeignClient;

    @Override
    public BaseDao<TemplateInfo> getRepository() {
        return templateInfoMapper;
    }

    /**
     * 查询模块树下的设备类型列表
     *
     * @param projectId
     * @return
     */
    public Object queryModelEquipmentTreeList(String projectId) {
        GroupProjectParam groupProjectParam = new GroupProjectParam();
        groupProjectParam.setProjectId(projectId);
        groupProjectParam.setGroupCode("WD");

        //查询模块树
        List<ConfigSysModuleDto> configSysModule = configFeignClient.findConfigSysModuleTreeListFeign(groupProjectParam);

        //去掉system节点
        for (ConfigSysModuleDto module : configSysModule) {
            if (module.getChildren() != null && !module.getChildren().isEmpty()) {

                // 过滤掉 objType = system 的节点
                List<ConfigSysModuleDto> filteredChildren = module.getChildren().stream()
                        .filter(child -> !"system".equals(child.getObjType()))
                        .collect(java.util.stream.Collectors.toList());
                module.setChildren(filteredChildren);
            }
        }
        return configSysModule;
    }

    /**
     * 查询模块树下的系统列表
     *
     * @param projectId
     * @return
     */
    public Object queryModelSystemTreeList(String projectId) {
        GroupProjectParam groupProjectParam = new GroupProjectParam();
        groupProjectParam.setProjectId(projectId);
        groupProjectParam.setGroupCode("WD");

        //查询模块树
        List<ConfigSysModuleDto> configSysModule = configFeignClient.findConfigSysModuleTreeListFeign(groupProjectParam);

        //去掉equipment节点
        for (ConfigSysModuleDto module : configSysModule) {
            if (module.getChildren() != null && !module.getChildren().isEmpty()) {

                // 过滤掉 objType = equipment 的节点
                List<ConfigSysModuleDto> filteredChildren = module.getChildren().stream()
                        .filter(child -> !"equipment".equals(child.getObjType()))
                        .collect(java.util.stream.Collectors.toList());
                module.setChildren(filteredChildren);
            }
        }
        return configSysModule;
    }


    /**
     * 查询设备列表
     *
     * @param params
     * @return
     */
    public Object queryEquipmentList(Map<String, String> params) {
        // 构造请求参数
        DmpInParam dmpInParam = new DmpInParam();
        dmpInParam.setProjectId(params.get(CommonConstant.PROJECT_ID));
        JSONObject condition = new JSONObject();
        JSONObject subCondition = new JSONObject();
        subCondition.put(CommonConstant.IBMS_SCENE_CODE, params.get(CommonConstant.IBMS_SCENE_CODE));
        subCondition.put(CommonConstant.IBMS_CLASS_CODE, params.get(CommonConstant.IBMS_CLASS_CODE));
        condition.put(CommonConstant.CRITERIA, subCondition);
        dmpInParam.setCondition(condition);
        DmpResult<JSONArray> jsonArrayDmpResult = dmpFeignClient.listObjectDataFeign(dmpInParam);

        JSONArray sourceArray = jsonArrayDmpResult.getData();
        JSONArray resultArray = new JSONArray();

        if (sourceArray != null) {
            for (int i = 0; i < sourceArray.size(); i++) {
                JSONObject src = sourceArray.getJSONObject(i);
                JSONObject target = new JSONObject();
                //只保留指定字段
                target.put(CommonConstant.ID, src.get(CommonConstant.ID));
                target.put(CommonConstant.LOCAL_ID, src.get(CommonConstant.LOCAL_ID));
                target.put(CommonConstant.LOCAL_NAME, src.get(CommonConstant.LOCAL_NAME));
                target.put(CommonConstant.IBMS_CLASS_CODE, src.get(CommonConstant.IBMS_CLASS_CODE));
                target.put(CommonConstant.IBMS_SCENE_CODE, src.get(CommonConstant.IBMS_SCENE_CODE));
                target.put(CommonConstant.CLASS_CODE, src.get(CommonConstant.CLASS_CODE));
                target.put(CommonConstant.PROJECT_ID, src.get(CommonConstant.PROJECT_ID));
                resultArray.add(target);
            }
        }
        return resultArray;
    }

    /**
     * 查询点位列表
     *
     * @param params
     * @return
     */
    public Object queryPointList(Map<String, String> params) {
        DmpInParam dmpInParam = new DmpInParam();
        dmpInParam.setProjectId(params.get(CommonConstant.PROJECT_ID));
        JSONObject condition = new JSONObject();
        condition.put(CommonConstant.IBMS_SCENE_CODE, params.get(CommonConstant.IBMS_SCENE_CODE));
        condition.put(CommonConstant.IBMS_CLASS_CODE, params.get(CommonConstant.IBMS_CLASS_CODE));
        dmpInParam.setCondition(condition);

        DmpResult<JSONArray> jsonArrayDmpResult = this.dmpFeignClient.listPointDefinerFeign(dmpInParam);

        JSONArray sourceArray = jsonArrayDmpResult.getData();
        JSONArray resultArray = new JSONArray();

        if (sourceArray != null) {
            for (int i = 0; i < sourceArray.size(); i++) {
                JSONObject src = sourceArray.getJSONObject(i);
                JSONObject target = new JSONObject();
                //只保留指定字段
                target.put(CommonConstant.ID, src.get(CommonConstant.ID));
                target.put("code", src.get("code"));
                target.put(CommonConstant.NAME_STR, src.get(CommonConstant.NAME_STR));
                target.put(CommonConstant.CLASS_CODE, src.get(CommonConstant.CLASS_CODE));
                target.put(CommonConstant.PROJECT_ID, src.get(CommonConstant.PROJECT_ID));
                target.put("dataSource", src.get("dataSource"));
                target.put("dataType", src.get("dataType"));
                resultArray.add(target);
            }
        }
        return resultArray;
    }
}
