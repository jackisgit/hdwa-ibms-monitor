package com.redxun.monitor.core.client;

import com.alibaba.fastjson.JSONObject;
import com.redxun.common.base.entity.JsonPageResult;
import com.redxun.common.base.entity.JsonResult;
import com.redxun.common.base.entity.QueryData;
import com.redxun.monitor.core.config.FeignConfiguration;
import com.redxun.monitor.core.model.StaticFileModel;
import feign.Headers;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * @author liurs
 * @version 1.0
 * @description: 调用项目构建接口
 * @date 2023/7/24 9:28
 */
@FeignClient(name = "construction-jidian", configuration = FeignConfiguration.class)
public interface SystemDiagramClient {

    /***
     *
     * @param queryData
     * @return
     */

    @PostMapping(value = "/constructionJidian/core/nestConfig/query", consumes = "application/json")
    @Headers("Content-Type: application/json")
    JsonPageResult getQueryData(@RequestBody QueryData queryData);

    /**
     * 查询我的所有已办
     * @return
     * @throws Exception
     */
    @GetMapping("/constructionJidian/core/collector/getAll")
    JsonResult getAll();

}
