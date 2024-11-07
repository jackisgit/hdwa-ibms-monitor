package com.redxun.monitor.core.service;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.redxun.common.base.db.BaseDao;
import com.redxun.common.base.db.BaseService;
import com.redxun.common.base.entity.JsonResult;
import com.redxun.common.dto.SysMenuDto;
import com.redxun.common.service.impl.SuperServiceImpl;
import com.redxun.core.util.beanUtil.ListConverterUtils;
import com.redxun.feign.org.UserClient;
import com.redxun.monitor.core.dto.MenuDto;
import com.redxun.monitor.core.entity.UserRole;
import com.redxun.monitor.core.mapper.UserRoleMapper;
import com.redxun.monitor.core.vo.ProjectInfoVO;
import com.redxun.monitor.core.vo.UserInfoVO;
import com.redxun.monitor.feign.SystemDiagramClient;
import lombok.extern.slf4j.Slf4j;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * [w_user_role]业务服务类
 */
@Service
@Slf4j
@RefreshScope
public class UserRoleServiceImpl extends SuperServiceImpl<UserRoleMapper, UserRole> implements BaseService<UserRole> {
    @Autowired
    private SystemDiagramClient systemDiagramClient;
    @Resource
    private UserRoleMapper userRoleMapper;
    @Autowired
    private UserClient userClient;
    @Autowired
    StringRedisTemplate redisTemplate;
    @Value("${wzt.getLoginUserAndMenu.url}")
    private String getLoginUserAndMenuUrl;
    @Value("${wzt.huiyun.appId}")
    private String wztHuiyunAppId;


    @Override
    public BaseDao<UserRole> getRepository() {
        return userRoleMapper;
    }

    /**
     * 根据用户id查询对应的广场
     *
     * @param userId
     * @param tenantId
     * @return
     */
    public List<ProjectInfoVO> getProjectByUserId(String userId, String tenantId) {
        //List<ProjectInfoVO> list = userRoleMapper.getProjectByUserId();
        List<ProjectInfoVO> list = new ArrayList<>();
        JsonResult jsonResult = systemDiagramClient.getProjectsByUserId(userId, tenantId);
        if (jsonResult.isSuccess()) {
            JSONArray pointArray = JSONArray.parseArray(JSON.toJSONString(jsonResult.getData()));
            //添加广场信息
            for (Object o : pointArray) {
                ProjectInfoVO projectInfoVO = new ProjectInfoVO();
                JSONObject jsonObject = (JSONObject) o;
                JSONObject infos = jsonObject.getJSONObject("infos");
                projectInfoVO.setProjectId(jsonObject.getString("jdProjectId"));
                projectInfoVO.setProjectName(jsonObject.getString("name"));
                projectInfoVO.setLatitude(infos.getDouble("latitude"));
                projectInfoVO.setLongitude(infos.getDouble("longitude"));
                list.add(projectInfoVO);
            }
        }
        return list;
    }

    /**
     * 根据token获取用户信息
     *
     * @param authorization
     * @return
     * @throws IOException
     */
    public JsonResult getUserInfoByToken(String authorization) throws IOException {
        JsonResult jsonResult = new JsonResult();
        Response response = null;
        try {
            OkHttpClient client = new OkHttpClient().newBuilder()
                    .readTimeout(30, TimeUnit.SECONDS)
                    .build();
            Request request = new Request.Builder()
                    .url(getLoginUserAndMenuUrl)
                    .get()
                    .addHeader("Content-Type", "application/json")
                    .addHeader("Authorization", authorization)
                    .build();
            response = client.newCall(request).execute();
        } catch (Exception e) {
            log.error("验证用户token:{},出现异常:{}", authorization, e.getMessage(), e);
        }

        if (response == null) {
            log.error("验证用户token:{}失败，返回数据为null", authorization);
            return jsonResult;
        }

        if (response.isSuccessful()) {
            try {
                Map<String, Object> result = new HashMap<>(16);
                JSONObject userData = JSON.parseObject(response.body().string()).getJSONObject("data").getJSONObject("user");
                UserInfoVO userInfoVo = JSONObject.parseObject(userData.toJSONString(), UserInfoVO.class);
                result.put("user", userInfoVo);

                List<SysMenuDto> menuDtoList = userClient.getMenusByAppId(wztHuiyunAppId);
                if (menuDtoList.size() > 0) {
                    log.info("获取中台菜单列表 getMenusByAppId，用户id:{},用户token：{},菜单列表：{}", userInfoVo.getAccount(), authorization, menuDtoList.size());
                    //配置过滤菜单，如果广场没有某个子系统，可以在redis配置过滤
                    String menuKeys = redisTemplate.opsForValue().get("MENU_KEYS");
                    List<SysMenuDto> sysMenuList = buildTreeUseStream(menuDtoList, "0").get(0).getChildren();
                    result.put("menuList", changToMenuDto(sysMenuList, menuKeys));
                }
                //根据用户id查询对应的广场
                List<ProjectInfoVO> projectList = this.getProjectByUserId(userInfoVo.getUserId(), userInfoVo.getTenantId());
                log.info("获取项目列表 ，用户id:{},projectList：{}", userInfoVo.getUserId(), JSONObject.toJSONString(projectList));
                result.put("projectList", projectList);
                jsonResult.setData(result);
            } catch (Exception e) {
                log.error("查询用户权限出现异常：{}", e.getMessage(), e);
            }
        } else {
            log.error("验证用户token:{},失败，返回数据:{}", authorization, response.body().string());
        }
        return jsonResult;
    }


    /**
     * @param authorization
     * @param projectId
     * @Description:按广场id返回菜单列表
     * @author cgd
     * @date 2024/1/9 6:43 PM
     */
    public JsonResult getMenuList(String authorization, String projectId) {
        JsonResult jsonResult = new JsonResult();
        List<SysMenuDto> menuDtoList = userClient.getMenusByAppId(wztHuiyunAppId);
        if (menuDtoList.size() > 0) {
            log.info("获取中台菜单列表 getMenusByAppId，用户token：{},菜单列表：{}", authorization, menuDtoList.size());
            //配置过滤菜单，如果广场没有某个子系统，可以在redis配置过滤
            String menuKeys = redisTemplate.opsForValue().get("MENU_KEYS:" + projectId);
            List<SysMenuDto> sysMenuList = buildTreeUseStream(menuDtoList, "0").get(0).getChildren();
            jsonResult.setData(changToMenuDto(sysMenuList, menuKeys));
        }
        return jsonResult;
    }


    public static List<SysMenuDto> buildTreeUseStream(List<SysMenuDto> treeList, String id) {
        return treeList.stream()
                //过滤父节点与传递的id相同的TreeNode对象
                .filter(treeNode -> treeNode.getParentId().equals(id))
                .peek(treeNode -> {
                    //递归设置孩子节点
                    treeNode.setChildren(buildTreeUseStream(treeList, treeNode.getId()));
                })
                .collect(Collectors.toList());
    }


    public static List<MenuDto> changToMenuDto(List<SysMenuDto> sysMenuList, String muenKeys) {
        List<MenuDto> newMenuList = new ListConverterUtils(MenuDto.class).converterList(sysMenuList);
        List<MenuDto> list;
        if (muenKeys != null) {
            list = newMenuList.stream()
                    .filter(treeNode -> !muenKeys.contains(treeNode.getMenuKey()))
                    .peek(treeNode -> {
                        if (treeNode.getChildren().size() > 0) {
                            treeNode.setIsControl(1);
                        }
                    }).collect(Collectors.toList());
        } else {
            list = newMenuList.stream()
                    .peek(treeNode -> {
                        if (treeNode.getChildren().size() > 0) {
                            treeNode.setIsControl(1);
                        }
                    }).collect(Collectors.toList());
        }
        return list;
    }


}
