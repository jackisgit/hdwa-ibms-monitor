
package com.redxun.monitor.core.service;

import cn.afterturn.easypoi.excel.ExcelExportUtil;
import cn.afterturn.easypoi.excel.entity.ExportParams;
import cn.afterturn.easypoi.excel.entity.enmus.ExcelType;
import cn.afterturn.easypoi.excel.entity.params.ExcelExportEntity;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.redxun.common.base.db.BaseDao;
import com.redxun.common.base.db.BaseService;
import com.redxun.common.base.entity.JsonResult;
import com.redxun.common.service.impl.SuperServiceImpl;
import com.redxun.monitor.core.dto.EmployeeCalendarDTO;
import com.redxun.monitor.core.dto.SchedulePlanDTO;
import com.redxun.monitor.core.entity.SchedulePlan;
import com.redxun.monitor.core.entity.ShiftTypeConfig;
import com.redxun.monitor.core.mapper.SchedulePlanMapper;
import com.redxun.monitor.util.ExcelUtil;
import org.apache.poi.ss.usermodel.Workbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.TemporalAdjusters;
import java.util.*;
import java.util.stream.Stream;

/**
* [排班计划表]业务服务类
*/
@Service
public class SchedulePlanServiceImpl extends SuperServiceImpl<SchedulePlanMapper, SchedulePlan> implements BaseService<SchedulePlan> {

    @Resource
    private SchedulePlanMapper schedulePlanMapper;

    @Autowired
    private ShiftTypeConfigServiceImpl shiftTypeConfigService;

    @Override
    public BaseDao<SchedulePlan> getRepository() {
        return schedulePlanMapper;
    }

    public JsonResult<EmployeeCalendarDTO> querySchedulingCalendar(LocalDate scheduleMonth) {
        // 本月第一天
        LocalDate firstDay = LocalDate.of(scheduleMonth.getYear(), scheduleMonth.getMonthValue(), 1);
        // 本月最后一天
        LocalDate lastDay = scheduleMonth.with(TemporalAdjusters.lastDayOfMonth());
        int dayOfMonth = lastDay.getDayOfMonth();
        List<EmployeeCalendarDTO> calendarList = new ArrayList<>();
        Stream.iterate(firstDay, d -> {
            return d.plusDays(1);
        }).limit(dayOfMonth).forEach(f -> {
            calendarList.add(new EmployeeCalendarDTO(f, f.getDayOfWeek().getValue()));
        });
        return JsonResult.Success().setData(calendarList);
    }


    public JsonResult<List<SchedulePlanDTO>> querySchedulePlanList(String projectId, LocalDate scheduleMonth) {
        // 本月第一天
        LocalDate firstDay = LocalDate.of(scheduleMonth.getYear(), scheduleMonth.getMonthValue(), 1);
        // 本月最后一天
        LocalDate lastDay = scheduleMonth.with(TemporalAdjusters.lastDayOfMonth());
        List<SchedulePlanDTO> resultList = schedulePlanMapper.queryList(projectId, firstDay, lastDay);
        int dayOfMonth = lastDay.getDayOfMonth();
        for (SchedulePlanDTO dto : resultList) {
            List<EmployeeCalendarDTO> fullList = new LinkedList<>();
            List<EmployeeCalendarDTO> calendarList = dto.getCalendarList();
            Stream.iterate(firstDay, d -> {
                return d.plusDays(1);
            }).limit(dayOfMonth).forEach(f -> {
                EmployeeCalendarDTO calendar = calendarList.stream().filter(c -> c.getScheduleDate().compareTo(f) == 0).findAny().orElse(null);
                if (calendar != null) {
                    fullList.add(calendar);
                } else {
                    fullList.add(new EmployeeCalendarDTO(f, f.getDayOfWeek().getValue()));
                }
            });
            dto.setCalendarList(fullList);
        }
        return JsonResult.Success().setData(resultList);
    }

    public JsonResult updateSchedulePlan(Long id, String shiftType) {
        SchedulePlan schedulePlan = new SchedulePlan();
        schedulePlan.setId(id);
        schedulePlan.setShiftType(shiftType);
        schedulePlanMapper.updateById(schedulePlan);
        return JsonResult.Success().setData(schedulePlan);
    }

    public void exportSchedulePlanTemplate(HttpServletResponse response, String projectId, LocalDate scheduleMonth) {
        String title = String.format("%d年%d月", scheduleMonth.getYear(), scheduleMonth.getMonth().getValue());
        ExportParams exportParams = new ExportParams(title, "排班表");
        exportParams.setType(ExcelType.XSSF);
        Workbook workbook = ExcelExportUtil.exportExcel(exportParams, getExcelStyle(projectId, scheduleMonth), new ArrayList<>());
        ExcelUtil.trackToEXCEL(response, workbook, title + "排班表模板");
    }

   /**
     * 导出单元格样式
     *
     * @param projectId
     * @param nowDate
     * @return
     */
    private List<ExcelExportEntity> getExcelStyle(String projectId, LocalDate nowDate) {
        List<ShiftTypeConfig> shiftTypeDTOList = getAndValidShiftType(projectId);

        Date date = Date.from(nowDate.atStartOfDay(ZoneId.systemDefault()).toInstant());
        int daysOfMonth = getDaysOfMonth(date);

        List<ExcelExportEntity> colList = new ArrayList<>();
        ExcelExportEntity colEntity = new ExcelExportEntity("序号", "number", 8);
        colEntity.setNeedMerge(true);
        colList.add(colEntity);

        colEntity = new ExcelExportEntity("万信账号(必填)", "username", 16);
        colEntity.setNeedMerge(true);
        colList.add(colEntity);

        colEntity = new ExcelExportEntity("姓名(必填)", "employeeName", 12);
        colEntity.setNeedMerge(true);
        colList.add(colEntity);

        colEntity = new ExcelExportEntity("职位(必填)", "jobName", 24);
        colEntity.setNeedMerge(true);
        colList.add(colEntity);

        ExcelExportEntity dateColGroup = new ExcelExportEntity("排班班次(必选)", "calenderList");
        List<ExcelExportEntity> dateColList = new ArrayList<>();

        // 设置日期列、下拉选项
        String[] selecter = new String[shiftTypeDTOList.size()];
        for (int i = 0; i < shiftTypeDTOList.size(); i++) {
            String shiftName = shiftTypeDTOList.get(i).getShiftName();
            selecter[i] = shiftName + "_" + shiftName;
        }
        for (int i = 1; i <= daysOfMonth; i++) {
            ExcelExportEntity entity = new ExcelExportEntity(String.valueOf(i) + "号", String.valueOf(i), 10);
//            entity.setAddressList(true);
            entity.setReplace(selecter);
            dateColList.add(entity);
        }
        dateColGroup.setList(dateColList);
        colList.add(dateColGroup);
        return colList;
    }

    /**
     * 当月天数
     *
     * @param date
     * @return
     */
    private int getDaysOfMonth(Date date) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        return calendar.getActualMaximum(Calendar.DAY_OF_MONTH);
    }

/*    *//**
     * 获取排班班次
     *
     * @param projectId
     * @return
     */
    private List<ShiftTypeConfig> getAndValidShiftType(String projectId) {
        ShiftTypeConfig shiftTypeDTO = new ShiftTypeConfig();
        shiftTypeDTO.setProjectId(projectId);
        List<ShiftTypeConfig> shiftTypeDTOList = new ArrayList<>();

//        List<ShiftTypeConfig> shiftTypeDTOList = shiftTypeConfigService.listShiftType(shiftTypeDTO);
//        if (CollectionUtils.isEmpty(shiftTypeDTOList)) {
//            return JsonResult.Fail("请先设置交接班班次");
//        }
        return shiftTypeDTOList;
    }
}
