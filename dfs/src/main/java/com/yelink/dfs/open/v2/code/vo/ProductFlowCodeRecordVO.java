package com.yelink.dfs.open.v2.code.vo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfs.entity.code.ProductFlowCodeRecordExtendEntity;
import com.yelink.dfs.open.v2.craft.vo.CraftProcedureVO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * @author yangyang
 * @Description 生产流水码记录表
 * @Date 2022/3/31 14:30
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ProductFlowCodeRecordVO {

    /**
     * 生产流水码记录id
     */
    @Schema(description = "过站记录id")
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 条码号
     */
    @Schema(description = "条码号")
    private String productFlowCode;

    /**
     * 关联单号
     */
    @Schema(description = "关联单号")
    private String relationNumber;

    /**
     * 生产订单编号
     */
    @Schema(description = "生产订单编号")
    private String productOrderNumber;

    /**
     * 类型
     */
    @Schema(description = "类型")
    private Integer type;

    /**
     * 类型名称
     */
    @Schema(description = "类型名称")
    private String typeName;

    /**
     * 产线id
     */
    @Schema(description = "产线id")
    private Integer lineId;

    /**
     * 工位id
     */
    @Schema(description = "工位id")
    private Integer FacId;

    /**
     * 工艺工序id
     */
    @Schema(description = "工艺工序id")
    private Integer produreId;

    /**
     * 物料名称
     */
    @Schema(description = "物料名称")
    private String materialName;

    /**
     * 物料编码
     */
    @Schema(description = "物料编码")
    private String materialCode;

    /**
     * 上报时间
     */
    @Schema(description = "上报时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date reportTime;

    /**
     * 上报人
     */
    @Schema(description = "上报人")
    private String reportBy;

    /**
     * 上报人名称
     */
    @Schema(description = "上报人名称")
    private String reportByName;

    /**
     * 设备id
     */
    @Schema(description = "设备id")
    private String deviceId;

    /**
     * 上报属性
     */
    @Schema(description = "上报属性")
    private String reportAttribute;

    /**
     * 开始时间
     */
    @Schema(description = "开始时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date startTime;

    /**
     * 结束时间
     */
    @Schema(description = "结束时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date endTime;

    /**
     * 状态
     */
    @Schema(description = "状态")
    private Integer state;

    /**
     * 状态名称
     */
    @Schema(description = "状态名称")
    private String stateName;

    /**
     * 是否参与报工
     */
    @Schema(description = "是否参与报工")
    private Boolean isReport;

    /**
     * 是否计算投入数
     */
    @Schema(description = "是否计算投入数")
    private Boolean isInput;


    /**
     * 是否参与不良报工
     */
    @Schema(description = "是否参与不良报工")
    private Boolean isUnqualified;

    /**
     * 是否是维修
     */
    @Schema(description = "是否是维修")
    private Boolean isMaintain;

    /**
     * 是否是质检
     */
    @Schema(description = "是否是质检")
    private Boolean isQuality;

    /**
     * 维修类型
     */
    @Schema(description = "维修类型")
    private Integer maintainType;

    /**
     * 维修类型名字
     */
    @Schema(description = "维修类型名字")
    private String maintainTypeName;

    /**
     * 指定返回维修工艺工序id
     */
    @Schema(description = "指定返回维修工艺工序id")
    private Integer backCraftProcedureId;

    /**
     * 指标名
     */
    @Schema(description = "指标名")
    private String targetName;


    /**
     * 是否为关键工序
     */
    @Schema(description = "是否为关键工序")
    private Boolean isKeyProcedure;

    /**
     * 版本号
     */
    @Schema(description = "版本号")
    private Integer version;

    /**
     * 初次不良
     */
    @Schema(description = "初次不良")
    private Boolean firstUnqualified;
    /**
     * 备注
     */
    @Schema(description = "备注")
    private String remark;

    /**
     * 记录扩展信息
     */
    @Schema(description = "记录扩展信息")
    private ProductFlowCodeRecordExtendEntity codeRecordExtendEntity;

    /**
     * 工艺工序信息
     */
    @Schema(description = "工艺工序信息")
    private CraftProcedureVO craftProcedureVO;

}
