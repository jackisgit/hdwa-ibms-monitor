package com.redxun.monitor.core.dto;


import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;
import java.io.Serializable;
import java.time.LocalDateTime;


@Data
@Accessors(chain = true)
public class UserDto implements Serializable {
    private static final long serialVersionUID = 859310702899010677L;

    private String pkId;

    private String userNo;

    private String fullName;

    private String positionId;

    private String positionName;

    private String mobile;

}
