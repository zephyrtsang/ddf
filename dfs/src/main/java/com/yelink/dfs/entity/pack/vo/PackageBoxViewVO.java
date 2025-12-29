package com.yelink.dfs.entity.pack.vo;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfs.entity.pack.PackageBoxMacSnRelationEntity;
import lombok.Builder;
import lombok.Data;
import lombok.ToString;

import java.util.Date;
import java.util.List;

/**
 * @author sunwu
 * @Date 2023/5/16 12:08
 */
@Data
@Builder
@ToString
public class PackageBoxViewVO {
    @ExcelIgnore
    private Integer boxId;
    @ExcelProperty(value = "本层级包装成品码")
    private String boxNumber;
    @ExcelProperty(value = "生产工单")
    private String workOrderNumber;
    @ExcelProperty(value = "包装物料编码")
    private String packageMaterialCode;
    @ExcelProperty(value = "包装物料名称")
    private String packageMaterialName;
    @ExcelProperty(value = "被包装物料编码")
    private String materialCode;
    @ExcelProperty(value = "被包装物料名称")
    private String materialName;
    @ExcelProperty(value = "生产订单")
    private String productOrderNumber;
    /**
     * 包装层级
     */
    @ExcelProperty(value = "包装层级")
    private Integer level;
    //@ExcelProperty(value = "容器名称")
    //private String containerName;
    @ExcelProperty(value = "包装系数")
    private Double packageFactor;
    /**
     * 本层级实际包装产品数量
     */
    @ExcelProperty(value = "本层级实际包装产品数量")
    private Integer actualPackageQuality;
    /**
     * 内部总生产品数量
     */
    @ExcelProperty(value = "内部总生产品数量")
    private Integer totalInternalProductionQuality;
    @ExcelProperty(value = "操作时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /**
     * 关联类型
     */
    @ExcelIgnore
    private String relateType;

    /**
     * 关联类型名称
     */
    @ExcelIgnore
    private String relateTypeName;

    /**
     * 下级包装成品码, 即本盒被放到哪一个盒子里面
     */
    @ExcelIgnore
    private String putIntoBoxNumber;
    /**
     * 包装关联层级关系
     */
    @ExcelIgnore
    private PackageBoxLevelVO packageBoxLevel;

    /**
     * 状态名称
     */
    @ExcelProperty(value = "包装状态")
    private String stateName;

    /**
     * 本层总包装系数
     */
    @ExcelIgnore
    private Double levelTotalPackageFactor;

    /**
     * 内部产品关联批次
     */
    @ExcelIgnore
    private String internalRelationBatch;

    /**
     * 创建人
     */
    @ExcelIgnore
    private String createBy;

    /**
     * 创建人名称
     */
    @ExcelIgnore
    private String createByName;

    /**
     * 是否已打印
     */
    @ExcelIgnore
    private Boolean isPrint;

    /**
     * 外箱打印时间
     */
    @ExcelIgnore
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date printBoxTime;

    @Data
    @Builder
    public static class PackageBoxLevelVO {
        private Integer boxId;
        private String boxNumber;
        private Integer level;
        private String containerName;
        private List<PackageBoxMacSnRelationEntity> relations;

        private List<PackageBoxLevelVO> subPackageBoxLevels;
    }
}
