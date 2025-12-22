
package com.redxun.monitor.core.service;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.redxun.common.base.db.BaseDao;
import com.redxun.common.base.db.BaseService;
import com.redxun.common.base.entity.JsonResult;
import com.redxun.common.service.impl.SuperServiceImpl;
import com.redxun.core.constant.alarm.CommonConstant;
import com.redxun.core.entity.DmpInParam;
import com.redxun.core.feign.DmpFeignClient;
import com.redxun.core.util.common.StringUtils;
import com.redxun.monitor.core.dto.FloorTreeDTO;
import com.redxun.monitor.core.dto.SpreadsheetObjectDTO;
import com.redxun.monitor.core.entity.SpreadsheetInfo;
import com.redxun.monitor.core.mapper.SpreadsheetInfoMapper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;

/**
 * [合规报表-报表信息]业务服务类
 */
@Service
public class SpreadsheetInfoServiceImpl extends SuperServiceImpl<SpreadsheetInfoMapper, SpreadsheetInfo> implements BaseService<SpreadsheetInfo> {

    @Resource
    private SpreadsheetInfoMapper spreadsheetInfoMapper;

    @Resource
    private DmpFeignClient dmpFeignClient;

    @Override
    public BaseDao<SpreadsheetInfo> getRepository() {
        return spreadsheetInfoMapper;
    }

    /**
     * 查询报表列表
     *
     * @param spreadsheetInfo
     * @return
     */
    public JsonResult<?> listData(SpreadsheetInfo spreadsheetInfo) {
        List<SpreadsheetInfo> list = this.list(
                new QueryWrapper<SpreadsheetInfo>()
                        .lambda()
                        .select(SpreadsheetInfo::getId, SpreadsheetInfo::getName, SpreadsheetInfo::getQueryTimeStart, SpreadsheetInfo::getQueryTimeEnd)
                        .eq(SpreadsheetInfo::getProjectId, spreadsheetInfo.getProjectId())
                        .eq(SpreadsheetInfo::getGroupId, spreadsheetInfo.getGroupId())
                        .like(StringUtils.isNotEmpty(spreadsheetInfo.getName()), SpreadsheetInfo::getName, spreadsheetInfo.getName())
                        .eq(StringUtils.isNotEmpty(spreadsheetInfo.getType()), SpreadsheetInfo::getType, spreadsheetInfo.getType())
                        .eq(StringUtils.isNotEmpty(spreadsheetInfo.getQueryType()), SpreadsheetInfo::getQueryType, spreadsheetInfo.getQueryType())
                        .eq(StringUtils.isNotEmpty(spreadsheetInfo.getQueryTimeStart()), SpreadsheetInfo::getQueryTimeStart, spreadsheetInfo.getQueryTimeStart())
        );
        return new JsonResult<>().setData(list);
    }

    /**
     * 新增报表
     *
     * @param spreadsheetInfo
     * @return
     */
    public JsonResult<?> add(SpreadsheetInfo spreadsheetInfo) {
        //查询最大序号
        SpreadsheetInfo maxSort = this.getOne(
                new QueryWrapper<SpreadsheetInfo>()
                        .lambda()
                        .eq(SpreadsheetInfo::getProjectId, spreadsheetInfo.getProjectId())
                        .orderByDesc(SpreadsheetInfo::getSort).last("limit 1"));
        spreadsheetInfo.setSort(maxSort == null ? 1 : maxSort.getSort() + 1);
        this.save(spreadsheetInfo);
        return JsonResult.Success();
    }

    /**
     * 修改报表
     *
     * @param spreadsheetInfo
     * @return
     */
    public JsonResult<?> updateSpreadsheetInfo(SpreadsheetInfo spreadsheetInfo) {
        SpreadsheetInfo spreadsheetInfo1 = this.getById(spreadsheetInfo.getId());
        if (spreadsheetInfo1 == null) {
            return JsonResult.Fail("数据不存在");
        }
        return new JsonResult<>().setData(this.updateById(spreadsheetInfo));
    }

    /**
     * 删除报表
     *
     * @param id
     * @return
     */
    public JsonResult<?> delete(String id) {
        SpreadsheetInfo spreadsheetInfo = this.getById(id);
        if (spreadsheetInfo == null) {
            return JsonResult.Fail("数据不存在");
        }
        return new JsonResult<>().setData(this.removeById(id));
    }

    /**
     * 复制报表
     *
     * @param id
     * @return
     */
    public JsonResult<?> copy(String id) {
        SpreadsheetInfo spreadsheetInfo = this.getById(id);
        if (spreadsheetInfo == null) {
            return JsonResult.Fail("数据不存在");
        }
        SpreadsheetInfo maxSort = this.getOne(
                new QueryWrapper<SpreadsheetInfo>()
                        .lambda()
                        .eq(SpreadsheetInfo::getProjectId, spreadsheetInfo.getProjectId())
                        .orderByDesc(SpreadsheetInfo::getSort).last("limit 1"));
        spreadsheetInfo.setSort(maxSort == null ? 1 : maxSort.getSort() + 1);
        spreadsheetInfo.setId(null);
        spreadsheetInfo.setCreateTime(null);
        spreadsheetInfo.setUpdateTime(null);
        return new JsonResult<>().setData(this.save(spreadsheetInfo));
    }

    /**
     * 查询楼层下的对象列表
     *
     * @return
     */
    public JsonResult<?> queryObjectListByFloor(Map<String, String> params) {

        // ================== 1. 查询楼层 ==================
        DmpInParam dmpInParam = new DmpInParam();
        dmpInParam.setProjectId(params.get(CommonConstant.PROJECT_ID));

        JSONObject condition = new JSONObject();
        JSONObject subCondition = new JSONObject();
        subCondition.put(CommonConstant.OBJ_TYPE, CommonConstant.FLOOR);
        condition.put(CommonConstant.CRITERIA, subCondition);
        dmpInParam.setCondition(condition);

        JSONArray floorArray = dmpFeignClient
                .listObjectDataFeign(dmpInParam)
                .getData();

        // 楼层 Map：floorId -> FloorTreeDTO
        Map<String, FloorTreeDTO> floorMap = new HashMap<>();

        if (floorArray != null) {
            for (int i = 0; i < floorArray.size(); i++) {
                JSONObject src = floorArray.getJSONObject(i);

                FloorTreeDTO floor = new FloorTreeDTO();
                floor.setId(src.getString(CommonConstant.ID));
                floor.setLocalName(src.getString(CommonConstant.LOCAL_NAME));
                floor.setSn(src.getInteger(CommonConstant.sn));

                floorMap.put(floor.getId(), floor);
            }
        }

        // ================== 2. 查询设备 ==================
        dmpInParam = new DmpInParam();
        dmpInParam.setProjectId(params.get(CommonConstant.PROJECT_ID));

        condition = new JSONObject();
        subCondition = new JSONObject();
        subCondition.put(CommonConstant.IBMS_SCENE_CODE, params.get(CommonConstant.IBMS_SCENE_CODE));
        subCondition.put(CommonConstant.IBMS_CLASS_CODE, params.get(CommonConstant.IBMS_CLASS_CODE));
        condition.put(CommonConstant.CRITERIA, subCondition);
        dmpInParam.setCondition(condition);

        JSONArray equipArray = dmpFeignClient
                .listObjectDataFeign(dmpInParam)
                .getData();

        if (equipArray != null) {
            for (int i = 0; i < equipArray.size(); i++) {
                JSONObject src = equipArray.getJSONObject(i);

                String floorId = src.getString(CommonConstant.FLOOR_ID);
                FloorTreeDTO floor = floorMap.get(floorId);
                if (floor == null) {
                    continue;
                }

                SpreadsheetObjectDTO device = new SpreadsheetObjectDTO();
                device.setId(src.getString(CommonConstant.ID));
                device.setLocalName(src.getString(CommonConstant.LOCAL_NAME));
                device.setIbmsSceneCode(src.getString(CommonConstant.IBMS_SCENE_CODE));
                device.setIbmsClassCode(src.getString(CommonConstant.IBMS_CLASS_CODE));
                device.setClassCode(src.getString(CommonConstant.CLASS_CODE));
                device.setClassName(src.getString(CommonConstant.ALIAS_NAME));
                device.setLocalId(src.getString(CommonConstant.LOCAL_ID));
                device.setProjectId(src.getString(CommonConstant.PROJECT_ID));
                device.setSort2(src.getInteger(CommonConstant.SORT_2));

                floor.getDevices().add(device);
            }
        }

        // ================== 3. 排序 ==================
        List<FloorTreeDTO> result = new ArrayList<>(floorMap.values());

        // 楼层排序
        result.sort(Comparator.comparing(FloorTreeDTO::getSn));

        // 设备排序
        result.forEach(f ->
                f.getDevices().sort(Comparator.comparing(SpreadsheetObjectDTO::getSort2))
        );

        return new JsonResult<>().setData(result);
    }

}
