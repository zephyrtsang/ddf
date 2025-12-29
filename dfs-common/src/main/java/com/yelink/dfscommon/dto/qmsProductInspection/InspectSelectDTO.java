package com.yelink.dfscommon.dto.qmsProductInspection;

import com.yelink.dfscommon.dto.CommMaterialEntitySelectDTO;
import com.yelink.dfscommon.dto.CommSelectPageDTO;
import com.yelink.dfscommon.dto.dfs.MaterialSkuSelectDTO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author sunwu
 * @Date 2024/5/31 17:14
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class InspectSelectDTO extends CommSelectPageDTO {
    /**
     * 展示形式，order：单据；material：物料
     */
    private String showType;

    private String inspectCode;

    private List<String> inspectCodes;

    private Integer status;
    /**
     * 状态
     */
    private List<Integer> statues;

    private String type;
    /**
     * 检验类型
     */
    private List<String> types;

    /**
     * 关联单据类型
     */
    private String relateDocumentType;

    private List<String> relateDocumentTypes;

    /**
     * 关联单据
     */
    private String relateDocumentCode;

    private List<String> relateDocumentCodes;
    /**
     * 关联批次
     */
    private String relateBarCode;
    /**
     * 创建时间 yyyy-MM-dd HH:mm:ss
     */
    private String createStartTime;
    /**
     * 创建时间 yyyy-MM-dd HH:mm:ss
     */
    private String createEndTime;

    /**
     * 检验结果,1合格、0不合格
     */
    private Integer checkResult;

    /**
     * 供应商名称
     */
    private String supplierName;

    /**
     * 物料字段
     */
    private CommMaterialEntitySelectDTO materialFields;
    /**
     * 物料特征参数
     */
    protected List<MaterialSkuSelectDTO> materialSkus;

    /**
     * 关联分录明细的id
     */
    private List<Integer> relatedMaterialIds;
}
