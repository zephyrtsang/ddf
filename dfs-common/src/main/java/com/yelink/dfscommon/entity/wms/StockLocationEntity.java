package com.yelink.dfscommon.entity.wms;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * 库位定义
 *
 * @author Chensn
 * @Date 2022-03-18 12:33
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class StockLocationEntity extends Model<StockLocationEntity> {


    /**
     * 库位id
     */
    @Schema(description = "库位id")
    private Integer id;

    /**
     * 库位编号
     */
    @Schema(description = "库位编号")
    private String stockLocationNum;

    /**
     * 库位名称
     */
    @Schema(description = "库位名称")
    private String stockLocationName;

    /**
     * 库房编号
     */
    @Schema(description = "库房编号")
    @TableField(value = "stock_warehouse_num")
    private String stockWarehouseNum;

    /**
     * 库房名称
     */
    @Schema(description = "库房名称")
    private String stockWarehouseName;

    /**
     * 备注
     */
    @Schema(description = "备注")
    private String remark;

    /**
     * 状态 1 创建 2生效 3完成 4关闭 5取消
     */
    @Schema(description = "状态 1 创建 2生效 3完成 4关闭 5取消")
    private Integer state;

    /**
     * 审批状态
     */
    @Schema(description = "审批状态")
    private Integer approveState;

    /**
     * 审批状态名称
     */
    @Schema(description = "审批状态名称")
    private String approveStateName;

    /**
     * 审批人
     */
    @Schema(description = "审批人")
    private String approveBy;

    /**
     * 审批人名称
     */
    @Schema(description = "审批人名称")
    private String approveName;


    /**
     * 实际审批人
     */
    @Schema(description = "实际审批人")
    private String actualApprover;

    /**
     * 实际审批人名字
     */
    @Schema(description = "实际审批人名字")
    private String actualApproverName;

    /**
     * 实际审批时间
     */
    @Schema(description = "实际审批时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date actualApproveTime;

    /**
     * 创建人
     */
    @Schema(description = "创建人")
    private String createBy;

    /**
     * 创建人名称
     */
    @Schema(description = "创建人名称")
    private String createName;


    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /**
     * 状态
     */
    @Schema(description = "状态")
    private String stateName;

    /**
     * 审批意见
     */
    @Schema(description = "审批意见")
    private String approvalSuggestion;

    @Schema(description = "货架编号")
    private String goodsShelvesNum;


    @Schema(description = "货架名称")
    private String goodsShelvesName;

    /**
     * 库位灯编号
     */
    @Schema(description = "库位灯编号")
    private String locationLightNum;


    public class Insert {
    }

    public class Update {
    }
}
