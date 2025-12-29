package com.yelink.dfs.open.v2.model.dto;

import com.yelink.dfscommon.entity.dfs.SysTeamEntity;
import com.yelink.dfscommon.utils.JacksonUtil;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author AI Assistant
 * @description 班组新增或更新DTO（通用）
 * 说明：使用班组编号作为更新条件，如果班组编号已存在则更新，不存在则新增
 * @Date 2025-08-19
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "班组新增或更新DTO")
public class TeamInsertOrUpdateDTO {

    /**
     * 班组编号
     */
    @Schema(description = "班组编号", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "班组编号不能为空")
    private String teamCode;

    /**
     * 班组名称
     */
    @Schema(description = "班组名称", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "班组名称不能为空")
    private String teamName;

    /**
     * 班组类型名称（如：仓管、生管、生产、质检、维修、设备维护）
     */
    @Schema(description = "班组类型名称", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "班组类型名称不能为空")
    private String teamTypeName;

    /**
     * 班组长账号
     */
    @Schema(description = "班组长账号")
    private String leaderName;

    /**
     * 是否支持维修
     */
    @Schema(description = "是否支持维修")
    private Boolean isScheme;

    /**
     * 维修方案id
     */
    @Schema(description = "维修方案id")
    private Integer schemeId;

    /**
     * 备注
     */
    @Schema(description = "备注")
    private String remark;

    /**
     * 转换为实体类
     * 注意：需要通过Spring容器获取TeamTypeDefService来转换类型名称为ID
     */
    public SysTeamEntity convertToEntity() {
        SysTeamEntity entity = JacksonUtil.convertObject(this, SysTeamEntity.class);
        // 注意：这里不设置teamType，需要在Service层通过teamTypeName查找对应的ID
        entity.setTeamType(null);
        return entity;
    }
}
