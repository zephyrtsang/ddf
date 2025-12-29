package com.yelink.dfs.entity.user.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @Description:调用精制创建用户返回的实体类
 * @Author: SQ
 * @Date: 2021/12/30 19:30
 * @Version:1.0
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class CreateRspDTO {

    private String userId;
    private String userName;
    private String organizationId;
    private String imUserName;
}
