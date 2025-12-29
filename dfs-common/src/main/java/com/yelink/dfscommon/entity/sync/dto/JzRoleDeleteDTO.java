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
public class JzRoleDeleteDTO {

    private String roleName;
    private String tag;

}
