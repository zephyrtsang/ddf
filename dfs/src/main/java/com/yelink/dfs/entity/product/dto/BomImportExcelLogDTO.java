package com.yelink.dfs.entity.product.dto;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfscommon.utils.DateUtil;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.springframework.beans.BeanUtils;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * @author zm   BOM日志
 * @Date 2023/3/2 14:49
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class BomImportExcelLogDTO {


    /**
     * bom编号
     */
    @ExcelProperty(value = "BOM编号*")
    private String bomNum;
    /**
     * 物料编码*
     */
    @ExcelProperty(value = "物料编码*")
    private String materialCode;

    /**
     * BOM物料特征参数
     */
    @ExcelProperty(value = "BOM物料特征参数")
    private String auxiliaryAttrValues;

    /**
     * 物料编码特征参数
     */
    @ExcelIgnore
    private String valueIds;


    @ExcelIgnore
    private Integer skuId;

    /**
     * BOM版本*
     */
    @ExcelProperty(value = "BOM版本*")
    private String version;

    /**
     * updateTime
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @ExcelProperty(value = "updateTime")
    private Date updateTime;

    /**
     * 工艺
     */
    @ExcelProperty(value = "工艺")
    private String craftCode;

    /**
     *编制人姓名
     */
    @ExcelProperty(value = "编制人姓名")
    private String editorName;

    /**
     *编制人
     */
    @ExcelIgnore
    private String editor;

    /**
     * 审批人姓名
     */
    @ExcelProperty(value = "审批人姓名")
    private String approverName;

    /**
     * 审批人
     */
    @ExcelIgnore
    private String approver;

    /**
     * 备注
     */
    @ExcelProperty(value = "备注")
    private String bomDescribe;
    /**
     * 状态
     */
    @ExcelIgnore
    private Integer state;

    /**
     * 状态名称
     */
    @ExcelProperty(value = "状态*")
    private String stateName;


    /**
     * 校验是否通过
     */
    @ExcelIgnore
    private Boolean verifyPass;

    @ExcelIgnore
    private List<BomMaterialImportDTO> sonMaterialList;


    /**
     * 子物料编码*
     */
    @ExcelProperty(value = "子物料编码*")
    private String code;


    /**
     * 子物料特征参数
     */
    @ExcelProperty(value = "子物料特征参数")
    private String childSkuName;

    /**
     * 子物料特征参数
     */
    @ExcelIgnore
    private Integer childSkuId;

    /**
     * 子物料BOM子项类型
     */
    @ExcelIgnore
    private String bomTypeName;

    /**
     * 子物料BOM子项类型*
     */
    @ExcelProperty(value = "子物料BOM子项类型")
    private String bomType;

    /**
     * 子物料用量：分子
     */
    @ExcelProperty(value = "子物料用量：分子")
    private Double num;

    /**
     * 子物料用量：分母
     */
    @ExcelProperty(value = "子物料用量：分母")
    private Double number;

    /**
     * 子物料固定损耗
     */
    @ExcelProperty(value = "子物料固定损耗")
    private Double fixedDamage;

    /**
     * 替代方案编码
     */
    @ExcelProperty(value = "替代方案编码")
    private String replaceMaterialCodes;

    /**
     * 被替代的普通件物料编码
     */
    @ExcelProperty(value = "被替代的普通件物料编码")
    private String replaceMaterialCode;

    /**
     * 被替代的普通件特征参数
     */
    @ExcelProperty(value = "被替代的普通件特征参数")
    private String replaceMaterialSkuNames;

    /**
     * 替代方案编码id
     *
     */
    @ExcelIgnore
    private String replaceMaterialIds;

    /**
     * 子物料行备注
     */
    @ExcelProperty(value = "子物料行备注")
    private  String remark;

    @ExcelProperty(value = "主数据校验结果")
    private String importResult;

    @ExcelProperty(value = "子物料行校验结果")
    private String importResult1;

    public static List<BomImportExcelLogDTO> getImportLogs(List<BomImportExcelDTO> bomImportExcelDTOS) {
        List<BomImportExcelLogDTO> bomImportExcelDTOSUpload= new ArrayList<>();
        for (BomImportExcelDTO bomImportExcelDTO : bomImportExcelDTOS) {
            for (BomMaterialImportDTO bomMaterialImportDTO : bomImportExcelDTO.getSonMaterialList()) {
                BomImportExcelLogDTO build = BomImportExcelLogDTO.builder().build();
                //多次copyProperties只会保存最后一次数据，前面的都会被覆盖
                BeanUtils.copyProperties(bomMaterialImportDTO, build);
                build.setBomNum(bomImportExcelDTO.getBomNum());
                build.setMaterialCode(bomImportExcelDTO.getMaterialCode());
                build.setAuxiliaryAttrValues(bomImportExcelDTO.getAuxiliaryAttrValues());
                build.setVersion(bomImportExcelDTO.getVersion());
//                build.setUpdateTime(DateUtil.parse(bomImportExcelDTO.getUpdateTime(), DateUtil.DATETIME_FORMAT));
                build.setUpdateTime(bomImportExcelDTO.getUpdateTime());
                build.setCraftCode(bomImportExcelDTO.getCraftCode());
                build.setEditorName(bomImportExcelDTO.getEditorName());
                build.setApproverName(bomImportExcelDTO.getApproverName());
                build.setBomDescribe(bomImportExcelDTO.getBomDescribe());
                build.setStateName(bomImportExcelDTO.getStateName());
                build.setImportResult(bomImportExcelDTO.getImportResult());
                build.setImportResult1(bomMaterialImportDTO.getImportResult1());
                build.setReplaceMaterialCodes(bomMaterialImportDTO.getReplaceSchemeCodes());
                build.setReplaceMaterialCode(bomMaterialImportDTO.getReplaceMaterialCode());
                build.setReplaceMaterialSkuNames(bomMaterialImportDTO.getReplaceMaterialSkuNames());
                bomImportExcelDTOSUpload.add(build);
            }
        }
        return bomImportExcelDTOSUpload;
    }
}
