package com.redxun.monitor.core.service;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.reflect.TypeToken;
import com.google.gson.Gson;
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
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.io.IOException;
import java.lang.reflect.Type;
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
    @Value("${user.cache}")
    private Integer userCache;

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
    public JsonResult getUserInfoByToken(String authorization) {
        JsonResult jsonResult = new JsonResult();
        UserInfoVO userInfoVo = getUserInfo(authorization);
        if (userInfoVo == null) {
            jsonResult.setMessage("用户信息获取失败");
            jsonResult.setCode(500);
            return jsonResult;
        }
        Map<String, Object> result = new HashMap<>(16);
        result.put("user", userInfoVo);
        List<MenuDto> userMenuList = getMenuList(userInfoVo, authorization);
        result.put("menuList", userMenuList);
        List<ProjectInfoVO> projectList = getProjectList(userInfoVo, authorization);
        result.put("projectList", projectList);
        jsonResult.setData(result);
        return jsonResult;
    }

    /**
     * 验证token获取用户信息
     *
     * @param authorization
     * @return
     */
    public UserInfoVO getUserInfo(String authorization) {
        //查询中台数据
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
            Response response = client.newCall(request).execute();
            if (!response.isSuccessful()) {
                log.error("验证用户token:{}，失败，返回数据：{}", authorization, response.body().string());
                return getUserRedis(authorization);
            }
            JSONObject userData = JSON.parseObject(response.body().string()).getJSONObject("data").getJSONObject("user");
            log.warn("验证用户token：{}，返回数据：{}", authorization, userData.toJSONString());
            try {
                //写入缓存
                redisTemplate.opsForValue().set("jd-token-" + authorization, userData.toJSONString(), userCache, TimeUnit.HOURS);
            } catch (Exception e) {
                log.error("token写入缓存失败", e);
            }
            return JSONObject.parseObject(userData.toJSONString(), UserInfoVO.class);
        } catch (Exception e) {
            log.error("验证用户token:{}，出现异常：{}", authorization, e);
        }
        return getUserRedis(authorization);
    }

    /**
     * 从缓存中获取用户信息
     *
     * @param authorization
     * @return
     */
    public UserInfoVO getUserRedis(String authorization) {
        try {
            String data = redisTemplate.opsForValue().get("jd-token-" + authorization);
            log.warn("验证用户token:{}，失败，从缓存中读取数据:{}", authorization, data);
            if (StringUtils.isNotBlank(data)) {
                return JSONObject.parseObject(data, UserInfoVO.class);
            }
        } catch (Exception e) {
            log.error("读取token缓存数据失败", e);
        }
        return null;
    }

    /**
     * 获取用户权限菜单数据
     *
     * @param userInfoVo
     * @param authorization
     * @return
     */
    public List<MenuDto> getMenuList(UserInfoVO userInfoVo, String authorization) {
        try {
            List<SysMenuDto> menuDtoList = userClient.getMenusByAppId(wztHuiyunAppId);
            log.warn("获取中台菜单列表-用户id:{},用户token：{},菜单列表：{}", userInfoVo.getAccount(), authorization, menuDtoList.size());
            if (menuDtoList.size() > 0) {
                //配置过滤菜单，如果广场没有某个子系统，可以在redis配置过滤
                String menuKeys = redisTemplate.opsForValue().get("MENU_KEYS");
                List<SysMenuDto> sysMenuList = buildTreeUseStream(menuDtoList, "0").get(0).getChildren();
                List<MenuDto> list = changToMenuDto(sysMenuList, menuKeys);
                try {
                    //写入缓存
                    redisTemplate.opsForValue().set("jd-menu-" + authorization, JSONArray.toJSONString(list), userCache, TimeUnit.HOURS);
                } catch (Exception e) {
                    log.error("用户权限菜单写入缓存失败", e);
                }
                return list;
            }
        } catch (Exception e) {
            log.error("获取中台菜单列表出现异常-用户id：{}，用户token：{}，", userInfoVo.getAccount(), authorization, e);
            //查询redis数据
            try {
                String data = redisTemplate.opsForValue().get("jd-menu-" + authorization);
                log.warn("获取中台菜单列表出现异常-缓存中读取数据-用户id:{},用户token：{},菜单列表：{}", userInfoVo.getAccount(), authorization, data);
                if (StringUtils.isNotBlank(data)) {
                    Gson gson = new Gson();
                    Type listType = new TypeToken<List<MenuDto>>() {
                    }.getType();
                    return gson.fromJson(data, listType);
                }
            } catch (Exception e1) {
                log.error("读取menu缓存数据失败", e1);
            }
        }
        return null;
    }

    /**
     * 读取用户拥有的项目权限列表
     *
     * @param userInfoVo
     * @param authorization
     * @return
     */
    public List<ProjectInfoVO> getProjectList(UserInfoVO userInfoVo, String authorization) {
        try {
            List<ProjectInfoVO> projectList = this.getProjectByUserId(userInfoVo.getUserId(), userInfoVo.getTenantId());
            //过滤重复的项目id
            projectList = projectList.stream().distinct().collect(Collectors.toList());
            log.warn("获取项目列表,用户id：{},projectList：{}", userInfoVo.getUserId(), JSONObject.toJSONString(projectList));
            try {
                //写入缓存
                redisTemplate.opsForValue().set("jd-projectList-" + authorization, JSONArray.toJSONString(projectList), userCache, TimeUnit.HOURS);
            } catch (Exception e) {
                log.error("用户项目列表写入缓存失败", e);
            }
            return projectList;
        } catch (Exception e) {
            log.error("查询用户项目列表出现异常，用户id：{}", userInfoVo.getUserId(), e);
            //查询redis数据
            try {
                String data = redisTemplate.opsForValue().get("jd-projectList-" + authorization);
                log.warn("获取项目列表-缓存中读取数据,用户id：{}，projectList：{}", userInfoVo.getUserId(), data);
                if (StringUtils.isNotBlank(data)) {
                    Gson gson = new Gson();
                    Type listType = new TypeToken<List<ProjectInfoVO>>() {
                    }.getType();
                    return gson.fromJson(data, listType);
                }
            } catch (Exception e1) {
                log.error("读取用户项目列表缓存数据失败", e1);
            }
        }
        return null;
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
        try {
            List<SysMenuDto> menuDtoList = userClient.getMenusByAppId(wztHuiyunAppId);
            log.warn("获取中台菜单列表，用户token：{}，菜单列表：{}", authorization, menuDtoList.size());
            if (menuDtoList.size() > 0) {
                //配置过滤菜单，如果广场没有某个子系统，可以在redis配置过滤
                String menuKeys = redisTemplate.opsForValue().get("MENU_KEYS:" + projectId);
                List<SysMenuDto> sysMenuList = buildTreeUseStream(menuDtoList, "0").get(0).getChildren();
                List<MenuDto> list = changToMenuDto(sysMenuList, menuKeys);
                try {
                    //写入缓存
                    redisTemplate.opsForValue().set("jd-menu-project-" + authorization, JSONArray.toJSONString(list), userCache, TimeUnit.HOURS);
                } catch (Exception e) {
                    log.error("用户项目菜单写入缓存失败", e);
                }
                return jsonResult.setData(list);
            }
        } catch (Exception e) {
            log.error("获取项目菜单出现异常，用户token：{}，", authorization, e);
            //查询redis数据
            try {
                String data = redisTemplate.opsForValue().get("jd-menu-project-" + authorization);
                log.warn("获取项目菜单列表出现异常-缓存中读取数据，用户token：{},菜单列表：{}", authorization, data);
                if (StringUtils.isNotBlank(data)) {
                    Gson gson = new Gson();
                    Type listType = new TypeToken<List<MenuDto>>() {
                    }.getType();

                    return jsonResult.setData(gson.fromJson(data, listType));
                }
            } catch (Exception e1) {
                log.error("读取项目菜单缓存数据失败", e1);
            }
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
