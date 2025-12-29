package com.yelink.dfscommon.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;


/**
 * @Description:
 * @Author: zengzhengfu
 * @Date: 2024/9/26
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class SyncUserInfoDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    private boolean assignAdmin;
    private Object attributes;
    private String email;
    private Boolean enabled;
    private String nickName;
    private String phone;
    private String smartCardNumber;
    private String userId;
    private String validTime;

}
