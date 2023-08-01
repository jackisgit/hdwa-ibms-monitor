
package com.redxun.monitor.core.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.redxun.common.base.entity.JsonResult;
import com.redxun.monitor.core.dto.EquipListRequestDTO;
import com.redxun.monitor.core.dto.ReportFormDataDto;
import com.redxun.monitor.core.entity.ReportFormCommon;
import com.redxun.monitor.core.mapper.ReportFormCommonMapper;
import com.redxun.monitor.core.model.EquipListModel;
import com.redxun.monitor.util.IotDBUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
* [常用报表]业务服务类
*/
@Service
public class ReportFormCommonServiceImpl extends ServiceImpl<ReportFormCommonMapper, ReportFormCommon> {

    @Autowired
    private IotDBUtil iotDBUtil;

    /**
     * @description: 查询常用报表
     * @param: projectId
     * @param: projectCode
     * @author LiuRS
     * @date: 2023/8/1 10:45
     */
    public JsonResult<ReportFormCommon> queryReportFormCommon(String projectId, String projectCode) {
        QueryWrapper<ReportFormCommon> queryWrapper = new QueryWrapper();
        queryWrapper.eq("PROJECT_ID_", projectId).or().eq("PROJECT_ID_", "0");
        queryWrapper.eq("GROUP_CODE_", projectCode);
        List<ReportFormCommon> reportFormCommons = getBaseMapper().selectList(queryWrapper);
        return JsonResult.Success().setData(reportFormCommons);
    }

    /**
     * @description: 通过设备类型-查询设备
     * @param: projectId
     * @param: projectCode
     * @author LiuRS
     * @date: 2023/8/1 10:45
     */
    public JsonResult<EquipListModel> queryEquipListByClassCode(EquipListRequestDTO requestDto) {
        //调用设备查询接口 返回设备信息列表
        //TODO
        //		{
        //			"classCode":"ACATAH",
        //			"wdCode":"AHU",
        //			"updateApp":"datacenter",
        //			"updateTime":1688522886000,
        //			"createApp":"datacenter",
        //			"grouping":1,
        //			"localId":"1",
        //			"virtualInfoCodes":[],
        //			"valid":1,
        //			"createTime":1665734236000,
        //			"name":"F10-组合式空调机组",
        //			"id":"Eq11010500019be1af26b6db4e4ea58e9287212b178b",
        //			"projectId":"Pj2102110210",
        //			"objType":"equipment"
        //		}
        String ibmsClassCode = requestDto.getIbmsClassCode();
        String ibmsSceneCode = requestDto.getIbmsSceneCode();
        List<String> classCodeList = new ArrayList<>();
        EquipListModel model = new EquipListModel();
        model.setClassCode("ACATAH");
        model.setWdCode("AHU");
        model.setName("F10-组合式空调机组");
        model.setObjectId("Eq11010500019be1af26b6db4e4ea58e9287212b178b");
        model.setProjectId("Pj2102110210");
        List<EquipListModel> result = new ArrayList<>();
        result.add(model);
        return JsonResult.Success().setData(result);
    }


    /**
     * @description: 获取设备报表数据
     * @param: equipListRequestDto
     * @return:
     * @author LiuRS
     * @date: 2023/8/1 15:18
     */
    public JsonResult<EquipListModel> queryReportFormData(ReportFormDataDto equipListRequestDto) {
        //首先根本classCode获取点位信息
        //查询iotdb获取数据
        //查询历史数据
        String period = equipListRequestDto.getPeriod();
        List<Map<String, String>> list;
        try {
            //注释原来查询逻辑
            String querySql = "";
            if (StringUtils.isNotEmpty(period) && period.equals("all")) {
                querySql = iotDBUtil.assemblingQuerySql(equipListRequestDto);
                list = iotDBUtil.queryData(querySql, equipListRequestDto);
            } else {
                querySql = iotDBUtil.assemblingGroupByQuerySql(equipListRequestDto);
                list = iotDBUtil.queryGroupByData(querySql, equipListRequestDto);
            }
        } catch (Exception e) {

        }
        return null;
    }
}
