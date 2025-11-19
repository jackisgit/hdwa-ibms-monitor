package com.redxun.monitor.core.controller;

import com.redxun.common.annotation.ClassDefine;
import com.redxun.common.base.entity.JsonResult;
import com.redxun.monitor.core.entity.EnvParamThreshold;
import com.redxun.monitor.core.service.EnvParamThresholdServiceImpl;
import io.swagger.annotations.Api;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.constraints.NotBlank;
import java.util.List;

/**
 * 环境参数阈值
 */
@RestController
@RequestMapping("/monitor/core/envParamThreshold")
@Api(tags = "环境参数阈值")
@ClassDefine(title = "环境参数阈值", alias = "EnvParamThresholdController", path = "/monitor/core/envParamThreshold", packages = "core", packageName = "环境参数阈值")
public class EnvParamThresholdController {

    @Autowired
    private EnvParamThresholdServiceImpl envParamThresholdService;

    /**
     * 修改环境标准阈值
     *
     * @return
     */
    @PostMapping("/update")
    public JsonResult<List<EnvParamThreshold>> update(@RequestBody List<EnvParamThreshold> envParamThresholds) {
        return JsonResult.Success().setData(envParamThresholdService.updateBatchById(envParamThresholds));
    }

    /**
     * 查询环境标准阈值根据日历绑定的时间
     *
     * @param projectId
     * @return
     */
    @GetMapping("/queryThresholdBySeason")
    public JsonResult<List<EnvParamThreshold>> queryThresholdBySeason(@RequestParam @NotBlank(message = "请选择项目") String projectId) {
        return JsonResult.Success().setData(envParamThresholdService.queryThresholdBySeason(projectId));
    }

    /**
     * 根据类型查询环境标准阈值
     *
     * @return
     */
    @GetMapping("/queryThresholdByType")
    public JsonResult<List<EnvParamThreshold>> queryThresholdByType(@RequestParam @NotBlank(message = "请输入类型") String type) {
        return JsonResult.Success().setData(envParamThresholdService.queryThresholdByType(type));
    }

}
