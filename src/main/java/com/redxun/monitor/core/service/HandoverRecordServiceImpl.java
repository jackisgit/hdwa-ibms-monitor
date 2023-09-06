package com.redxun.monitor.core.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.redxun.common.base.db.BaseDao;
import com.redxun.common.base.db.BaseService;
import com.redxun.common.base.entity.JsonResult;
import com.redxun.common.service.impl.SuperServiceImpl;
import com.redxun.monitor.core.dto.HandoverRecordDTO;
import com.redxun.monitor.core.entity.HandoverRecord;
import com.redxun.monitor.core.entity.ShiftTypeConfig;
import com.redxun.monitor.core.mapper.HandoverRecordMapper;
import com.redxun.monitor.util.ConvertUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
* [交接班记录表]业务服务类
*/
@Service
public class HandoverRecordServiceImpl extends SuperServiceImpl<HandoverRecordMapper, HandoverRecord> implements BaseService<HandoverRecord> {

    @Resource
    private HandoverRecordMapper handoverRecordMapper;

    @Autowired
    private ShiftTypeConfigServiceImpl shiftTypeConfigService;

    @Override
    public BaseDao<HandoverRecord> getRepository() {
        return handoverRecordMapper;
    }

    public JsonResult<HandoverRecordDTO> queryHandoverRecord(HandoverRecordDTO handoverRecordDto) {
        IPage<HandoverRecord> memberPage = new Page<>(handoverRecordDto.getPage(), handoverRecordDto.getSize(), true);
        QueryWrapper<HandoverRecord> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq(StringUtils.isNotEmpty(handoverRecordDto.getProjectId()),"PROJECT_ID_",handoverRecordDto.getProjectId())
        .eq(StringUtils.isNotEmpty(handoverRecordDto.getHandoverState()),"HANDOVER_STATE_",handoverRecordDto.getHandoverState())
        .eq(StringUtils.isNotEmpty(handoverRecordDto.getHandoverPersonId()),"HANDOVER_PERSON_ID_",handoverRecordDto.getHandoverPersonId())
        .eq(StringUtils.isNotEmpty(handoverRecordDto.getShiftType()),"SHIFT_TYPE_",handoverRecordDto.getShiftType())
        .eq(StringUtils.isNotEmpty(handoverRecordDto.getHandoverShiftId()),"HANDOVER_SHIFT_ID_",handoverRecordDto.getHandoverShiftId())
        .eq(StringUtils.isNotEmpty(handoverRecordDto.getRecipientId()),"RECIPIENT_ID_",handoverRecordDto.getRecipientId())
        .orderByAsc("HANDOVER_TIME_")
        .like(StringUtils.isNotEmpty(handoverRecordDto.getHandoverContent()), "HANDOVER_CONTENT_",handoverRecordDto.getHandoverContent());
        if (!Objects.isNull(handoverRecordDto.getStartTime()) && !Objects.isNull(handoverRecordDto.getEndTime())) {
            queryWrapper.between("HANDOVER_TIME_", handoverRecordDto.getStartTime(), handoverRecordDto.getEndTime());
        }
        IPage<HandoverRecord> handoverRecordIPage = handoverRecordMapper.selectPage(memberPage, queryWrapper);
        IPage<HandoverRecordDTO> handoverShiftDTOIPage = ConvertUtil.pageVo(handoverRecordIPage, HandoverRecordDTO.class);
        ShiftTypeConfig shiftType = new ShiftTypeConfig();
        shiftType.setProjectId(handoverRecordDto.getProjectId());
        Map<String, String> data = shiftTypeConfigService.queryShiftTypeConfigMap(shiftType);
        Map<String, String> HandoverShiftStateMap = new HashMap<>();
        //:0-待接班；1-已接班
        HandoverShiftStateMap.put("0", "待接班");
        HandoverShiftStateMap.put("1", "接班成功");
        handoverShiftDTOIPage.getRecords().forEach(handoverRecord -> {
            handoverRecord.setShiftName(data.get(handoverRecord.getHandoverShiftId()));
            handoverRecord.setHandoverState(HandoverShiftStateMap.get(handoverRecord.getHandoverState()));
        });
        return JsonResult.Success().setData(handoverShiftDTOIPage);
    }

    public JsonResult<HandoverRecordDTO> saveHandoverRecord(HandoverRecordDTO handoverRecordDto) {
        HandoverRecord handoverRecord = new HandoverRecord();
        BeanUtils.copyProperties(handoverRecordDto, handoverRecord);
        if (StringUtils.isNotEmpty(handoverRecordDto.getHandoverPersonId())){
            //TODO 通过万信ID获取用户信息查出用户姓名
        }
        handoverRecord.setHandoverState("0");
        handoverRecord.setHandoverTime(new Date());
        try {
            handoverRecordMapper.insert(handoverRecord);
        }catch (Exception e){
            return JsonResult.Fail("交班失败");
        }
        return JsonResult.Success().setData("交班成功");
    }

    public JsonResult<HandoverRecordDTO> updateHandoverRecord(HandoverRecordDTO handoverRecord) {
        return null;
    }
}
