
package com.redxun.monitor.core.controller;

import com.redxun.common.annotation.ClassDefine;
import com.redxun.common.annotation.MethodDefine;
import com.redxun.common.annotation.ParamDefine;
import com.redxun.common.base.entity.JsonResult;
import com.redxun.common.constant.HttpMethodConstants;
import com.redxun.common.utils.ExceptionUtil;
import com.redxun.core.entity.ProjectDeviceDto;
import com.redxun.core.entity.ProjectPointDto;
import com.redxun.monitor.influx.service.InfluxDBService;
import com.redxun.monitor.util.IotDBUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/monitor/device")
@Api(tags = "设备采集值查询")
@ClassDefine(title = "设备采集值查询", alias = "DeviceController", path = "/datacenter/device", packages = "datacenter", packageName = "子系统名称")
public class DeviceIotdbController {

    @Autowired
    private IotDBUtil iotDBUtil;

    @Autowired
    private InfluxDBService influxDBService;

    @Value("${useInfluxDB}")
    private boolean useInfluxDB;


    @MethodDefine(title = "查询设备点位的实时数据", path = "/findPointValueList", method = HttpMethodConstants.POST,
            params = {@ParamDefine(title = "查询条件", varName = "projectDeviceDto")})
    @ApiOperation(value = "查询设备点位的实时数据", notes = "查询设备点位的实时数据")
    @PostMapping(value = "/findPointValueList")
    public JsonResult findDevicePointList(@Valid @RequestBody ProjectDeviceDto projectDeviceDto) {
        JsonResult jsonResult = JsonResult.getSuccessResult("返回数据成功!");
        try {
            List<ProjectPointDto> list;
            if (useInfluxDB) {
                list = influxDBService.findDevicePointList(projectDeviceDto);
                list.forEach(projectPointDto -> {
                    log.warn("项目点位信息：{}", projectPointDto.toString());
                });
            } else {
                list = iotDBUtil.findDevicePointList(projectDeviceDto);
            }
            jsonResult.setData(list);
        } catch (Exception ex) {
            jsonResult.setSuccess(false);
            log.error(ExceptionUtil.getExceptionMessage(ex));
            jsonResult.setMessage(ExceptionUtil.getExceptionMessage(ex));
        }
        return jsonResult;
    }

    /*****************************feign接口 start***************************/

    @PostMapping(value = "/findPointValueListFeign")
    public List<ProjectPointDto> findDevicePointListFeign(@Valid @RequestBody ProjectDeviceDto projectDeviceDto) {
        if (projectDeviceDto.getData() != null && projectDeviceDto.getData().size() < 1) {
            return null;
        }
        List<ProjectPointDto> devicePointList;
        if (useInfluxDB) {
            devicePointList = influxDBService.findDevicePointList(projectDeviceDto);
        } else {
            devicePointList = iotDBUtil.findDevicePointList(projectDeviceDto);
        }
        return devicePointList;
    }

}

