
package com.redxun.monitor.influx.control;

import com.redxun.common.annotation.ClassDefine;
import com.redxun.common.annotation.MethodDefine;
import com.redxun.common.base.entity.JsonResult;
import com.redxun.common.constant.HttpMethodConstants;
import com.redxun.monitor.influx.entity.InfluxDBQueryPageParam;
import com.redxun.monitor.influx.entity.InfluxDBQueryParam;
import com.redxun.monitor.influx.service.InfluxDBService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/monitor/core/influxDB/")
@ClassDefine(title = "", alias = "influxDBControl", path = "/influxDBControl", packages = "monitor", packageName = "")
public class InfluxDBControl {

    @Autowired
    private InfluxDBService influxDBService;


    /**
     * 查询最后一条数据
     *
     * @param param
     * @return
     */
    @MethodDefine(title = "查询最后一条数据", path = "/queryLastData", method = HttpMethodConstants.POST)
    @PostMapping(value = "/queryLastData")
    public JsonResult queryLastData(@RequestBody InfluxDBQueryParam param) {
        JsonResult jsonResult = JsonResult.getSuccessResult("操作成功!");
        jsonResult.setData(influxDBService.queryLastData(param));
        return jsonResult;
    }

    /**
     * 查询数据
     *
     * @param param
     * @return
     */
    @MethodDefine(title = "查询数据", path = "/queryData", method = HttpMethodConstants.POST)
    @PostMapping(value = "/queryData")
    public JsonResult queryData(@RequestBody @Validated InfluxDBQueryParam param) {
        JsonResult jsonResult = JsonResult.getSuccessResult("操作成功!");
        jsonResult.setData(influxDBService.queryData(param));
        return jsonResult;
    }

    /**
     * 分页查询数据
     *
     * @param param
     * @return
     */
    @MethodDefine(title = "分页查询数据", path = "/queryDataPage", method = HttpMethodConstants.POST)
    @PostMapping(value = "/queryDataPage")
    public JsonResult queryDataPage(@RequestBody @Validated InfluxDBQueryPageParam param) {
        JsonResult jsonResult = JsonResult.getSuccessResult("操作成功!");
        jsonResult.setData(influxDBService.queryDataPage(param));
        return jsonResult;
    }


    /**
     * 查询平均数
     *
     * @param param
     * @return
     */
    @MethodDefine(title = "查询平均数", path = "/queryDataAvgGroupByTime", method = HttpMethodConstants.POST)
    @PostMapping(value = "/queryDataAvgGroupByTime")
    public JsonResult queryDataAvgGroupByTime(@RequestBody @Validated InfluxDBQueryParam param) {
        JsonResult jsonResult = JsonResult.getSuccessResult("操作成功!");
        jsonResult.setData(influxDBService.queryDataAvgGroupByTime(param));
        return jsonResult;
    }

}

