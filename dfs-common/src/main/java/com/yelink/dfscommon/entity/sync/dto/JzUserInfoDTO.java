package com.yelink.dfscommon.entity.sync.dto;

import com.alibaba.fastjson.JSONObject;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class JzUserInfoDTO {
    private static final long serialVersionUID = 1L;

    private JSONObject attributes;
    private String email;
    private Boolean enabled;
    private String loginName;
    private String nickName;
    private String phone;
    private List<String> realmRoles;
    private String smartCardNumber;
    private String userId;

    private String avatarUrl;
    private String createdAt;

}
