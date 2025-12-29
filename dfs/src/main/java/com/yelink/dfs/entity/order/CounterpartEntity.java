package com.yelink.dfs.entity.order;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @description: 用户和对接人绑定关系
 * @author: shenzm
 * @time: 2022/11/1
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Builder
public class CounterpartEntity {

    private Integer id;
    /**
     * 对接人类型
     */
    private String type;
    private Integer userId;
    private String nickName;
    private String userName;
    private String departmentId;
    private String departmentName;
    private String mobile;



}
