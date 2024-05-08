package com.redxun.monitor.core.model;

import com.alibaba.fastjson.JSONObject;
import lombok.Data;
import java.io.Serializable;

/**
 * @description: 设备点位信息参数
 * @author LiuRS
 * @date: 2023/8/8 10:53
 */
@Data
public class PointInfoModel implements Serializable {


    /***
     * 信息点编码,同类型下唯一
     */
    private String code;

    /***
     * 信息点名称
     */
    private String name;

    /***
     * 信息点别编码,同类型下唯一
     */
    private String aliasCode;

    /***
     * 信息点别名
     */
    private String aliasName;

    /***
     * 类型编码
     */
    private String classCode;

    /***
     * 字典级别:平台级 common,集团级 group,项目级 project
     */
    private String type;

    /***
     * 集团 id, type=group 或 type=project 时该字段为集团 id,否则为"0"
     */
    private String groupCode;

    /***
     *集团 id, type=project 时该字段为项目 id,否则为"0"
     */
    private String projectId;

    /***
     * 一级标签
     */
    private String firstTag;

    /***
     * 二级标签
     */
    private String secondTag;

    /***
     * 单位
     */
    private String unit;

    /***
     * 优先级
     */
    private String priority;

    /***
     * 输入方式
     */
    private String inputMode;

    /***
     * 数据类型
     */
    private String dataType;

    /***
     * 是否复数
     */
    private String isMultiple;

    /***
     * 是否区间
     */
    private String isRegion;

    /***
     * 数据格式
     */
    private String formatter;

    /***
     * 子分类标记:是否可以按此信息点进行子分类替换,同一类型下目前只支持一个子分类信息点
     */
    private String subFlag;

    /***
     * 数据源取值范围/枚举值清单等,根据 dataType 有不同的内容
     */
    private Object[] dataSource;

    /***
     * 备注
     */
    private String note;

    /***
     * 排序
     */
    private String sort;

    @Override
    public String toString() {
        return JSONObject.toJSONString(this);
    }
}
