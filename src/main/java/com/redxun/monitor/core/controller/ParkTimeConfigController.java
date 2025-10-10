package com.redxun.monitor.core.controller;

import com.redxun.common.annotation.ClassDefine;
import com.redxun.common.base.db.BaseService;
import com.redxun.common.base.entity.JsonResult;
import com.redxun.monitor.core.dto.ParkTimeDTO;
import com.redxun.monitor.core.entity.ParkTimeConfig;
import com.redxun.monitor.core.service.ParkTimeConfigServiceImpl;
import com.redxun.web.controller.BaseController;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;


/**
 * 停车
 */
@Slf4j
@RestController
@RequestMapping("/monitor/core/park")
@Api(tags = "停车")
@ClassDefine(title = "停车", alias = "ParkTimeConfigController", path = "/monitor/core/park", packages = "core", packageName = "停车")
public class ParkTimeConfigController extends BaseController<ParkTimeConfig> {

    @Autowired
    private ParkTimeConfigServiceImpl parkTimeConfigService;

    @Override
    public BaseService getBaseService() {
        return parkTimeConfigService;
    }

    @Override
    public String getComment() {
        return "停车";
    }


    /**
     * 查询停车时段配置
     *
     * @return
     */
    @ApiOperation(value = "查询停车时段配置", notes = "查询停车时段配置")
    @GetMapping("/queryParkTimeConfigList")
    public JsonResult queryParkTimeConfigList() {
        return JsonResult.getSuccessResult(parkTimeConfigService.queryParkTimeConfigList());
    }


    @ApiOperation(value = "查询停车时段数据", notes = "查询停车时段数据")
    @PostMapping("/queryParkTimeDataList")
    public JsonResult queryParkTimeDataList(@RequestBody ParkTimeDTO parkTimeDTO) {
        if (parkTimeDTO.getDateTimeType() == 0) {
            return JsonResult.getSuccessResult(parkTimeConfigService.queryParkTimeDataListByToday(parkTimeDTO));
        } else {
            return JsonResult.getSuccessResult(parkTimeConfigService.queryParkTimeDataListByHistory(parkTimeDTO));
        }
    }

}

