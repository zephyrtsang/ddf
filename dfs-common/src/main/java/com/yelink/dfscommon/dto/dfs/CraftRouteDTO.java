package com.yelink.dfscommon.dto.dfs;


import com.yelink.dfscommon.entity.dfs.CraftProcedureEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Collection;
import java.util.List;

/**
 * @author zhuang
 * @description 工艺路线对象
 * @Date 2021/6/8
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class CraftRouteDTO {
    /**
     * 工艺路线数据
     */
    @Schema(description = "工艺路线数据")
    private Collection<CraftRouteVO> data;
    /**
     * 工艺工序数据
     */
    @Schema(description = "工艺工序数据")
    private List<CraftProcedureEntity> tree;
}
