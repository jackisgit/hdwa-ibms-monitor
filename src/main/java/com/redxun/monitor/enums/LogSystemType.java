package com.redxun.monitor.enums;

import cn.hutool.core.util.StrUtil;

public enum LogSystemType {

    sys("系统整体"),
    user("用户管理"),
    modelmanagement("模式管理"),
    hadnover("交接班"),
    exportFile("导出文件"),
    alarmprocess("报警处理"),
    sceneswitching("场景切换"),
    alarmdefinition("报警配置"),
    modelbinding("模式绑定"),
    connectionstatus("通讯状态"),
    control("远程控制"),
    todo("待办事项"),
    modelchange("模式切换"),
    BJGL("报警管理"),
    SPGL("视频管理"),
    SZDQH("手自动切换"),
    ZHSKTCSSD("组合式空调机组参数设定"),
    XFJCSSD("新风机组参数设定"),
    DZKTCSSD("吊装式空调机组参数设定"),
    FJPGCSSD("风机盘管参数设定"),
    SFJCSSD("送风机参数设定"),
    PFJCSSD("排风机参数设定"),
    QDPFCSSD("穹顶排风参数设定"),
    RFMCSSD("热风幕参数设定"),
    DTZHJZCSSD("单台组合机组参数设定"),
    DTXFJZCSSD("单台新风机组参数设定"),
    DTDZJZCSSD("单台吊装式空调机组参数设定"),
    DTFJPGCSSD("单台风机盘管参数设定"),
    DTSFJCSSD("单台送风机参数设定"),
    DTPFJCSSD("单台排风机参数设定"),
    DTQDPFCSSD("单台穹顶排风参数设定"),
    DTRFMCSSD("单台热风幕参数设定"),
    CBFKZ("撤布防控制"),
    SDYX("手动运行"),
    FZKZ("分组控制"),
    HLKZ("回路控制"),
    YXMSQH("运行模式切换"),
    QTCSSZ("启停参数设置"),
    FMKGKZ("阀门开关控制"),
    LYQKCSSZ("冷源群控参数设置"),
    XZBJDY("新增报警定义"),
    BJBJDY("编辑报警定义"),
    BJLXGL("报警类型隔离"),
    BJLXHF("报警类型恢复"),
    BJDYGL("报警定义隔离"),
    BJDYHF("报警定义恢复"),
    JIAOBAN("交班"),
    JIEBAN("接班"),
    KBD("开闭店"),
    QXXG("权限修改"),
    JSXZ("角色新增"),
    JSXG("角色修改"),
    JSSC("角色删除"),
    XZYH("新增用户"),
    SCYH("删除用户"),
    PZMS("配置模式"),
    SCMS("删除模式"),
    PZRL("配置日历"),
    XGRL("修改日历"),
    QXRL("取消日历"),
    SZLJBZ("设置逻辑编组"),
    XGLJBZ("修改逻辑编组"),
    SCLJBZ("删除逻辑编组"),
    SJSZ("时间设置"),
    ZDYX("自动运行"),
    QTFK("启停反馈"),
    KMFK("开门反馈"),
    CBFFK("扯布防反馈");

    private final String typeName;

    LogSystemType(String typeName) {
        this.typeName = typeName;
    }

    public String getTypeName() {
        return typeName;
    }

    public static String getTextByCode(String code) {
        if (StrUtil.isBlank(code)) {
            return StrUtil.EMPTY;
        }
        for (LogSystemType  logSystemType : LogSystemType.values()) {
            if (logSystemType.name().equals(code)) {
                return logSystemType.getTypeName();
            }
        }
        return StrUtil.EMPTY;
    }
}
