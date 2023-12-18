package com.redxun.monitor.job;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUnit;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONArray;
import lombok.val;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.concurrent.TimeUnit;

/**
 * <p>
 * 数据推送信科工具类
 * </p>
 *
 * @author chenxin
 * @since 2023/2/14
 */
@Component
public class PushXinkeUtils {

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    public static final String DUTY_RECORD_KEY  = "DUTY_RECORD_KEY:DUTYREC_uniqueNo_";

    public static final String DUTY_RECORD_LASTPUSHTIME  = "DUTY_RECORD_LASTPUSHTIME:DUTYREC_uniqueNo_lastPushTime";

    /**
     * @description 操作批次号
     * @author LianYanFei
     * @date 2023/2/9
     */
    public Integer getBatchNo(String prefix, String projectId) {
        if (StrUtil.isBlank(projectId)) {
            return null;
        }
        String batchNoKey = prefix.concat(projectId);
        String count = stringRedisTemplate.opsForValue().get(batchNoKey);
        if (Objects.isNull(count)) {
            count = "1";
            stringRedisTemplate.opsForValue().set(batchNoKey, "1", 24, TimeUnit.HOURS);
        } else {
            Long increment = stringRedisTemplate.opsForValue().increment(batchNoKey, 1);
            stringRedisTemplate.opsForValue().set(batchNoKey, String.valueOf(increment));
        }
        Date nowTime = new Date();
        Integer day = 1;
        String day1Key = batchNoKey.concat("_day1");
        String result = stringRedisTemplate.opsForValue().get(day1Key);
        if (StringUtils.isEmpty(result)) {
            stringRedisTemplate.opsForValue().set(day1Key, DateUtil.format(nowTime, "yyyy-MM-dd"));
        } else {
            DateTime dateTime = DateUtil.parse(DateUtil.format(nowTime, "yyyy-MM-dd"), "yyyy-MM-dd");
            long between = DateUtil.between(DateUtil.parse(result, "yyyy-MM-dd"), dateTime, DateUnit.DAY);
            day = Integer.valueOf(String.valueOf(between)) + 1;
        }
        Integer batchNo = 0;
        Integer integer = Integer.valueOf(count);
        switch (count) {
            case "1":
                batchNo = (day - 1) * 4;
                break;
            default:
                batchNo = (day - 1) * 4 + integer - 1;
                break;
        }
        return batchNo;
    }

    public Map<String, String> getSystemCodeMap() {
        Map<String, String> map = new HashMap<>();
        String jsonArrayStr = stringRedisTemplate.opsForValue().get("DEVICE_POINT_RELATION");
        final val jsonArray = JSONArray.parseArray(jsonArrayStr);
        if (CollectionUtil.isNotEmpty(jsonArray)) {
           for (int i = 0; i < jsonArray.size(); i++) {
               final val o = (Map<String, Object>)jsonArray.get(i);
                String key = StrUtil.toString(o.get("deviceTypeCode"));
                String val = StrUtil.toString(o.get("subsystemCode"));
                map.put(key, val);
           }
        }
        return map;
    }

}