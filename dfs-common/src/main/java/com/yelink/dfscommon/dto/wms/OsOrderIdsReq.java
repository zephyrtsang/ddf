package com.yelink.dfscommon.dto.wms;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Schema
public class OsOrderIdsReq {
    @Schema(description = "订单ID")
    private List<Long> ids;
}