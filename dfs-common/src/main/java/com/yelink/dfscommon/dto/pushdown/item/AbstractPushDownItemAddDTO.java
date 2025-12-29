package com.yelink.dfscommon.dto.pushdown.item;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.yelink.dfscommon.constant.dfs.pushdown.PushDownItemTypeEnum;
import com.yelink.dfscommon.entity.dfs.OrderPushDownItemEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.ToString;

/**
 * @author idea
 */
@Data
@ToString
public class AbstractPushDownItemAddDTO {

    @NotNull
    @Schema(description = "树所在的节点路径", requiredMode = Schema.RequiredMode.REQUIRED)
    private String configPath;
    @NotNull
    @Schema(description = "规则类型，代码自动赋值，不必填写")
    private PushDownItemTypeEnum type;
    @NotNull
    @Schema(description = "名称", requiredMode = Schema.RequiredMode.REQUIRED)
    private String name;
    @Schema(description = "前端路由")
    private String url;
    /**
     * 实例类型
     */
    @Schema(description = "下推类型")
    private String instanceType;

    @Schema(description = "描述")
    private String description;

    @JsonIgnore
    private OrderPushDownItemEntity item;

}
