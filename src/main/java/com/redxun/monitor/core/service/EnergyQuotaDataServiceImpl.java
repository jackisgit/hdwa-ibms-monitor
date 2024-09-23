package com.redxun.monitor.core.service;

import cn.afterturn.easypoi.excel.ExcelExportUtil;
import cn.afterturn.easypoi.excel.ExcelImportUtil;
import cn.afterturn.easypoi.excel.entity.ExportParams;
import cn.afterturn.easypoi.excel.entity.ImportParams;
import cn.afterturn.easypoi.excel.entity.enmus.ExcelType;
import cn.afterturn.easypoi.excel.entity.params.ExcelExportEntity;
import cn.hutool.core.date.DateUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.redxun.common.base.db.BaseDao;
import com.redxun.common.base.db.BaseService;
import com.redxun.common.base.entity.JsonResult;
import com.redxun.common.service.impl.SuperServiceImpl;
import com.redxun.monitor.core.dto.EnergyQuotaExcelDTO;
import com.redxun.monitor.core.dto.EnergyQuotaParamDTO;
import com.redxun.monitor.core.entity.EnergyQuotaData;
import com.redxun.monitor.core.mapper.EnergyQuotaDataMapper;
import com.redxun.monitor.core.vo.RatedDataVO;
import com.redxun.monitor.util.ExcelUtil;
import com.redxun.monitor.util.RedisUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.Workbook;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * @description: 能源定额服务类
 * @author: liurs
 * @date: 2023/09/19 17:06
 * @version: V1.0
 */
@Slf4j
@Service
public class EnergyQuotaDataServiceImpl extends SuperServiceImpl<EnergyQuotaDataMapper, EnergyQuotaData> implements BaseService<EnergyQuotaData> {

    @Resource
    private EnergyQuotaDataMapper energyQuotaDataMapper;

    @Resource
    private RedisTemplate<String, Object> redisTemplate;

    @Resource
    private RedisUtil redisUtil;

    @Override
    public BaseDao<EnergyQuotaData> getRepository() {
        return energyQuotaDataMapper;
    }


    private final String REDIS_KEY = "_ratedDataDay";

    /***
     * 查询当月能源定额
     * @param param
     * @return
     */
    public JsonResult<List<EnergyQuotaData>> queryEnergyQuotaData(EnergyQuotaParamDTO param) {
        LocalDate quotaTime = param.getQuotaTime();
        String projectId = param.getProjectId();
        // 本月第一天
        LocalDate firstDay = LocalDate.of(quotaTime.getYear(), quotaTime.getMonthValue(), 1);
        // 本月最后一天
        LocalDate lastDay = quotaTime.with(TemporalAdjusters.lastDayOfMonth());
        LambdaUpdateWrapper<EnergyQuotaData> wrapper = Wrappers.lambdaUpdate();
        wrapper.between(EnergyQuotaData::getTime, firstDay, lastDay);
        wrapper.eq(EnergyQuotaData::getProjectId, projectId);
        List<EnergyQuotaData> list = energyQuotaDataMapper.selectList(wrapper);
        return JsonResult.Success().setData(list);
    }

    /***
     * 修改单日能源定额
     * @param id
     * @param ratedValue
     * @return
     */
    public JsonResult<Object> updateEnergyQuotaData(String id, Double ratedValue) {
        EnergyQuotaData energyQuotaData = new EnergyQuotaData();
        energyQuotaData.setId(id);
        energyQuotaData.setRatedValue(ratedValue);
        energyQuotaDataMapper.updateById(energyQuotaData);
        return JsonResult.Success().setData("修改成功");
    }


    /***
     * 导出能源定额导入模板
     * @param projectId
     * @param quotaTime
     * @return
     */
    public void exportTemplate(HttpServletResponse response, String projectId, LocalDate quotaTime) {
        String title = String.format("%d年%d月", quotaTime.getYear(), quotaTime.getMonth().getValue());
        ExportParams exportParams = new ExportParams(title, "能源定额表");
        exportParams.setType(ExcelType.XSSF);
        EnergyQuotaParamDTO energyQuotaParamDTO = new EnergyQuotaParamDTO();
        energyQuotaParamDTO.setProjectId(projectId);
        energyQuotaParamDTO.setQuotaTime(quotaTime);
        List<EnergyQuotaData> data = queryEnergyQuotaData(energyQuotaParamDTO).getData();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        data.forEach(energyQuotaData -> energyQuotaData.setDate(sdf.format(energyQuotaData.getTime())));
        Workbook workbook = ExcelExportUtil.exportExcel(exportParams, getExcelStyle(projectId, quotaTime), data);
        ExcelUtil.trackToEXCEL(response, workbook, title + "能源定额表");
    }

    /***
     * 导入能源定额数据
     * @param file
     * @param projectId
     * @param quotaTime
     * @return
     */
    @Transactional(rollbackFor = Exception.class)
    public JsonResult<Object> importExcel(MultipartFile file, String projectId, LocalDate quotaTime) {
        LocalDate firstDay = LocalDate.of(quotaTime.getYear(), quotaTime.getMonthValue(), 1);
        LocalDate lastDay = quotaTime.with(TemporalAdjusters.lastDayOfMonth());
        ImportParams importParams = new ImportParams();
        // 表格标题行数,默认0
        importParams.setTitleRows(1);
        try {
            // 导出数据 参数1:当如excel文件  参数2:导入对象的类型 参数3:导入参数配置
            List<EnergyQuotaExcelDTO> excelDataList = ExcelImportUtil.importExcel(file.getInputStream(), EnergyQuotaExcelDTO.class, importParams);
            if (CollectionUtils.isEmpty(excelDataList)) {
                return JsonResult.Fail("导入数据为空");
            }
            List<EnergyQuotaData> insertList = new ArrayList<>();
            for (EnergyQuotaExcelDTO energyRatedExcel : excelDataList) {
                EnergyQuotaData data = new EnergyQuotaData();
                data.setRatedValue(Double.valueOf(energyRatedExcel.getRated()));
                data.setTime(DateUtil.parse(energyRatedExcel.getTime()));
                data.setProjectId(projectId);
                insertList.add(data);
            }
            // 删除当月定额
            LambdaQueryWrapper<EnergyQuotaData> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(EnergyQuotaData::getProjectId, projectId);
            wrapper.ge(EnergyQuotaData::getTime, firstDay);
            wrapper.le(EnergyQuotaData::getTime, lastDay);
            int count = energyQuotaDataMapper.delete(wrapper);
            saveBatch(insertList);
            if (count > 0) {
                redisTemplate.delete(projectId + REDIS_KEY);
            }
        } catch (Exception e) {
            return JsonResult.Fail("导入失败");
        }
        return JsonResult.Success().setData("导入成功");
    }

    /**
     * 导出单元格样式
     *
     * @param projectId
     * @param nowDate
     * @return
     */
    private List<ExcelExportEntity> getExcelStyle(String projectId, LocalDate nowDate) {
        List<ExcelExportEntity> colList = new ArrayList<>();
        ExcelExportEntity colEntity = new ExcelExportEntity("时间", "date", 8);
        colEntity.setNeedMerge(true);
        colList.add(colEntity);
        colEntity = new ExcelExportEntity("实际能耗", "real", 16);
        colEntity.setNeedMerge(true);
        colList.add(colEntity);
        colEntity = new ExcelExportEntity("计划能耗", "ratedValue", 12);
        colEntity.setNeedMerge(true);
        colList.add(colEntity);

        return colList;
    }


    /**
     * 边端查询能耗定额
     *
     * @param queryTime
     * @param projectId
     * @return
     */
    public List<RatedDataVO> openQueryRatedData(String queryTime, String projectId) {
        String key = projectId + REDIS_KEY;
        List<RatedDataVO> data = (List<RatedDataVO>) redisTemplate.opsForValue().get(key);
        if (data == null) {
            data = energyQuotaDataMapper.queryRatedData(queryTime, projectId);
            redisTemplate.opsForValue().set(key, data);
        }
        return data;
    }

    /**
     * 删除所有能源定额缓存
     */
    public void clearEnergyQuota() {
        Set<String> dataKeys = redisUtil.scan("*" + REDIS_KEY);
        if (!CollectionUtils.isEmpty(dataKeys)) {
            Long count = redisUtil.removeBatch(dataKeys);
            log.info("==============删除能源定额缓存成功{}条================", count);
        }
    }
}

