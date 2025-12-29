package com.yelink.dfs.entity.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author zengzhengfu
 * @Date 2021-03-02 12:09
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ManageInstanceDTO {

    private static final long serialVersionUID = 1L;

    /**
     * 类型
     * area--厂区
     * grid--车间
     * line--产线
     * facility--工位
     */
    private String type;
    /**
     * 实例id
     */
    private Integer id;

    /**
     * 名称
     */
    private String name;

    /**
     * 所绑定的看板eui
     */
    private String boardEui;


}
