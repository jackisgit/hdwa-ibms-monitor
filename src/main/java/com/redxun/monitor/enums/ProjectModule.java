package com.redxun.monitor.enums;

import cn.hutool.core.util.StrUtil;

public enum ProjectModule {

    lzqk("冷源系统"),
    ktmd("空调末端"),
    jsxt("给水系统"),
    psxt("排水系统"),
    xfsxt("消防水系统"),
    gypd("配电监控"),
    led("LED大屏"),
    ddc("DDC"),
    lsjc("漏水监测"),
    lcpd("楼层配电"),
    xfgl("消防管理"),
    spjk("视频监控"),
    mjgl("门禁管理"),
    fdxt("防盗系统"),
    dtxt("电梯系统"),
    dzxg("电子巡更"),
    hjpz("环境品质"),
    ggzm("公共照明"),
    yjzm("夜景照明"),
    klxt("客流管理"),
    tcxt("停车管理"),
    bjyy("背景音乐"),
    zwy("植物园"),
    fkgl("访客管理"),
    lzbh("冷源百货"),
    general("通用"),
    shop("开闭店自检"),
    alarmdefinition("报警定义"),
    permission("权限管理"),
    modelmanagement("模式管理"),
    hadnover("交接班"),
    reportforms("报表管理"),
    systemlog("运行日志"),
    zhaoming("照明"),
    alarmtowork("报警转工单"),
    videoMonitor("视频监控"),
    calendar("系统日历");

    private final String typeName;

    ProjectModule(String typeName) {
        this.typeName = typeName;
    }

    public String getTypeName() {
        return typeName;
    }

    public static String getTextByCode(String code) {
        if (StrUtil.isBlank(code)) {
            return StrUtil.EMPTY;
        }
        for (ProjectModule  projectModule : ProjectModule.values()) {
            if (projectModule.name().equals(code)) {
                return projectModule.getTypeName();
            }
        }
        return StrUtil.EMPTY;
    }

}
