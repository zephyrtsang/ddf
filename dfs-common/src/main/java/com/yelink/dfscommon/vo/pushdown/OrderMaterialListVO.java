package com.yelink.dfscommon.vo.pushdown;

import com.yelink.dfscommon.dto.dfs.BomVO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * 单据物料行列表回显VO,
 *
 * @author zwq
 * @Date 2024/7/8 11:32
 */
@Data
@ToString
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class OrderMaterialListVO {

    /**
     * 源单单据物料行id
     */
    private Integer sourceOrderMaterialId;

    /**
     * 源单单据编号
     */
    private String sourceOrderNumber;

    /**
     * 物料编码
     */
    private String materialCode;

    /**
     * 物料名称
     */
    private String materialName;
    /**
     * 单位
     */
    private String comp;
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
    private Double planQuantity;

    /**
     * bom对象，用于按BOM下推到各个单据使用
     */
    private BomVO bomVO;

    /**
     * 下推数量
     */
    private Double pushDownQuantity;

    /**
     * 本次下推数量
     */
    private Double thisPushDownQuantity;

    /**
     * 下推次数
     */
    private Integer pushDownTimes;

    /**
     * 下推状态
     */
    private String pushDownStatusName;

    /**
     * 是否勾选
     */
    private Boolean isChoose;

    /**
     * 业务主体编码
     */
    private String businessUnitCode;

    /**
     * 业务主体名称
     */
    private String businessUnitName;

    /**
     * 异常描述
     */
    private String abnormalRemark;

    /**
     * 源单据业务类型下的单据类型
     */
    private String orderType;

    /**
     * 源单据业务类型
     */
    private String businessType;

    /**
     * 单据类型名称
     */
    private String orderTypeName;

    /**
     * 工艺工序id
     */
    private String craftProcedureId;


}
