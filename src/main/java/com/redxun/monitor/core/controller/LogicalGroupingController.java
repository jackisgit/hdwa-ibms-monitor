package com.redxun.monitor.core.controller;

import com.alibaba.fastjson.JSONArray;
import com.redxun.common.annotation.ClassDefine;
import com.redxun.common.base.db.BaseService;
import com.redxun.common.base.entity.JsonPageResult;
import com.redxun.common.base.entity.JsonResult;
import com.redxun.monitor.core.dto.LogicalGroupingDTO;
import com.redxun.monitor.core.entity.LogicalGrouping;
import com.redxun.monitor.core.service.LogicalGroupingServiceImpl;
import com.redxun.web.controller.BaseController;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author Liurs
 * @version 1.0
 * @description: 逻辑编组
 * @date 2023/7/27 11:08
 */
@Slf4j
@RestController
@RequestMapping("/monitor/core/logicalGrouping")
@Api(tags = "逻辑编组")
@ClassDefine(title = "逻辑编组",alias = "LogicalGroupingController",path = "/monitor/core/logicalGrouping",packages = "core",packageName = "子系统名称")
public class LogicalGroupingController extends BaseController<LogicalGrouping> {

    @Autowired
    LogicalGroupingServiceImpl logicalGroupingService;


    @Override
    public BaseService getBaseService() {
        return logicalGroupingService;
    }

    @Override
    public String getComment() {
    return "自定义对象类下的对象组";
    }


    /**
     * 查询专业-系统类型-逻辑编组
     *
     * @param queryData 查询条件
     * @return
     */
    @ApiOperation(value = "查询逻辑编组", notes = "根据条件查询查询逻辑编组")
    @PostMapping("/queryLogicalGrouping")
    public JsonResult<List<LogicalGroupingDTO>> queryLogicalGrouping(@RequestBody LogicalGroupingDTO queryData){
        return logicalGroupingService.queryLogicalGrouping(queryData);
    }

    /**
     * 保存专业-系统类型-逻辑编组-设备类型-设备分组
     *
     * @param queryData 保存设备分组
     * @return
     */
    @ApiOperation(value = "保存逻辑编组",notes = "根据条件查询查询逻辑编组")
    @PostMapping("/saveLogicalGrouping")
    public JsonResult saveLogicalGrouping(@RequestBody LogicalGroupingDTO queryData) throws Exception {
        return logicalGroupingService.saveLogicalGrouping(queryData);
    }

    @ApiOperation(value = "删除逻辑编组", notes = "根据条件删除逻辑编组")
    @PostMapping("/deleteLogicalGrouping")
    public JsonResult deleteLogicalGrouping(@RequestBody LogicalGroupingDTO queryData) {
        return logicalGroupingService.deleteLogicalGrouping(queryData);
    }

    @ApiOperation(value = "修改逻辑编组", notes = "根据条件修改逻辑编组")
    @PostMapping("/updateLogicalGrouping")
    public JsonResult updateLogicalGrouping(@RequestBody List<LogicalGroupingDTO> queryData) throws Exception {
        return logicalGroupingService.updateLogicalGroupId(queryData);
    }

    @ApiOperation(value = "模式调用", notes = "模式调用")
    @PostMapping("/listGroupingObject")
    public List<LogicalGroupingDTO> listGroupingObject(@RequestBody LogicalGroupingDTO queryData) {
        return logicalGroupingService.listGroupingObject(queryData);
    }

    @ApiOperation(value = "查询项目下建筑", notes = "照明编组建筑接口")
    @PostMapping("/queryBuilding")
    public JsonResult queryBuilding(@RequestParam String projectId) {
        JSONArray jsonArray = logicalGroupingService.queryBuilding(projectId);
        return JsonResult.Success().setData(jsonArray);
    }

    @ApiOperation(value = "查询楼层接口", notes = "照明编组楼层接口")
    @PostMapping("/queryFloor")
    public JsonResult queryFloor(@RequestParam String projectId,
                                 @RequestParam String buildingId) {
        JSONArray jsonArray = logicalGroupingService.queryFloor(projectId, buildingId);
        return  JsonResult.Success().setData(jsonArray);
    }

    @ApiOperation(value = "查询楼层电井接口", notes = "照明编组楼层接口")
    @PostMapping("/queryElectricWell")
    public JsonResult queryElectricWell(@RequestParam String projectId,
                                             @RequestParam String floorId) {
        return logicalGroupingService.queryElectricWell(projectId, floorId);
    }

    /**
     * 查询楼层下的设备接口
     *
     * @param projectId
     * @param floorId
     * @param classCode
     * @return
     */
    @ApiOperation(value = "查询楼层下的设备接口", notes = "查询楼层下的设备接口")
    @PostMapping("/queryFloorEquipment")
    public JsonResult queryFloorEquipment(@RequestParam String projectId,
                                          @RequestParam String floorId,
                                          @RequestParam String classCode) {
        return logicalGroupingService.queryFloorEquipment(projectId, floorId, classCode);
    }

    @ApiOperation(value = "验证唯一", notes = "验证同一电井下的分类代码分类编号唯一")
    @PostMapping("/checkClassNumber")
    public JsonResult checkClassNumber(@RequestBody LogicalGrouping queryData) {
        return logicalGroupingService.checkClassNumber(queryData);
    }

    /**
     * 查询照明二级逻辑编组
     *
     * @param queryData 查询条件
     * @return
     */
    @ApiOperation(value = "查询二级逻辑编组", notes = "根据一级编组ID查询照明二级逻辑编组")
    @PostMapping("/querySecondLogicalGrouping")
    public JsonPageResult querySecondLogicalGrouping(@RequestBody LogicalGroupingDTO queryData){
        return logicalGroupingService.querySecondLogicalGrouping(queryData);
    }

    /**
     * 编辑照明二级逻辑编组所属一级编组
     *
     * @param paramData 查询条件
     * @return
     */
    @ApiOperation(value = "编辑二级逻辑编组", notes = "编辑照明二级逻辑编组所属一级编组")
    @PostMapping("/updateSecondLogicalGrouping")
    public JsonResult updateSecondLogicalGrouping(@RequestBody LogicalGroupingDTO paramData){
        return logicalGroupingService.updateSecondLogicalGrouping(paramData);
    }


}


