package com.yelink.dfscommon.dto.pushdown.item;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author idea
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class PushDownTreeUpdateDTO {

    /**
     * id
     */
    private Integer id;

    /**
     * 类型编码
     */
    private String typeCode;

    /**
     * 编码
     */
    private String code;

    /**
     * 名称
     */
    private String name;

    /**
     * appId
     */
    private String appId;

    /**
     * 前端路由
     */
    private String url;

    /**
     * 描述
     */
    private String description;

}
