package com.yelink.dfscommon.dto;

import com.yelink.dfscommon.common.sort.BasePageDTO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;


/**
 * @author idea
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class OrderTypeItemSelectDTO extends BasePageDTO {

    private String businessTypeCode;

    /**
     * 是否启用
     */
    private Boolean enable;

}
