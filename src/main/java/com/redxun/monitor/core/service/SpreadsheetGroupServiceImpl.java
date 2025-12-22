
package com.redxun.monitor.core.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.redxun.common.base.db.BaseDao;
import com.redxun.common.base.db.BaseService;
import com.redxun.common.base.entity.JsonResult;
import com.redxun.common.service.impl.SuperServiceImpl;
import com.redxun.core.util.common.StringUtils;
import com.redxun.monitor.core.entity.SpreadsheetGroup;
import com.redxun.monitor.core.entity.SpreadsheetInfo;
import com.redxun.monitor.core.mapper.SpreadsheetGroupMapper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * [合规报表-报表分组]业务服务类
 */
@Service
public class SpreadsheetGroupServiceImpl extends SuperServiceImpl<SpreadsheetGroupMapper, SpreadsheetGroup> implements BaseService<SpreadsheetGroup> {

    @Resource
    private SpreadsheetGroupMapper spreadsheetGroupMapper;

    @Resource
    private SpreadsheetInfoServiceImpl spreadsheetInfoService;

    @Override
    public BaseDao<SpreadsheetGroup> getRepository() {
        return spreadsheetGroupMapper;
    }

    /**
     * 新增
     *
     * @param spreadsheetGroup
     * @return
     */
    public JsonResult<?> add(SpreadsheetGroup spreadsheetGroup) {
        //查询最大序号
        SpreadsheetGroup maxSort = this.getOne(
                new QueryWrapper<SpreadsheetGroup>()
                        .lambda()
                        .eq(SpreadsheetGroup::getProjectId, spreadsheetGroup.getProjectId())
                        .orderByDesc(SpreadsheetGroup::getSort).last("limit 1"));

        if (StringUtils.isEmpty(spreadsheetGroup.getParentId())) {
            spreadsheetGroup.setParentId("0");
        }
        if (StringUtils.isEmpty(spreadsheetGroup.getName())) {
            spreadsheetGroup.setName("未命名分组");
        }
        spreadsheetGroup.setSort(maxSort == null ? 1 : maxSort.getSort() + 1);
        this.save(spreadsheetGroup);
        return JsonResult.Success();
    }

    /**
     * 修改分组
     *
     * @param spreadsheetGroup
     * @return
     */
    public JsonResult<?> updateGroup(SpreadsheetGroup spreadsheetGroup) {
        this.updateById(spreadsheetGroup);
        return JsonResult.Success();
    }

    /**
     * 删除分组
     *
     * @param id
     * @return
     */
    public JsonResult<?> delete(String id) {
        SpreadsheetGroup spreadsheetGroup = this.getById(id);
        if (spreadsheetGroup == null) {
            return JsonResult.Fail("分组不存在");
        }
        //查询下级有无数据
        int count = this.count(new QueryWrapper<SpreadsheetGroup>()
                .lambda()
                .eq(SpreadsheetGroup::getParentId, spreadsheetGroup.getId())
        );
        if (count > 0) {
            return JsonResult.Fail("请先删除下级分组");
        }
        this.removeById(id);
        return JsonResult.Success();
    }

    /**
     * 查询分组列表
     *
     * @param projectId
     * @return
     */
    public JsonResult<?> list(String projectId) {
        List<SpreadsheetGroup> list = this.list(
                new QueryWrapper<SpreadsheetGroup>()
                        .lambda()
                        .select(SpreadsheetGroup::getId, SpreadsheetGroup::getName, SpreadsheetGroup::getParentId, SpreadsheetGroup::getProjectId)
                        .eq(SpreadsheetGroup::getParentId, "0")
                        .eq(SpreadsheetGroup::getProjectId, projectId)
                        .orderByAsc(SpreadsheetGroup::getSort)
        );

        // 查询分组下的报表数量
        List<Map<String, Object>> listCount = spreadsheetInfoService.listMaps(
                new QueryWrapper<SpreadsheetInfo>()
                        .select("GROUP_ID_ as groupId, count(*) as count")
                        .lambda()
                        .eq(SpreadsheetInfo::getProjectId, projectId)
                        .groupBy(SpreadsheetInfo::getGroupId)
        );

        // 转 Map
        Map<String, Integer> countMap = listCount.stream()
                .collect(Collectors.toMap(
                        m -> String.valueOf(m.get("groupId")),
                        m -> ((Number) m.get("count")).intValue()
                ));

        for (SpreadsheetGroup spreadsheetGroup : list) {
            // 父分组 count
            spreadsheetGroup.setCount(
                    countMap.getOrDefault(spreadsheetGroup.getId(), 0)
            );

            // 子分组
            List<SpreadsheetGroup> childrenList = this.list(
                    new QueryWrapper<SpreadsheetGroup>()
                            .lambda()
                            .select(SpreadsheetGroup::getId, SpreadsheetGroup::getName,
                                    SpreadsheetGroup::getParentId, SpreadsheetGroup::getProjectId)
                            .eq(SpreadsheetGroup::getParentId, spreadsheetGroup.getId())
                            .orderByAsc(SpreadsheetGroup::getSort)
            );

            for (SpreadsheetGroup children : childrenList) {
                children.setCount(
                        countMap.getOrDefault(children.getId(), 0)
                );
            }
            spreadsheetGroup.setChildren(childrenList);
        }
        return new JsonResult<>().setData(list);
    }

}
