package com.redxun.monitor.core.vo;

import lombok.Data;

import java.util.List;


@Data
public class UserInfoVO {

    private String deptName;
    private String fullName;
    private String userId;
    private String account;
    private String companyId;
    private List<String> roles;

}



