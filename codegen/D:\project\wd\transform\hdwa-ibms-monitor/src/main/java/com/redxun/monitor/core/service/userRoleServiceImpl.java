
package com.redxun.monitor.core.service;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.redxun.common.base.db.BaseDao;
import com.redxun.common.base.db.BaseService;
import com.redxun.common.tool.IdGenerator;
import com.redxun.common.service.impl.SuperServiceImpl;
import com.redxun.monitor.core.entity.UserRole;
import com.redxun.monitor.core.mapper.UserRoleMapper;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.Resource;

/**
* [w_user_role]业务服务类
*/
@Service
public class UserRoleServiceImpl extends SuperServiceImpl<UserRoleMapper, UserRole> implements BaseService<UserRole> {

    @Resource
    private UserRoleMapper userRoleMapper;

    @Override
    public BaseDao<UserRole> getRepository() {
        return userRoleMapper;
    }

}
