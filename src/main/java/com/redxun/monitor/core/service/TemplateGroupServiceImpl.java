
package com.redxun.monitor.core.service;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.redxun.common.base.db.BaseDao;
import com.redxun.common.base.db.BaseService;
import com.redxun.common.tool.IdGenerator;
import com.redxun.common.service.impl.SuperServiceImpl;
import com.redxun.monitor.core.entity.TemplateGroup;
import com.redxun.monitor.core.mapper.TemplateGroupMapper;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.Resource;

/**
* [数据分析-模版分组]业务服务类
*/
@Service
public class TemplateGroupServiceImpl extends SuperServiceImpl<TemplateGroupMapper, TemplateGroup> implements BaseService<TemplateGroup> {

    @Resource
    private TemplateGroupMapper templateGroupMapper;

    @Override
    public BaseDao<TemplateGroup> getRepository() {
        return templateGroupMapper;
    }

}
