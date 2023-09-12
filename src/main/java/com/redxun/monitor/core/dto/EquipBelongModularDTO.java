package com.redxun.monitor.core.dto;


import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.annotation.JSONField;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.io.Serializable;

/**
 * @Description:
 * @Author:liurs
 * @Data:
 * @Version: 设备所属模块
 */
@Data
@NoArgsConstructor
public class EquipBelongModularDTO  implements Serializable {


    //对象id
    private String id;

    //名称
    private String name;

    //本地编码
    private String localId;

    //本地名称
    private String localName;

    //对象类
    private String classCode;

    //对象类型
    private String objType;

    //WD 慧云平台 没有localId和localName
    @JSONField(name="wD_huiyunbendimingcheng")
    private String wdhuiyunbendimingcheng;

    //WD 慧云平台 没有localId和localName
    //WD本地编码
    @JSONField(name="wD_huiyunbendibianma")
    private String wdHuiyunbendibianma;

    //ibms显示编码
    private String ibmsxianshibianma;

    //ibms显示名称
    private String ibmsxianshimingcheng;

    //集团编码
    private String groupCode;


    //设备id
    private String equipId;

    //项目id
    private String projectId;

    //所属模块 id
    private String belongModularId;

    //所属模块名称
    private String belongModularName;

    //所属模块编码
    private String belongModularCode;

    //所属配电箱id
    private String belongPowerBoxId;

    //所属配电箱名称
    private String belongPowerBoxName;

    //所属配电箱编码
    private String belongPowerBoxCode;

    //楼层id
    private String floorId;

    //楼层code
    private String floorCode;

    //楼层name
    private String floorName;


    public String getIbmsxianshimingcheng() {
        String localName = null;
        if ("WD".equals(groupCode) && StrUtil.isNotBlank(wdhuiyunbendimingcheng)) {
            localName = wdhuiyunbendimingcheng;
        } else if (StrUtil.isNotBlank(ibmsxianshimingcheng)) {
            localName = ibmsxianshimingcheng;
        } else {
            localName = this.localName;
        }
        return localName;
    }

    public String getIbmsxianshibianma() {
        String localId = null;
        if ("WD".equals(groupCode) && StrUtil.isNotBlank(wdHuiyunbendibianma)) {
            localId = wdHuiyunbendibianma;
        } else if (StrUtil.isNotBlank(ibmsxianshibianma)) {
            localId = ibmsxianshibianma;
        } else {
            localId = this.localId;
        }
        return localId;
    }

}
