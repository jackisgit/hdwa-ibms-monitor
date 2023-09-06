
package com.redxun.monitor.core.service;

import com.redxun.api.feign.OrgPosClient;
import com.redxun.api.feign.SpaceClient;
import com.redxun.common.base.db.BaseDao;
import com.redxun.common.base.db.BaseService;
import com.redxun.common.base.entity.JsonPageResult;
import com.redxun.common.base.entity.JsonResult;
import com.redxun.common.base.entity.QueryData;
import com.redxun.common.service.impl.SuperServiceImpl;
import com.redxun.monitor.feign.SystemDiagramClient;
import com.redxun.monitor.core.entity.UserRole;
import com.redxun.monitor.core.mapper.UserRoleMapper;
import com.redxun.monitor.core.vo.ProjectInfoVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestBody;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
* [w_user_role]业务服务类
*/
@Service
public class UserRoleServiceImpl extends SuperServiceImpl<UserRoleMapper, UserRole> implements BaseService<UserRole> {

    @Autowired
    private SystemDiagramClient systemDiagramClient;

    @Resource
    private UserRoleMapper userRoleMapper;

    @Autowired
    private SpaceClient spaceClient;

    @Autowired
    private OrgPosClient orgPosClient;

    @Override
    public BaseDao<UserRole> getRepository() {
        return userRoleMapper;
    }

    public List<ProjectInfoVo> getProjectByUserId(String userId) {
        List<ProjectInfoVo> list = userRoleMapper.getProjectByUserId(userId);
        //TODO 请求中台接口，根据项目id获取项目详情
//        List<String> ids = new ArrayList<>();
//        list.forEach(projectInfoVo -> ids.add(projectInfoVo.getProjectId()));
//        Map<String, String> params = new HashMap<>();
//        params.put("JdProjectId",ids.toString());
//        JsonResult jsonResult = spaceClient.getProjectList(params);
//        System.out.println(jsonResult);
//        QueryData queryData = new QueryData();
//        Map params = new HashMap<>();
//        params.put("projectId","Pj2102110210");
//        queryData.setParams(params);
//        JsonPageResult s = systemDiagramClient.getQueryData(queryData);
//        System.out.println(s);
        return list;
    }
}
