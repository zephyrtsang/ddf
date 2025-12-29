package com.yelink.dfscommon.dto.ams.open.order;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author zengzhengfu
 * @Date 2021-03-26 18:33
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class MaterialListCodeDetailDTO {

    /**
     * 生产工单用料清单编号
     */
    @Schema(description = "生产工单用料清单编号", requiredMode = Schema.RequiredMode.REQUIRED)
    private String materialListCode;


}




