package com.redxun.monitor.core.service;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.redxun.core.feign.ConfigFeignClient;
import lombok.extern.slf4j.Slf4j;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;

import java.nio.charset.StandardCharsets;
import java.util.Map;

/**
 * 对接信科客流统计数据
 *
 * @author abao
 * @since 2024/11/11
 */
@Slf4j
@Service
public class CustomerNumberServiceImpl {

    /**
     * 用户编号
     */
    private static final String APP_KEY = "HY1001";

    /**
     * 密钥
     */
    private static final String APP_SECRET = "cdfbd8f7b5c6f0dac0a1345b455e1d3e";

    /**
     * 单广场客流数据接口
     */
    private static final String ONE_DATA_URL = "https://cmp.baopukeji.cn/api/sysflow/plaza";


    /**
     * 用户编号
     */
    @Value("${customerNumber.appKey}")
    private String appKey;

    /**
     * 密钥
     */
    @Value("${customerNumber.appSecret}")
    private String appSecret;

    /**
     * 单广场客流数据接口
     */
    @Value("${customerNumber.oneDataUrl}")
    private String oneDataUrl;

    @Autowired
    private ConfigFeignClient configFeignClient;

    public static void main(String[] args) {
        String timestamp = String.valueOf(System.currentTimeMillis() / 1000);
        String sign = DigestUtils.md5DigestAsHex((APP_KEY + APP_SECRET + timestamp).getBytes(StandardCharsets.UTF_8));
        String plazaId = "1004726";
        log.warn("timestamp：{}，sign：{}", timestamp, sign);
        test(plazaId, sign, timestamp);
    }

    public static JSONObject test(String plazaId, String sign, String timestamp) {
        JSONObject resData = new JSONObject();
        OkHttpClient client = new OkHttpClient().newBuilder()
                .build();
        String url = ONE_DATA_URL + "?plazaId=" + plazaId + "&appKey=" + APP_KEY + "&sign=" + sign + "&timestamp=" + timestamp;
        log.warn("请求地址：{}", url);
        Request request = new Request.Builder()
                .url(url)
                .get()
                .build();
        try {
            Response response = client.newCall(request).execute();
            JSONObject res = JSON.parseObject(response.body().string());
            if (res.getInteger("code") == 0) {
                log.warn("获取客流数据成功：{}", res);
                resData = res.getJSONObject("data");
            } else {
                log.error("获取客流数据失败：{}", res);
            }
        } catch (Exception e) {
            log.error("获取客流数据异常", e);
        }
        return resData;
    }

    /**
     * 获取客流数据
     *
     * @param projectId
     * @return
     */
    public JSONObject getCustomerNumber(String projectId) {
        Map<String, String> plazaIdMap = configFeignClient.getProjectRelationInfo(projectId);
        if (plazaIdMap == null) {
            log.error("获取项目关联信息为空");
            return null;
        }

        String timestamp = String.valueOf(System.currentTimeMillis() / 1000);
        String sign = DigestUtils.md5DigestAsHex((APP_KEY + APP_SECRET + timestamp).getBytes(StandardCharsets.UTF_8));
        log.warn("timestamp：{}，sign：{}", timestamp, sign);

        JSONObject resData = new JSONObject();
        String plazaId = plazaIdMap.get("wdProjectid");
        OkHttpClient client = new OkHttpClient().newBuilder()
                .build();
        String url = ONE_DATA_URL + "?plazaId=" + plazaId + "&appKey=" + APP_KEY + "&sign=" + sign + "&timestamp=" + timestamp;
        log.warn("请求地址：{}", url);
        Request request = new Request.Builder()
                .url(url)
                .get()
                .build();
        try {
            Response response = client.newCall(request).execute();
            JSONObject res = JSON.parseObject(response.body().string());
            if (res.getInteger("code") == 0) {
                log.warn("获取客流数据成功：{}", res);
                resData = res.getJSONObject("data");
            } else {
                log.error("获取客流数据失败：{}", res);
            }
        } catch (Exception e) {
            log.error("获取客流数据异常", e);
        }
        return resData;
    }

}
