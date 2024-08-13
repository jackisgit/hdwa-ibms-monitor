package com.redxun.monitor.util;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.redxun.api.feign.UserClient;
import com.redxun.common.base.entity.JsonResult;
import com.redxun.monitor.core.entity.UserInfo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * @author szj
 * @createTime 2023/9/8
 * @description 获取人员信息工具类
 */

@Component
@Slf4j
public class UserInfoUtil {

    @Autowired
    UserClient userClient;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    /**
     * 根据人员id获取人员信息
     *
     * @param userId
     * @return
     */
    public UserInfo getUserInfoByUserId(String userId) {
        if (StrUtil.isBlank(userId) || userId.contains("system")) {
            return null;
        }
        JsonResult userInfo = (JsonResult) redisTemplate.opsForValue().get(userId);
        if (userInfo == null) {
            userInfo = userClient.getUserByUserNo(Collections.singletonList(userId));
            log.info("查询的人员信息为{}", userInfo);
            if (!userInfo.getSuccess()) {
                log.info("查询人员信息异常【{}】", userInfo.getMessage());
                return null;
            }
            redisTemplate.opsForValue().set(userId, userInfo, 1, TimeUnit.HOURS);
        }
        List<Object> userList = (List<Object>) userInfo.getData();
        if (CollectionUtil.isNotEmpty(userList)) {
            return JSON.parseObject(JSONObject.toJSONString(userList.get(0), true), UserInfo.class);
        }
        return null;
    }
}
