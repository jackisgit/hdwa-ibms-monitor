package com.redxun.monitor.core.service;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSONObject;
import com.redxun.api.feign.SpaceClient;
import com.redxun.api.feign.WeatherClient;
import com.redxun.api.model.param.WeatherInterfaceDTO;
import com.redxun.common.base.db.BaseDao;
import com.redxun.common.base.db.BaseService;
import com.redxun.common.base.entity.JsonResult;
import com.redxun.common.service.impl.SuperServiceImpl;
import com.redxun.monitor.core.entity.XjwbwotDat;
import com.redxun.monitor.feign.SystemDiagramClient;
import com.redxun.monitor.core.entity.StaticFiles;
import com.redxun.monitor.core.mapper.StaticFilesMapper;
import com.redxun.monitor.core.model.StaticFileModel;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;
import java.util.List;

/**
* [系统图维护]业务服务类
*/
@Service
public class StaticFilesServiceImpl extends SuperServiceImpl<StaticFilesMapper, StaticFiles> implements BaseService<StaticFiles> {

    @Resource
    private StaticFilesMapper staticFilesMapper;

    @Autowired
    SystemDiagramClient systemDiagramClient;

    @Autowired
    SpaceClient spaceClient;

    @Autowired
    WeatherClient weatherClient;

    @Override
    public BaseDao<StaticFiles> getRepository() {
        return staticFilesMapper;
    }

    public JsonResult<StaticFileModel> queryStaticFile(String projectId, String systemType, String subSystemName) {
        return  null;
    }

    /***
     * 调用项目构建接口查询子系统嵌套地址
     * @param projectId
     * @return
     */
    public JsonResult<StaticFileModel> querySubsystemUrl(String projectId) {
        if (StringUtils.isEmpty(projectId)) {
            return  JsonResult.Fail( "项目id不可为空!");
        }
        return systemDiagramClient.querySubsystemUrl(projectId);
    }

    public JsonResult queryProjectInfo(List<String> projectId) {
        if (CollectionUtil.isEmpty(projectId)) {
            return  JsonResult.Fail("项目id不可为空!");
        }
        return spaceClient.getObjectByJdProjectIdList(projectId);
    }


    public JsonResult queryEngineInfo(String projectId) {
        if (StringUtils.isEmpty(projectId)) {
            return  JsonResult.Fail("项目id不可为空!");
        }
        List<XjwbwotDat> lists = staticFilesMapper.queryEngineInfo(projectId);
        if (null != lists && lists.size() > 0) {
            String examAttendStr = JSONUtil.toJsonStr(lists.get(0));
            JSONObject jsonObject = JSONObject.parseObject(examAttendStr);
            return JsonResult.Success().setData(jsonObject);
        } else {
            return JsonResult.Fail("查询失败");
        }
    }

    public JsonResult queryWeather(WeatherInterfaceDTO param) {
        if (StringUtils.isEmpty(param.getProjectId())) {
            return JsonResult.Fail("项目id不可为空!");
        }
        return weatherClient.getWeatherInfoByCode(param);
    }
}
