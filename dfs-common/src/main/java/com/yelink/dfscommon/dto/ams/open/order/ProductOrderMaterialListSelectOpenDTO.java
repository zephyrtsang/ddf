package com.yelink.dfscommon.dto.ams.open.order;

import com.yelink.dfscommon.common.sort.BaseSortPageDTO;
import com.yelink.dfscommon.common.sort.SortField;
import com.yelink.dfscommon.constant.dfs.order.OrderStateEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * 销售订单查询条件
 *
 * @author sunwu
 * @Date 2022/8/24 15:20
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ProductOrderMaterialListSelectOpenDTO extends BaseSortPageDTO {

    /**
     * 状态
     * {@link OrderStateEnum}
     */
    @Schema(description = "状态  1-创建 2-生效 3-完成 4-关闭 5-取消")
    private Integer state;
    /**
     * 状态(可选多个状态，逗号分割)
     */
    @Schema(description = "状态(可选多个状态，逗号分割)")
    private String states;

    /**
     * 创建时间
     */
    @SortField(column = "create_time")
    @Schema(description = "创建时间，可对该字段排序（create_time）")
    private Date createTime;

    /**
     * 更新时间
     */
    @SortField(column = "update_time")
    @Schema(description = "更新时间，可对该字段排序（update_time）")
    private Date updateTime;

    /**
     * 关联单据类型
     */
    @Schema(description = "关联单据类型")
    private String relateType;

    /**
     * 关联单据编号
     */
    @Schema(description = "关联单据编号")
    private String relateNumber;



    /**
     * 生产订单用料清单编号
     */
    @Schema(description = "生产订单用料清单编号")
    private String materialListCode;

}
