package com.yelink.dfscommon.dto.wms;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 出入库关联单据查询对象
 * @author zhuang
 * @return
 */
@Schema
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RelatedOrderSelectDTO {

    /**
     * 关联单据号
     */
    private String relateOrderNumber;
    /**
     * 多个关联单据号
     */
    private String relateOrderNumbers;
    /**
     * 出入库类型
     */
    private String inOrOutType;
    /**
     * 关联单据类型
     */
    private String orderType;

}
