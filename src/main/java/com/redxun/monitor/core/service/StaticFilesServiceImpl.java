package com.redxun.monitor.core.service;

import com.alibaba.fastjson.JSONObject;
import com.redxun.common.base.db.BaseDao;
import com.redxun.common.base.db.BaseService;
import com.redxun.common.base.entity.JsonPage;
import com.redxun.common.base.entity.JsonPageResult;
import com.redxun.common.base.entity.JsonResult;
import com.redxun.common.base.entity.QueryData;
import com.redxun.common.service.impl.SuperServiceImpl;
import com.redxun.monitor.core.client.SystemDiagramClient;
import com.redxun.monitor.core.entity.StaticFiles;
import com.redxun.monitor.core.mapper.StaticFilesMapper;
import com.redxun.monitor.core.model.StaticFileModel;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
* [系统图维护]业务服务类
*/
@Service
public class StaticFilesServiceImpl extends SuperServiceImpl<StaticFilesMapper, StaticFiles> implements BaseService<StaticFiles> {

    @Resource
    private StaticFilesMapper staticFilesMapper;

    @Autowired
    SystemDiagramClient systemDiagramClient;

    @Override
    public BaseDao<StaticFiles> getRepository() {
        return staticFilesMapper;
    }

    public JsonResult<StaticFileModel> queryStaticFile(String projectId, String systemType, String subSystemName) {
        //如果项目id为空则直接跳出
        if (StringUtils.isEmpty(projectId)) {
            return  JsonResult.Fail( "项目id不可为空!");
        }
        //系统图
        //背景图
        //mock数据
        List<StaticFileModel> staticFileModelList = new ArrayList<>();
        StaticFileModel staticFileModel = new StaticFileModel();
        staticFileModel.setAliasName("子系统嵌套配置");
        staticFileModel.setEncryptionParams("eyJWSVRFX0dMT0JfU1lTVEVNX1VSTCI6Imh0dHA6Ly8xMC4xLjEwNi4xNjY6NzA4MSIsIlZJVEVfR0xPQl9JRlJBTUVfVVJMIjoiaHR0cDovLzEwLjEuMTA2LjE2Njo3MDgyIiwiVklURV9HTE9CX1BBU1NFTkdFUl9VUkwiOiJodHRwczovLzEwLjEuMTA2LjE2Ny8jL2xvZ2luP25ld1dpbmRvdyIsIlZJVEVfR0xPQl9BTlRCVVJHTEFSX1VSTCI6Imh0dHBzOi8vMTAuMS4xMDYuMTY3LyMvbG9naW4iLCJWSVRFX0dMT0JfRE9PUl9VUkwiOiJodHRwOi8vMTAuMS4yMTkuMTQ6NTkwMS92bmMuaHRtbCIsIlZJVEVfR0xPQl9QQVJLSU5HX1VSTCI6Imh0dHA6Ly8xMTQuMTE1LjE2Ny4yMTQ6NTkwMS92bmMuaHRtbCIsIlZJVEVfR0xPQl9FTVNfVVJMIjoiaHR0cDovLzEwLjEuMTA2LjIxOjg5OTkvc2lnbmluP25ld1dpbmRvdyIsIlZJVEVfR0xPQl9FTVNfT1ZFUlZJRVdfVVJMIjoiaHR0cDovLzEwLjEuMTA2LjIxOjg4ODgvRU1TX1dlYlNlcnZpY2VfUmVzdC9jbG91ZC9DbG91ZFBhZ2UuaHRtbCIsIlZJVEVfR0xPQl9FTEVWQVRPUl9VUkwiOiJodHRwOi8vMTkyLjE2OC4wLjM6OTAwMC92bmMuaHRtbCIsIlZJVEVfR0xPQl9FTEVWQVRPUl9WRVJUSUNBTF9VUkwiOiJodHRwOi8vMTkyLjE2OC4wLjM6OTAwMC92bmMuaHRtbCJ9");
        staticFileModel.setId("bbce05b986774a80945d3d8250fed095");
        staticFileModel.setImagePath("http://zhxf.wanda.cn/middle-platform/img/group1/M00/00/22/CscLFmQnkZSAHm-uAAlNyts_i3Q964.jpg");
        staticFileModel.setProjectId("Pj1101050001");
        staticFileModel.setSort(0);
        staticFileModelList.add(staticFileModel);
        return  JsonResult.Success().setData(staticFileModelList);
    }

    public JsonResult<StaticFileModel> querySubsystemUrl(String projectId) {
        //如果项目id为空则直接跳出
        if (StringUtils.isEmpty(projectId)) {
            return  JsonResult.Fail( "项目id不可为空!");
        }
        QueryData queryData = new QueryData();
        Map<String, String> params = new HashMap<>();
        params.put("projectId",projectId);
        queryData.setParams(params);
        queryData.setPageNo(1);
        queryData.setPageNo(1000);
        JsonPageResult jsonObject = systemDiagramClient.getQueryData(queryData);
        JsonPage result = jsonObject.getResult();
        return  JsonResult.Success().setData(result);
    }
}
