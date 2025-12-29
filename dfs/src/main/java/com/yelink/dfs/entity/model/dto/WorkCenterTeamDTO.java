package com.yelink.dfs.entity.model.dto;

import com.yelink.dfscommon.entity.dfs.SysTeamEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @Description: 工作中心可选班组实体
 * @Author: zhuang
 * @Date: 2022/3/3
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WorkCenterTeamDTO {

    /**
     * 班组类型编码
     */
    @Schema(description = "班组类型id")
    private Integer id;

    /**
     * 班组类型名称
     */
    @Schema(description = "班组类型名称")
    private String name;

    /**
     * 可选班组
     */
    @Schema(description = "可选班组")
    private List<SysTeamEntity> teamEntities;


}
