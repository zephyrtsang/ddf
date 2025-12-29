package com.yelink.dfs.entity.pack;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfs.entity.product.MaterialEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * @author sunwu
 * @Date 2023/3/5 17:04
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_package_box")
public class PackageBoxEntity extends Model<PackageBoxEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * 主键id
     */
    @Schema(description = "主键id")
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 箱编号
     */
    @Schema(description = "箱编号")
    @TableField(value = "box_number")
    private String boxNumber;
    /**
     * 工单号
     */
    @Schema(description = "工单号")
    @TableField(value = "work_order_number")
    private String workOrderNumber;
    /**
     * 包装容器层级id
     */
    @Schema(description = "包装容器层级id")
    @TableField(value = "package_container_id")
    private Integer packageContainerId;

    /**
     * PackageBoxStateEnum
     *
     * 0:未完成包装,1:已完成包装,2:已拆箱,3:合箱中,4:合箱完成
     */
    @Schema(description = "PackageBoxStateEnum 0:未完成包装,1:已完成包装,2:已拆箱,3:合箱中,4:合箱完成")
    @TableField(value = "state")
    private Integer state;

    /**
     * 操作时间：状态改变时的时间
     */
    @Schema(description = "操作时间：状态改变时的时间")
    @TableField(value = "operate_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date operateTime;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    @TableField(value = "create_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /**
     * 创建人
     */
    @Schema(description = "创建人")
    @TableField(value = "create_by")
    private String createBy;

    /**
     * 外箱打印时间
     */
    @Schema(description = "外箱打印时间")
    @TableField(value = "print_box_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date printBoxTime;

    /**
     * 关联条码列表
     */
    @Schema(description = "关联条码列表")
    @TableField(exist = false)
    private List<PackageBoxMacSnRelationEntity> relationList;
    /**
     * 包装数量
     */
    @Schema(description = "包装数量")
    @TableField(exist = false)
    private Integer packageCount;
    /**
     * 包装系数
     */
    @Schema(description = "包装系数")
    @TableField(exist = false)
    private Integer packageFactor;

    /**
     * 关联类型
     */
    @Schema(description = "关联类型")
    @TableField(value = "relate_type")
    private String relateType;

    /**
     * 关联类型名称
     */
    @Schema(description = "关联类型名称")
    @TableField(exist = false)
    private String relateTypeName;

    /**
     * 包装物料编码
     */
    @Schema(description = "包装物料编码")
    @TableField(value = "package_material_code")
    private String packageMaterialCode;

    /**
     * 包装物料字段
     */
    @Schema(description = "包装物料字段")
    @TableField(exist = false)
    private MaterialEntity packageMaterialFields;

    /**
     * 包装方案编码
     */
    @Schema(description = "包装方案编码")
    @TableField(value = "scheme_code")
    private String schemeCode;

    /**
     * 层级
     */
    @Schema(description = "层级")
    @TableField(value = "level")
    private Integer level;

    @Override
    public Serializable pkVal() {
        return this.id;
    }

}
