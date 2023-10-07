package com.redxun.monitor.core.mapper;

import com.redxun.monitor.core.entity.UserRole;
import com.redxun.monitor.core.vo.ProjectInfoVO;
import org.apache.ibatis.annotations.Mapper;
import com.redxun.common.base.db.BaseDao;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
* w_user_role数据库访问层
*/
@Mapper
public interface UserRoleMapper extends BaseDao<UserRole> {

    List<ProjectInfoVO> getProjectByUserId(@Param("userId") String userId);
}
