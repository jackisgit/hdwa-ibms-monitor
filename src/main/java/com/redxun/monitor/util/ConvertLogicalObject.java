package com.redxun.monitor.util;


import com.redxun.monitor.core.dto.LogicalObjectInfoDTO;
import com.redxun.monitor.core.entity.LogicalObjectInfo;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;
import java.util.List;

/**
 * @description: dto和bean转换工具类
 */
@Mapper(componentModel = "spring")
public interface ConvertLogicalObject {

    ConvertLogicalObject INSTANCE = Mappers.getMapper(ConvertLogicalObject.class);

    /**
     * @description bean转换为dto
     * @param: bean 实体对象
     */
    LogicalObjectInfoDTO convert2DTO(LogicalObjectInfo bean);

    /**
     * @description bean转换为dto
     * @param: beanList 实体对象
     */
    List<LogicalObjectInfoDTO> convert2DTOList(List<LogicalObjectInfo> beanList);

}