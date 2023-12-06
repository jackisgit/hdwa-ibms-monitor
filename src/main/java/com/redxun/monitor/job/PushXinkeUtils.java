package com.redxun.monitor.job;

import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUnit;
import cn.hutool.core.date.DateUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.lang.StringUtils;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;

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

    @Resource
    private RedisTemplate<String, Object> redisTemplate;

    private Map<String, Function<String, String>> functionPointCodeMap = new HashMap<>();

    /**
     * @description 操作批次号
     * @author LianYanFei
     * @date 2023/2/9
     */
    public Integer getBatchNo(String prefix, String projectId) {
        String batchNoKey = prefix.concat(projectId);
        Integer count = (Integer) redisTemplate.opsForValue().get(batchNoKey);
        if (Objects.isNull(count)) {
            count = 1;
            redisTemplate.opsForValue().set(batchNoKey, 1, 24, TimeUnit.HOURS);
        } else {
            Long increment = redisTemplate.opsForValue().increment(batchNoKey, 1);
            count = Integer.valueOf(String.valueOf(increment));
            redisTemplate.opsForValue().set(batchNoKey, increment);
        }
        Date nowTime = new Date();
        Integer day = 1;
        String day1Key = batchNoKey.concat("_day1");
        String result = (String) redisTemplate.opsForValue().get(day1Key);
        if (StringUtils.isEmpty(result)) {
            redisTemplate.opsForValue().set(day1Key, DateUtil.format(nowTime, "yyyy-MM-dd"));
        } else {
            DateTime dateTime = DateUtil.parse(DateUtil.format(nowTime, "yyyy-MM-dd"), "yyyy-MM-dd");
            long between = DateUtil.between(DateUtil.parse(result, "yyyy-MM-dd"), dateTime, DateUnit.DAY);
            day = Integer.valueOf(String.valueOf(between)) + 1;
        }
        Integer batchNo = 0;
        switch (count) {
            case 1:
                batchNo = (day - 1) * 4;
                break;
            default:
                batchNo = (day - 1) * 4 + count - 1;
                break;
        }
        return batchNo;
    }

    /**
     * 获取设定点位
     *
     * @param pointActionArray
     * @return
     */
    public JSONObject getPoint(String equipCode, JSONArray pointActionArray) {
        JSONObject result = new JSONObject();
        pointActionArray.forEach(pointAction -> {
            JSONObject jsonObject = JSONObject.parseObject(pointAction.toString());
            Object value = jsonObject.get("value");
            if (value != null) {
                Function<String, String> function = functionPointCodeMap.get(equipCode);
                if (function != null) {
                    String dbCode = jsonObject.getString("code");
                    String dictCode = function.apply(dbCode);
                    if (StringUtils.isNotBlank(dictCode)) {
                        switch (dbCode) {
                            // seasonChangeSet: 0.冬季 1.夏季,  AHU_SeasonChangeSet: 1.夏季 2.换热季 3.冬季
                            case "seasonChangeSet":
                                result.put(dictCode, Objects.equals(value, "0") ? "3.冬季" : (Objects.equals(value, "1") ? "1.夏季" : "2.换热季"));
                                break;
                            case "equipSwitchSet":
                                result.put(dictCode, value + "." + (Objects.equals(value, "1") ? "启动" : "停止"));
                                break;
                            default:
                                result.put(dictCode, value);
                                break;
                        }
                    }
                }
            }
        });
        return result;
    }

}