package com.yelink.dfs.entity.common;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * 工艺工序的版本变更记录
 *
 * @author idea*/
@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class VersionChangeCraftProcedureDTO {

    /**
     * 关联的id
     */
    private Integer craftProcedureId;

    /**
     * 描述: 后面会用到
     */
    private String description;

    private String editor;
}
