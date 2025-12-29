package com.yelink.dfs.service.impl.product.dto;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;


/**
 * @author
 * @Date 2021/11/3 21:51
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class CraftProcedureExcelDTO {

    @ExcelProperty(value = "工艺编码*")
    private String originCode;
    @ExcelIgnore
    private String craftCode;
    @ExcelIgnore
    private Integer craftId;

    @ExcelProperty(value = "工艺名称*")
    private String craftName;
    /**
     * 版本号
     */
    @ExcelProperty(value = "工艺版本号*")
    private String version;
    /**
     * 状态
     */
    @ExcelProperty(value = "状态*")
    private String stateName;
    @ExcelIgnore
    private Integer state;
    /**
     * 旧状态为生效
     */
    @ExcelIgnore
    private Boolean oldStateReleased;

    @ExcelProperty(value = "工艺描述")
    private String craftDesc;
    /**
     * 类型
     */
    @ExcelProperty(value = "工艺类型")
    private String typeName;
    @ExcelIgnore
    private String type;

    @ExcelProperty(value = "工序控制")
    private String procedureControllerCheckStr;
    @ExcelIgnore
    private Boolean procedureControllerCheck;

    /**
     * 编制人
     */
    @ExcelProperty(value = "编制人")
    private String editorName;
    @ExcelIgnore
    private String editor;

    @ExcelProperty(value = "物料编码*")
    private String materialCode;
    @ExcelIgnore
    private Integer materialId;

    @ExcelProperty(value = "物料名称")
    private String materialName;


    /**
     * 工序编号
     */
    @ExcelProperty(value = "工序编号")
    private String procedureCode;
    /**
     * 工序id
     */
    @ExcelIgnore
    private Integer procedureId;
    @ExcelIgnore
    private String alias;

    @ExcelIgnore
    private Integer craftProcedureId;

    /**
     * line、team、device
     */
    @ExcelIgnore
    private String basicUnitType;
    /**
     * 工序名称
     */
    @ExcelProperty(value = "工序名称*")
    private String procedureName;
    /**
     * 工序别名
     */
    @ExcelProperty(value = "工序别名")
    private String procedureAlias;
    /**
     * 序列代号
     */
    @ExcelProperty(value = "序列代号")
    private String serialNumber;
    /**
     * “*”表示这个工序为首工序
     * 上级序列代号
     */
    @ExcelProperty(value = "上级序列代号")
    private String superSerialNumber;

    /**
     * 程序内为处理上下级工序的标识
     */
    @ExcelIgnore
    private String index;
    /**
     * 上级序列代号
     */
    @ExcelIgnore
    private String supIndexs;
    @ExcelIgnore
    private String supProcedureNames;
    /**
     * 下级序列代号
     */
    @ExcelIgnore
    private String nextIndexs;

    /**
     * 工序关联的制造单元类型
     */
    @ExcelProperty(value = "制造单元类型")
    private String lineModelName;
    @ExcelIgnore
    private String lineModelId;
    /**
     * 工位类型
     */
    @ExcelProperty(value = "工位类型")
    private String facModelName;
    @ExcelIgnore
    private String facModelId;
    /**
     * 工作中心
     */
    @ExcelProperty(value = "工作中心")
    private String workCenterNames;
    @ExcelIgnore
    private String workCenterIds;

    /**
     * 是否为委外工序
     * 0：否、1：完全、2：部分
     */
    @ExcelProperty(value = "是否为委外工序")
    private String isOutsourcingStr;
    @ExcelIgnore
    private Integer isOutsourcing;
    /**
     * 委外供应商名称
     */
    @ExcelProperty(value = "委外供应商名称")
    private String outsourcingSupplierNames;
    /**
     * 委外供应商编号
     */
    @ExcelIgnore
    private String outsourcingSupplierCodes;

    /**
     * 是否为检验工序
     */
    @ExcelProperty(value = "是否为检验工序")
    private String isInspectionOperationStr;
    @ExcelIgnore
    private Boolean isInspectionOperation;

    /**
     * 是否为质检工序
     */
    @ExcelProperty(value = "是否为质检工序")
    private String isQualityProcessStr;
    @ExcelIgnore
    private Boolean isQualityProcess;

    /**
     * 是否为维修工序
     */
    @ExcelProperty(value = "是否为维修工序")
    private String isMaintenanceProcedureStr;
    @ExcelIgnore
    private Boolean isMaintenanceProcedure;

    @ExcelProperty(value = "质检方案名称")
    private String defectSchemeName;
    @ExcelIgnore
    private Integer defectSchemeId;

    @ExcelProperty(value = "维修方案名称")
    private String maintainSchemeName;
    @ExcelIgnore
    private Integer maintainSchemeId;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @ExcelIgnore
    private Date updateTime;
    @ExcelIgnore
    private Boolean isUpdate;

    @ExcelProperty(value = "工序备注")
    private String remark;

    /**
     * 更新方式
     *  更新时，根据文档导入的工序进行已有工序的更新
     *  替代时，会按照文档导入的工序项更新整个工艺，文档没有的工序会被删除，如果已有生效工艺则报错提醒
     */
    @ExcelProperty(value = "更新方式")
    private String updateTypeName;
    @ExcelIgnore
    private String updateType;

    @ExcelProperty(value = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    @ExcelProperty(value = "唯一标识符")
    private String uniCode;

    /**
     * 是否为最后一道工序
     */
    @ExcelIgnore
    private String isLastProcedure;

    /**
     * 校验是否通过
     */
    @ExcelIgnore
    private Boolean verifyPass;

    @ExcelProperty(value = "导入结果")
    private String importResult;

}
