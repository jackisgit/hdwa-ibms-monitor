package com.redxun.monitor.core.service;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.nacos.api.config.annotation.NacosValue;
import com.redxun.api.feign.OrgPosClient;
import com.redxun.api.feign.SpaceClient;
import com.redxun.common.base.db.BaseDao;
import com.redxun.common.base.db.BaseService;
import com.redxun.common.base.entity.JsonResult;
import com.redxun.common.dto.SysMenuDto;
import com.redxun.common.service.impl.SuperServiceImpl;
import com.redxun.core.entity.ConfigSysModuleDto;
import com.redxun.core.util.beanUtil.ListConverterUtils;
import com.redxun.feign.org.UserClient;
import com.redxun.monitor.core.dto.MenuDto;
import com.redxun.monitor.core.vo.UserInfoVO;
import com.redxun.monitor.feign.SystemDiagramClient;
import com.redxun.monitor.core.entity.UserRole;
import com.redxun.monitor.core.mapper.UserRoleMapper;
import com.redxun.monitor.core.vo.ProjectInfoVO;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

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

    @Autowired
    private UserClient userClient;
    @NacosValue(value = "${wzt.getLoginUserAndMenu.url}", autoRefreshed = true)
    private String getLoginUserAndMenuUrl;

    @NacosValue(value = "${wzt.huiyun.appId}", autoRefreshed = true)
    private String wztHuiyunAppId;


    @Override
    public BaseDao<UserRole> getRepository() {
        return userRoleMapper;
    }

    public List<ProjectInfoVO> getProjectByUserId(String userId) {
        List<ProjectInfoVO> list = userRoleMapper.getProjectByUserId(userId);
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

    public JsonResult getUserInfoByToken(String authorization) throws IOException {
        JsonResult jsonResult = new JsonResult();
        OkHttpClient client = new OkHttpClient().newBuilder()
                .build();
        Request request = new Request.Builder()
                .url(getLoginUserAndMenuUrl)
                .get()
                .addHeader("Content-Type", "application/json")
                .addHeader("Authorization", authorization)
                .build();
        Response response = client.newCall(request).execute();
        if (response.isSuccessful()) {
            Map result = new HashMap<>();
            JSONObject userData = JSON.parseObject(response.body().string()).getJSONObject("data").getJSONObject("user");
            UserInfoVO userInfoVo = JSONObject.parseObject(userData.toJSONString(), UserInfoVO.class);
            result.put("user", userInfoVo);

            List<SysMenuDto> menuDtoList = userClient.getMenusByAppId(wztHuiyunAppId);
            if (menuDtoList.size() > 0) {
                List<SysMenuDto> sysMenuList = buildTreeUseStream(menuDtoList, "0").get(0).getChildren();
                result.put("menuList", changToMenuDto(sysMenuList));
            }
            //根据用户id查询对应的广场
//            List<ProjectInfoVO> projectList = this.getProjectByUserId(userInfoVo.getUserId());
//            result.put("projectList", projectList);
            jsonResult.setData(result);
        }


        return jsonResult;
    }


    public static List<SysMenuDto> buildTreeUseStream(List<SysMenuDto> treeList, String id) {
        List<SysMenuDto> list = treeList.stream()
                //过滤父节点与传递的id相同的TreeNode对象
                .filter(treeNode -> treeNode.getParentId().equals(id))
                .map(treeNode -> {
                    //递归设置孩子节点
                    treeNode.setChildren(buildTreeUseStream(treeList, treeNode.getId()));
                    return treeNode;
                })
                .collect(Collectors.toList());
        return list;
    }


    public static List<MenuDto> changToMenuDto(List<SysMenuDto> sysMenuList) {
        List<MenuDto> newMenuList = new ListConverterUtils(MenuDto.class).converterList(sysMenuList);

        List<MenuDto> list = newMenuList.stream().map(treeNode -> {
            if (treeNode.getChildren().size() > 0) {
                treeNode.setIsControl(1);
            }
            return treeNode;
        }).collect(Collectors.toList());
        return list;
    }
}
