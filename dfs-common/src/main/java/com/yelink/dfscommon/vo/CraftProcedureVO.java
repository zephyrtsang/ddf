package com.yelink.dfscommon.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * 工艺工序
 * @author idea
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class CraftProcedureVO {

    private Integer id;

    /**
     * 工艺ID
     */
    private Integer craftId;

    /**
     * 工序ID
     */
    private Integer procedureId;

    /**
     * 工位类型
     */
    private String facType;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 更新时间
     */
    private Date updateTime;


}
