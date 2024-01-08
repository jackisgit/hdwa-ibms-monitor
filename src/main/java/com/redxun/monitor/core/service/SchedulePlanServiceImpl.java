package com.redxun.monitor.core.service;

import cn.afterturn.easypoi.excel.ExcelExportUtil;
import cn.afterturn.easypoi.excel.ExcelImportUtil;
import cn.afterturn.easypoi.excel.entity.ExportParams;
import cn.afterturn.easypoi.excel.entity.ImportParams;
import cn.afterturn.easypoi.excel.entity.enmus.ExcelType;
import cn.afterturn.easypoi.excel.entity.params.ExcelExportEntity;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.redxun.api.feign.UserClient;
import com.redxun.common.base.db.BaseDao;
import com.redxun.common.base.db.BaseService;
import com.redxun.common.base.entity.JsonResult;
import com.redxun.common.service.impl.SuperServiceImpl;
import com.redxun.monitor.core.dto.*;
import com.redxun.monitor.core.entity.SchedulePlan;
import com.redxun.monitor.core.entity.ShiftTypeConfig;
import com.redxun.monitor.core.mapper.SchedulePlanMapper;
import com.redxun.monitor.util.ExcelUtil;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.ss.usermodel.Workbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.web.multipart.MultipartFile;
import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.lang.reflect.Field;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjusters;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;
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

    @Autowired
    private UserClient userClient;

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
        List<SchedulePlanDTO> schedulePlanDTO = querySchedulePlanList(projectId, scheduleMonth).getData();
        List<JSONObject> list = new ArrayList<>();
        AtomicInteger counter = new AtomicInteger(1);
        schedulePlanDTO.forEach(schedulePlan -> {
            JSONObject jsonObject = new JSONObject();
            List<Map<String, String>> calendarList = new ArrayList<>();
            Map<String, String> calendarMap =new HashMap<>();
            schedulePlan.getCalendarList().forEach(schedule ->{
                LocalDate scheduleDate = schedule.getScheduleDate();
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd");
                String formattedDate = scheduleDate.format(formatter);
                calendarMap.put(formattedDate, schedule.getShiftName());
            });
            calendarList.add(calendarMap);
            jsonObject.put("number", counter.getAndIncrement());
            jsonObject.put("username", schedulePlan.getUsername());
            jsonObject.put("employeeName", schedulePlan.getEmployeeName());
            jsonObject.put("jobName", schedulePlan.getJobName());
            jsonObject.put("calenderList", calendarList);
            list.add(jsonObject);
        });
        Workbook workbook = ExcelExportUtil.exportExcel(exportParams, getExcelStyle(projectId, scheduleMonth), list);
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
            ExcelExportEntity entity = new ExcelExportEntity(i + "号", i >9? String.valueOf(i) : "0" +i, 10);
            entity.setAddressList(true);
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
        List<ShiftTypeConfig> shiftTypeDTOList = shiftTypeConfigService.queryShiftTypeConfig(shiftTypeDTO).getData();
        return shiftTypeDTOList;
    }

    public JsonResult importSchedulePlanTemplate(MultipartFile file, String projectId, LocalDate scheduleMonth) throws Exception {

        ImportParams importParams = new ImportParams();
        // 表格标题行数,默认0
        importParams.setTitleRows(1);
        // 表头行数,默认1
        importParams.setHeadRows(2);
        // 导出数据 参数1:当如excel文件  参数2:导入对象的类型 参数3:导入参数配置
        List<SchedulePlanExcelDTO> excelDataList = ExcelImportUtil.importExcel(file.getInputStream(), SchedulePlanExcelDTO.class, importParams);
        if (CollectionUtils.isEmpty(excelDataList)) {
            return JsonResult.Fail("无导入数据");
        }
        if (excelDataList.stream().anyMatch(d -> StringUtils.isBlank(d.getUsername()))) {
            return JsonResult.Fail("请检查万信账号是否有空数据");

        } else if (excelDataList.stream().anyMatch(d -> StringUtils.isBlank(d.getEmployeeName()))) {
            return JsonResult.Fail("请检查姓名是否有空数据");
        } else if (excelDataList.stream().anyMatch(d -> StringUtils.isBlank(d.getJobName()))) {
            return JsonResult.Fail("请检查职位是否有空数据");
        }
        Set<String> duplicateNumberSet = new HashSet<>();
        Map<String, Long> map = excelDataList.stream().collect(Collectors.groupingBy(SchedulePlanExcelDTO::getUsername, Collectors.counting()));
        map.entrySet().stream().filter(entry -> entry.getValue() > 1).map(Map.Entry::getKey).forEach(duplicateNumberSet::add);
        if (!CollectionUtils.isEmpty(duplicateNumberSet)) {
            return JsonResult.Fail(String.format("万信账号[%s]重复，请检查后重新输入", String.join(",", duplicateNumberSet)));
        }
        // 查询排班班次
        List<ShiftTypeConfig> shiftTypeDTOList = getAndValidShiftType(projectId);
        Date date = Date.from(scheduleMonth.atStartOfDay(ZoneId.systemDefault()).toInstant());
        int daysOfMonth = getDaysOfMonth(date);
        // 待新增记录
        List<SchedulePlan> insertList = new ArrayList<>();
        for (SchedulePlanExcelDTO dto : excelDataList) {
            CalendarExcelDTO calendarDTO = dto.getCalenderList().get(0);
            Field[] calendarField = calendarDTO.getClass().getDeclaredFields();
            for (Field field : calendarField) {
                field.setAccessible(true);
                int dateNo = Integer.parseInt(field.getName().substring(4));
                if (dateNo > daysOfMonth) {
                    continue;
                }
                String shiftName = (String) field.get(calendarDTO);
                if (StringUtils.isBlank(shiftName)) {
                    return JsonResult.Fail(String.format(String.format("当前导入%d年%d月，共%d天，请检查%d号排班是否为空", scheduleMonth.getYear(), scheduleMonth.getMonth().getValue(), daysOfMonth, dateNo)));
                }
                ShiftTypeConfig shiftTypeDTO = shiftTypeDTOList.stream().filter(s -> Objects.equals(s.getShiftName(), shiftName)).findAny().orElse(null);
                if (Objects.isNull(shiftTypeDTO)) {
                    return JsonResult.Fail(String.format("请检查%d号排班[%s]是否正确，或下载最新导入模板", dateNo, shiftName));
                }
                Calendar calendar = Calendar.getInstance();
                // 月份需要减1，因为Calendar中月份从0开始计数
                calendar.set(scheduleMonth.getYear(), scheduleMonth.getMonth().minus(1).getValue()%12, dateNo);
                SchedulePlan plan = new SchedulePlan();
                plan.setProjectId(projectId);
                plan.setShiftType(shiftTypeDTO.getShiftType());
                plan.setUsername(dto.getUsername());
                plan.setEmployeeName(dto.getEmployeeName());
                plan.setJobName(dto.getJobName());
                plan.setScheduleDate(calendar.getTime());
                plan.setWeekNo(calendar.get(Calendar.DAY_OF_WEEK));
                plan.setCreateTime(new Date());
                insertList.add(plan);
            }
        }
        // 删除当月排班重新导入
        LocalDate firstDay = LocalDate.of(scheduleMonth.getYear(), scheduleMonth.getMonthValue(), 1);
        LocalDate lastDay = scheduleMonth.with(TemporalAdjusters.lastDayOfMonth());
        LambdaQueryWrapper<SchedulePlan> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SchedulePlan::getProjectId, projectId);
        wrapper.ge(SchedulePlan::getScheduleDate, firstDay);
        wrapper.le(SchedulePlan::getScheduleDate, lastDay);
        schedulePlanMapper.delete(wrapper);
        saveBatch(insertList);
        return JsonResult.Success().setData("导入成功");
    }

    public JsonResult queryOnDutyPersonnel(String projectId, LocalDate scheduleMonth) {
        List<DutyPersonnelDTO> result = schedulePlanMapper.queryOnDutyPersonnel(projectId, scheduleMonth.minusDays(1), scheduleMonth);
        Iterator<DutyPersonnelDTO> iterator = result.iterator();
        LocalTime nowTime = LocalTime.now();
        while (iterator.hasNext()) {
            DutyPersonnelDTO dto = iterator.next();
            // 昨天的排班
            if (dto.getScheduleDate().compareTo(scheduleMonth) != 0) {
                if (dto.getEndTime().compareTo(dto.getStartTime()) >= 0 || nowTime.compareTo(dto.getEndTime()) >= 0) {
                    iterator.remove();
                }
            } else {
                if (nowTime.compareTo(dto.getStartTime()) < 0 || (nowTime.compareTo(dto.getEndTime()) >= 0 && dto.getEndTime().compareTo(dto.getStartTime()) >= 0)) {
                    iterator.remove();
                }
            }
        }
        List<DutyPersonnelDTO> collect = result.stream().distinct().collect(Collectors.toList());
        List<String> userNoList = collect.stream().map(item -> item.getUsername()).collect(Collectors.toList());
        Object userData = userClient.getUserByUserNo(userNoList).getData();
        List<UserDTO> userList = JSON.parseArray(JSON.toJSONString(userData), UserDTO.class);
        collect.stream().forEach(user -> {
            userList.stream()
                    .filter(item -> item.getUserNo().equals(user.getUsername()))
                    .findFirst()
                    .ifPresent(item -> user.setMobile(item.getMobile()));
        });
        return JsonResult.Success().setData(collect);
    }
}
