package com.yelink.dfscommon.dto.common.config;

import com.baomidou.mybatisplus.annotation.TableField;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;

/**
 * @author sunwu
 * @Date 2022/11/1 15:12
 */
@Builder
@Data
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class FieldMappingSelectDTO implements Serializable {

    /**
     * 上游单据类型
     */
    @Schema(description = "上游单据类型", requiredMode = Schema.RequiredMode.REQUIRED)
    @TableField(value = "upstream_order_type")
    private String upstreamOrderType;

    /**
     * 下游单据类型
     */
    @Schema(description = "下游单据类型", requiredMode = Schema.RequiredMode.REQUIRED)
    @TableField(value = "downstream_order_type")
    private String downstreamOrderType;

}
