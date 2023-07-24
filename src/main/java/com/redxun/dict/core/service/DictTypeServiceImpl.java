
package com.redxun.dict.core.service;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.redxun.common.base.db.BaseDao;
import com.redxun.common.base.db.BaseService;
import com.redxun.common.tool.IdGenerator;
import com.redxun.common.service.impl.SuperServiceImpl;
import com.redxun.dict.core.entity.DictType;
import com.redxun.dict.core.mapper.DictTypeMapper;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.Resource;

/**
* [字典类型]业务服务类
*/
@Service
public class DictTypeServiceImpl extends SuperServiceImpl<DictTypeMapper, DictType> implements BaseService<DictType> {

    @Resource
    private DictTypeMapper dictTypeMapper;

    @Override
    public BaseDao<DictType> getRepository() {
        return dictTypeMapper;
    }

}
