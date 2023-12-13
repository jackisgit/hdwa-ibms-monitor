package com.redxun.monitor.core.dao;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.redxun.monitor.core.entity.ZktRole;
import com.redxun.monitor.core.mapper.ZktRoleMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

/**
 * zkt角色 数据DAO
 *
 * @author wenjie
 */
@Slf4j
@Repository
public class ZktRoleDao extends ServiceImpl<ZktRoleMapper, ZktRole> {

}