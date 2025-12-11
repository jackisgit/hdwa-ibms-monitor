
package com.redxun.monitor.core.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.redxun.common.base.db.BaseDao;
import com.redxun.common.base.db.BaseService;
import com.redxun.common.base.entity.JsonResult;
import com.redxun.common.service.impl.SuperServiceImpl;
import com.redxun.monitor.core.entity.TemplateGroup;
import com.redxun.monitor.core.mapper.TemplateGroupMapper;
import com.redxun.monitor.core.mapper.TemplateInfoMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.RequestBody;

import javax.annotation.Resource;

/**
 * [数据分析-模版分组]业务服务类
 */
@Service
public class TemplateGroupServiceImpl extends SuperServiceImpl<TemplateGroupMapper, TemplateGroup> implements BaseService<TemplateGroup> {

    @Resource
    private TemplateGroupMapper templateGroupMapper;

    @Resource
    private TemplateInfoMapper templateInfoMapper;

    @Override
    public BaseDao<TemplateGroup> getRepository() {
        return templateGroupMapper;
    }


    /**
     * 新增分组
     *
     * @param templateGroup
     * @return
     */
    public JsonResult<?> addGroup(TemplateGroup templateGroup) {
        //查询最大排序号
        TemplateGroup maxSort = this.getOne(new QueryWrapper<TemplateGroup>().
                lambda()
                .and(wrapper -> wrapper
                        .eq(TemplateGroup::getProjectId, "0")
                        .or()
                        .eq(TemplateGroup::getProjectId, templateGroup.getProjectId())
                )
                .orderByDesc(TemplateGroup::getSort).last("limit 1"));
        templateGroup.setSort(maxSort == null ? 1 : maxSort.getSort() + 1);
        this.save(templateGroup);
        return new JsonResult<>().setData("新增成功");
    }

    /**
     * 修改分组
     *
     * @param templateGroup
     * @return
     */
    public JsonResult<?> updateGroup(@RequestBody TemplateGroup templateGroup) {
        if (templateGroup.getId() != null) {
            TemplateGroup getOne = this.getOne(new QueryWrapper<TemplateGroup>().lambda().eq(TemplateGroup::getId, templateGroup.getId()));
            if (!getOne.getProjectId().equals(templateGroup.getProjectId())) {
                return JsonResult.getErrorResult("修改失败！只能修改本项目分组");
            }
        }
        this.update(templateGroup);
        return new JsonResult<>().setData("修改成功");
    }


    /**
     * 删除分组
     *
     * @param templateGroup
     * @return
     */
    @Transactional(rollbackFor = Exception.class)
    public JsonResult<?> deleteGroup(TemplateGroup templateGroup) {
        TemplateGroup getOne = this.getById(templateGroup.getId());
        if (!getOne.getProjectId().equals(templateGroup.getProjectId())) {
            return JsonResult.getErrorResult("删除失败！只能删除本项目分组");
        }
        this.removeById(getOne.getId());
        //模版信息中的模版分组id设置为null
        templateInfoMapper.updateGroupId(getOne.getId());
        return JsonResult.getSuccessResult("删除成功");
    }

}
