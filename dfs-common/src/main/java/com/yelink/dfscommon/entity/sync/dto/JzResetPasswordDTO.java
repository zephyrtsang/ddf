package com.yelink.dfscommon.entity.sync.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class JzResetPasswordDTO {
    private static final long serialVersionUID = 1L;

    private String password;
    private String userId;

}
