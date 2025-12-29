package com.yelink.dfscommon.dto.dfs.push;

import com.yelink.dfscommon.common.unit.config.UnitColumn;
import com.yelink.dfscommon.common.unit.config.UnitFormatColumn;
import com.yelink.dfscommon.dto.dfs.BomVO;
import com.yelink.dfscommon.dto.dfs.TimeDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.ToString;

/**
 * 源单据下推物料行列表回显VO,
 *
 * @author zwq
 * @Date 2024/7/8 11:32
 */
@Data
@ToString
public class SourceOrderPushDownMaterialListVO {

    /**
     * 源单单据物料行id
     */
    private Integer sourceOrderMaterialId;

    /**
     * 源单单据id
     */
    private String sourceOrderId;
    /**
     * 源单单据id
     */
    private String sourceOrderIds;


    /**
     * 源单单据编号
     */
    private String sourceOrderNumber;

    /**
     * 物料编码
     */
    @UnitColumn
    private String materialCode;


    /**
     * 物料名称
     */
    private String materialName;

    /**
     * 业务主体编码
     */
    @Schema(description = "业务主体编码")
    private String businessUnitCode;
    /**
     * 业务主体名称
     */
    @Schema(description = "业务主体名称")
    private String businessUnitName;
    /**
     * 产品类型
     */
    private Integer materialType;
    /**
     * 特征参数skuId
     */
    private Integer skuId;

    /**
     * 计划数量(下游单据应该生成的计划数量)
     */
    @UnitFormatColumn
    private Double planQuantity;

    /**
     * 下推数量
     */
    @UnitFormatColumn
    private Double pushDownQuantity;

    /**
     * 本次下推数量
     */
    @UnitFormatColumn
    private Double thisPushDownQuantity;

    /**
     * 下推状态
     */
    private String pushDownStatusName;

    /**
     * 是否勾选
     */
    private Boolean isChoose;

    private String prefixDetail;

    /**
     * 工艺id
     */
    private Integer craftId;

    /**
     * 计划时间对象
     */
    private TimeDTO timeDTO;

    /**
     * id(一些需要特殊逻辑处理传递的id，作为唯一标识)
     */
    private Integer id;

    /**
     * 工序日计划下推传递的工艺工序id
     */
    private String craftProcedureId;

    /**
     * bom对象，用于按BOM下推到各个单据使用
     */
    private BomVO bomVO;


}
