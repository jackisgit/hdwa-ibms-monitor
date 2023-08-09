package com.redxun.monitor.feign;

import com.redxun.common.base.entity.JsonPageResult;
import com.redxun.common.base.entity.JsonResult;
import com.redxun.common.base.entity.QueryData;
import com.redxun.monitor.config.FeignConfiguration;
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
public interface DevicePointClient {

    /***
     * @description:
     * @param projectId
     * @param classCode
     * @return
     */

    @PostMapping(value = "constructionJidian/core/infopoint/listByProjectAndClassCode")
    JsonResult getDevicePointByClassCode(@RequestParam String projectId ,@RequestParam String classCode);


}

