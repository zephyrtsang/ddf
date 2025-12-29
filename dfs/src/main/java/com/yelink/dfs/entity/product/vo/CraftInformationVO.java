package com.yelink.dfs.entity.product.vo;

import com.yelink.dfs.entity.product.CraftEntity;
import com.yelink.dfs.entity.product.CraftProcedureEntity;
import com.yelink.oplog.annotation.OpLogField;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.util.List;

/**
 * @ClassName: CraftInformationVO
 * @Description: 工艺信息VO --- 仅供日志使用
 * @Author: XXY
 * @Date: 2025/12/12 17:54
 */

@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class CraftInformationVO {

    /**
     * 工艺基本信息
     */
    @Schema(description = "工艺基本信息")
    @OpLogField(name = "工艺基本信息")
    private CraftEntity craftEntity;

    /**
     * 工序列表
     */
    @Schema(description = "工序列表")
    @OpLogField(name = "关联的工艺工序列表")
    private List<CraftProcedureEntity> craftProcedureEntities;

}
