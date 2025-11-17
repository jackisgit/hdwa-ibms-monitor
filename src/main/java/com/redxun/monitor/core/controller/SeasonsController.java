package com.redxun.monitor.core.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.redxun.common.annotation.ClassDefine;
import com.redxun.common.base.entity.JsonResult;
import com.redxun.monitor.core.entity.Seasons;
import com.redxun.monitor.core.service.SeasonsServiceImpl;
import io.swagger.annotations.Api;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 季节配置
 */
@RestController
@RequestMapping("/monitor/core/seasons")
@Api(tags = "季节配置")
@ClassDefine(title = "季节表", alias = "SeasonsController", path = "/monitor/core/seasons", packages = "core", packageName = "季节")
public class SeasonsController {

    @Autowired
    private SeasonsServiceImpl seasonsService;

    /**
     * 查询所有季节
     *
     * @return
     */
    @GetMapping("/queryList")
    public JsonResult<List<Seasons>> queryList() {
        return JsonResult.Success().setData(seasonsService.list(new QueryWrapper<Seasons>().lambda().orderByAsc(Seasons::getSort)));
    }

}
