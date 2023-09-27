package com.redxun.monitor.core.controller;

import com.redxun.common.annotation.ClassDefine;
import com.redxun.common.base.db.BaseService;
import com.redxun.common.base.entity.JsonResult;
import com.redxun.monitor.core.dto.EnergyQuotaParamDTO;
import com.redxun.monitor.core.vo.RatedDataVO;
import com.redxun.monitor.core.entity.EnergyQuotaData;
import com.redxun.monitor.core.mapper.EnergyQuotaDataMapper;
import com.redxun.monitor.core.service.EnergyQuotaDataServiceImpl;
import com.redxun.web.controller.BaseController;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

/**
 * @author Liurs
 * @version 1.0
 * @description: 能源定额
 * @date 2023/08/31 11:08
 */
@Slf4j
@RestController
@RequestMapping("/monitor/core/energyQuotaData")
@Api(tags = "w_energy_quota_data")
@ClassDefine(title = "能源定额",alias = "EnergyQuotaDataController",path = "/monitor/core/energyQuotaData",packages = "core",packageName = "子系统名称")
public class EnergyQuotaDataController extends BaseController<EnergyQuotaData> {

    @Autowired
    EnergyQuotaDataServiceImpl energyQuotaDataService;

    @Autowired
    private EnergyQuotaDataMapper ratedDataMapper;

    @Override
    public BaseService getBaseService() {
        return energyQuotaDataService;
    }

    @Override
    public String getComment() {
        return "w_energy_quota_data";
    }


    @ApiOperation(value = "查询能源定额", notes = "查询能源定额")
    @PostMapping("/queryEnergyQuotaData")
    public JsonResult<List<EnergyQuotaData>> queryEnergyQuotaData(@RequestBody EnergyQuotaParamDTO param) {
        return energyQuotaDataService.queryEnergyQuotaData(param);
    }

    @ApiOperation(value = "修改能源定额", notes = "修改能源定额")
    @PostMapping("/update/{id}/{ratedValue:.+}")
    public JsonResult<Object> update(@PathVariable("id") String id,
                                       @PathVariable("ratedValue") Double ratedValue) {
        return energyQuotaDataService.updateEnergyQuotaData(id, ratedValue);
    }

    @ApiOperation(value = "导出能耗定额模板", notes = "导出能耗定额模板")
    @PostMapping("/exportTemplate")
    public void exportTemplate(HttpServletResponse response,
                               @Valid @RequestBody EnergyQuotaParamDTO param) {
        energyQuotaDataService.exportTemplate(response, param.getProjectId(), param.getQuotaTime());
    }

    @ApiOperation(value = "导入能源定额", notes = "导入能源定额")
    @PostMapping(value = "/importExcel")
    public JsonResult<Object> importExcel(@RequestParam("file") MultipartFile file,
                                            @RequestParam("projectId") String projectId,
                                            @RequestParam("quotaTime") @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate quotaTime) throws Exception {
        if (Objects.isNull(file)) {
            return JsonResult.Fail("模板文件不能为空");
        }
        String fileName = file.getOriginalFilename().toLowerCase();
        if (!(fileName.endsWith("xls") || fileName.endsWith("xlsx"))) {
            return JsonResult.Fail("模板文件格式错误");
        }
        if (StringUtils.isBlank(projectId)) {
            return JsonResult.Fail("项目id不能为空");
        }
        if (Objects.isNull(quotaTime)) {
            return JsonResult.Fail("导入日期不能为空");
        }
        return  energyQuotaDataService.importExcel(file, projectId, quotaTime);
    }

    /**
     * 查询日能耗额定值
     * @param queryTime
     * @return
     */
    @ApiOperation(value = "查询日能耗额定值", notes = "查询日能耗额定值")
    @GetMapping("/queryRatedData")
    List<RatedDataVO> queryRatedData(String queryTime, String projectId){
        List<RatedDataVO> ratedDatumVOS = ratedDataMapper.queryRatedData(queryTime,projectId);
        return ratedDatumVOS;
    }


    @ApiOperation(value = "查询月能耗额定值", notes = "查询月能耗额定值")
    @PostMapping("/queryMonthSumRatedData")
    public RatedDataVO queryMonthSumRatedData(String queryTime, String projectId) {
        RatedDataVO monthSumRatedDataVO = ratedDataMapper.queryMonthSumRatedData(queryTime,projectId);
        return monthSumRatedDataVO;
    }

    /**
     * 查询年能耗额定值
     * @param queryTime
     * @return
     */
    @ApiOperation(value = "查询年能耗额定值", notes = "查询年能耗额定值")
    @GetMapping("/queryYearSumRatedData")
    RatedDataVO queryYearSumRatedData(String queryTime, String projectId){
        RatedDataVO yearSumRatedDataVO = ratedDataMapper.queryYearSumRatedData(queryTime,projectId);
        return yearSumRatedDataVO;
    }

    /**
     * 查询今日能耗额定值
     * @param queryTime
     * @return
     */
    @ApiOperation(value = "查询今日能耗额定值", notes = "查询今日能耗额定值")
    @GetMapping("/queryDaySumRatedData")
    RatedDataVO queryDaySumRatedData(String queryTime, String projectId){
        RatedDataVO daySumRatedDataVO = ratedDataMapper.queryDaySumRatedData(queryTime,projectId);
        return daySumRatedDataVO;
    }
}

