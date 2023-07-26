
/**
 * <pre>
 *
 * 描述：通用数据字典表实体类定义
 * 表:w_config_dictionary
 * 作者：cgd
 * 邮箱:
 * 日期:2023-07-24 16:37:08
 * 版权：万达
 * </pre>
 */
package com.redxun.monitor.core.vo;

import lombok.Data;

import java.util.List;


@Data
public class UserInfoVo {

    private String deptName;
    private String fullName;
    private String userId;
    private String account;
    private String companyId;
    private List<String> roles;

}



