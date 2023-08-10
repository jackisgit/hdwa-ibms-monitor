package com.redxun.monitor.core.service;

import com.redxun.common.base.db.BaseDao;
import com.redxun.common.base.db.BaseService;
import com.redxun.common.base.entity.JsonPage;
import com.redxun.common.base.entity.JsonPageResult;
import com.redxun.common.base.entity.JsonResult;
import com.redxun.common.base.entity.QueryData;
import com.redxun.common.service.impl.SuperServiceImpl;
import com.redxun.monitor.feign.SystemDiagramClient;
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
        return  null;
    }

    public JsonResult<StaticFileModel> querySubsystemUrl(String projectId) {
        if (StringUtils.isEmpty(projectId)) {
            return  JsonResult.Fail( "项目id不可为空!");
        }
        return systemDiagramClient.querySubsystemUrl(projectId);
    }
}
