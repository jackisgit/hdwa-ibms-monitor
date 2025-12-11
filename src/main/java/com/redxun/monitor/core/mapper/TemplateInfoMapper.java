package com.redxun.monitor.core.mapper;

import com.redxun.common.base.db.BaseDao;
import com.redxun.monitor.core.entity.TemplateInfo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Update;

/**
 * 数据分析-模版信息数据库访问层
 */
@Mapper
public interface TemplateInfoMapper extends BaseDao<TemplateInfo> {

    /**
     * 批量更新模版分组ID
     *
     * @param id
     */
    void updateGroupId(Integer id);

}
