package com.redxun.monitor.core.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import java.util.List;

/**
 * @author cgd
 * @date 2023年10月25日 9:11 AM
 */
@Data
public class MenuDto {

    private String id;
    //    private String appId;
    private String name;
    private String menuKey;
    //    private String showType;
//    private String menuType;
    @JsonIgnore
    private List<MenuDto> children;
    private Integer isControl = 0;
}
