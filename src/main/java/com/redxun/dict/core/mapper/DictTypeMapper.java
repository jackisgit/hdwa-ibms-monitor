package com.redxun.dict.core.mapper;

import com.redxun.dict.core.entity.DictType;
import org.apache.ibatis.annotations.Mapper;
import com.redxun.common.base.db.BaseDao;

/**
* 字典类型数据库访问层
*/
@Mapper
public interface DictTypeMapper extends BaseDao<DictType> {

}
