package com.redxun.monitor.util;

import com.redxun.monitor.core.dto.LogicalGroupingDTO;
import com.redxun.monitor.core.entity.LogicalGrouping;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * @description: dto和bean转换工具类
 */
@Mapper(componentModel = "spring")
public interface ConvertLogicalGrouping {

    ConvertLogicalGrouping INSTANCE = Mappers.getMapper(ConvertLogicalGrouping.class);

    /**
     * @description bean转换为dto
     * @param: bean 实体对象
     */
    LogicalGroupingDTO convert2DTO(LogicalGrouping bean);

    /**
     * @description bean转换为dto
     * @param: beanList 实体对象
     */
    List<LogicalGroupingDTO> convert2DTOList(List<LogicalGrouping> beanList);

}