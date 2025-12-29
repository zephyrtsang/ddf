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
public class AbstractPushDownItemEditDTO {

    @NotNull
    private Integer id;
    @NotNull
    private String name;
    private String url;

    /**
     * 是否启用
     */
    @Schema(description = "是否启用")
    @NotNull
    private Boolean enable;

    private String description;

    @JsonIgnore
    private OrderPushDownItemEntity item;

    @JsonIgnore
    private PushDownItemTypeEnum type;

}
