package com.redxun.monitor.core.service;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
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
    @Value("${customerNumber.dataUrl}")
    private String dataUrl;

    @Autowired
    private ConfigFeignClient configFeignClient;

    /**
     * 获取客流数据
     *
     * @param projectId
     * @return
     */
    public JSONObject getCustomerNumber(String projectId) {
        Map<String, String> plazaIdMap = configFeignClient.getProjectRelationInfo(projectId);
        if (plazaIdMap == null) {
            log.warn("获取总部客流数据-广场代码：{}，项目关联信息为空", projectId);
            return null;
        }
        String timestamp = String.valueOf(System.currentTimeMillis() / 1000);
        String sign = DigestUtils.md5DigestAsHex((appKey + appSecret + timestamp).getBytes(StandardCharsets.UTF_8));
        String plazaId = plazaIdMap.get("wdProjectid");
        OkHttpClient client = new OkHttpClient().newBuilder()
                .build();
        String url = dataUrl + "?plazaId=" + plazaId + "&appKey=" + appKey + "&sign=" + sign + "&timestamp=" + timestamp;
        //log.warn("获取总部客流数据-请求广场：{}-地址参数：{}", projectId, url);
        Request request = new Request.Builder()
                .url(url)
                .get()
                .build();
        JSONObject resData = new JSONObject();
        try {
            Response response = client.newCall(request).execute();
            JSONObject res = JSON.parseObject(response.body().string());
            if (res.getInteger("code") == 0) {
                JSONObject plazaData = res.getJSONObject("data").getJSONObject("plazas").getJSONObject(plazaId);
                String name = plazaData.getString("name");
                String flow = plazaData.getString("flow");
                String stay = plazaData.getString("stay");
                JSONArray stores = plazaData.getJSONArray("stores");
                //统计stores里面的stay数量
                // 初始化计数器
                int stayCount = 0;
                // 遍历JSONArray中的每个元素
                for (int i = 0; i < stores.size(); i++) {
                    stayCount += stores.getJSONObject(i).getInteger("stay");
                }
                //log.warn("获取总部客流数据-广场代码：{}-{}，广场名称：{}，广场当前累计客流量：{}，广场当前滞留人数：{}，店铺当前总滞留人数：{}", projectId, plazaId, name, flow, stay, stayCount);
                resData.put("projectId", projectId);
                resData.put("plazaId", plazaId);
                resData.put("name", name);
                resData.put("flow", flow);
                resData.put("stay", stay);
                resData.put("stayCount", stayCount);
                int store_retention = Integer.parseInt(stay) - stayCount;
                resData.put("store_retention", Math.max(store_retention, 0));
                resData.put("store_retention_old", store_retention);
            } else {
                log.error("获取客流数据失败：{}", res);
            }
        } catch (Exception e) {
            log.error("获取客流数据异常-广场代码：{}", projectId, e);
        }
        return resData;
    }

}
