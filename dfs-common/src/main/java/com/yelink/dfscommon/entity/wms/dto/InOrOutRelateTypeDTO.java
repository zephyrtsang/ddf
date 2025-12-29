package com.yelink.dfscommon.entity.wms.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author yejiarun
 * @date 2021/4/10 11:28
 */
@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class InOrOutRelateTypeDTO {
    private String typeCode;
    private String typeName;
}
