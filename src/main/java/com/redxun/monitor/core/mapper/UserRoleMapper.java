package com.redxun.monitor.core.mapper;

import com.redxun.monitor.core.entity.UserRole;
import org.apache.ibatis.annotations.Mapper;
import com.redxun.common.base.db.BaseDao;

/**
* w_user_role数据库访问层
*/
@Mapper
public interface UserRoleMapper extends BaseDao<UserRole> {

}
