package com.redxun.monitor.core.client;

import com.alibaba.fastjson.JSONObject;
import com.redxun.monitor.core.model.StaticFileModel;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * @author liurs
 * @version 1.0
 * @description: 调用项目构建接口，获取夜景照明背景图
 * @date 2023/7/24 9:28
 */
@FeignClient(name = "construction-jidian")
public interface SystemDiagramClient {

    /***
     *
     * @param jsonObject
     * @return
     */
    @PostMapping(value = "")
    StaticFileModel queryWorkCalendarDateList(@RequestBody JSONObject jsonObject);
}
