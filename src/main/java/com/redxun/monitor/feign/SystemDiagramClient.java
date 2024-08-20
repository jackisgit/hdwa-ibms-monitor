package com.redxun.monitor.feign;

import com.redxun.common.base.entity.JsonResult;
import com.redxun.monitor.config.FeignConfiguration;
import com.redxun.monitor.core.entity.XjwbwotDat;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Map;

/**
 * @author liurs
 * @version 1.0
 * @description: 调用项目构建接口
 * @date 2023/7/24 9:28
 */
@FeignClient(name = "construction-jidian", configuration = FeignConfiguration.class)
public interface SystemDiagramClient {

    /**
     * querySubsystemUrl
     *
     * @param projectId
     * @return
     */
    @GetMapping("constructionJidian/core/nestConfig/listByProjectId")
    JsonResult querySubsystemUrl(@RequestParam String projectId);

    /**
     * 根据项目ID查询 DMP点位
     *
     * @param projectId
     * @return
     */
    @GetMapping("/constructionJidian/core/systemEquipmentType/getIotParam")
    Map<String, Object> getIotParam(@RequestParam("projectId") String projectId);


    /**
     * 根据用户id查询用户能看到的广场
     *
     * @param userId
     * @return
     */
    @GetMapping("/constructionJidian/core/sysUserProject/getProjectsByUserId")
    JsonResult getProjectsByUserId(@RequestParam String userId,@RequestParam String tenantId);
}

