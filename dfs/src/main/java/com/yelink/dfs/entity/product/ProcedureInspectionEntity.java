package com.yelink.dfs.entity.product;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfs.constant.product.DataTypeEnum;
import com.yelink.dfs.constant.product.ProcedureInspectStateEnum;
import com.yelink.oplog.annotation.OpLogField;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.util.Date;

/**
 * @author yangyang
 * @Description 工序检验项表
 * @Date 2022/5/6 11:28
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_procedure_inspection")
public class ProcedureInspectionEntity extends Model<ProcedureInspectionEntity> {
    private static final long serialVersionUID = 1L;

    /**
     * Id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 检验代号
     */
    @TableField(value = "inspection_code")
    @OpLogField(name = "检验代号")
    private String inspectionCode;

    /**
     * 检验项目
     */
    @TableField(value = "inspection_name")
    @OpLogField(name = "检验项目", isKey = true)
    private String inspectionName;

    /**
     * 状态
     */
    @TableField(value = "status")
    @OpLogField(name = "状态", enumClass = ProcedureInspectStateEnum.class)
    private String status;

    /**
     * 状态名称
     */
    @TableField(exist = false)
    private String statusName;

    /**
     * 检验标准
     */
    @TableField(value = "inspection_standard")
    @OpLogField(name = "检验标准")
    private String inspectionStandard;

    /**
     * 检验仪器
     */
    @TableField(value = "inspection_instrument")
    @OpLogField(name = "检验仪器")
    private String inspectionInstrument;

    /**
     * 数据类型
     */
    @TableField(value = "data_type")
    @OpLogField(name = "数据类型", enumClass = DataTypeEnum.class)
    private String dataType;

    /**
     * 数据类型名称
     */
    @TableField(exist = false)
    private String dataTypeName;


    /**
     * 更新人
     */
    @TableField(value = "update_by")
    private String updateBy;
    /**
     * 更新人名称
     */
    @TableField(exist = false)
    private String updateByName;

    /**
     * 创建人
     */
    @TableField(value = "create_by")
    private String createBy;
    /**
     * 创建人名称
     */
    @TableField(exist = false)
    private String createByName;

    /**
     * 更新时间
     */
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "update_time")
    private Date updateTime;

    /**
     * 创建时间
     */
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "create_time")
    private Date createTime;


    /**
     * 工序间互检
     */
    @Schema(description = "工序间互检")
    @TableField(value = "value_check")
    @OpLogField(name = "工序间互检")
    private Boolean valueCheck;

    /**
     * 检验类型
     */
    @Schema(description = "检验类型")
    @TableField(value = "inspect_type")
    private String inspectType;

    /**
     * 检验类型名称
     */
    @Schema(description = "检验类型名称")
    @TableField(exist = false)
    @OpLogField(name = "检验类型名称")
    private String inspectTypeName;

    /**
     * ng控制项
     */
    @Schema(description = "ng控制项")
    @TableField(value = "ng_controller")
    @OpLogField(name = "ng控制项")
    private Boolean ngController;

    /**
     * 单位
     */
    @Schema(description = "单位")
    @TableField(value = "unit")
    private String unit;

    /**
     * 单位
     */
    @Schema(description = "单位")
    @TableField(exist = false)
    @OpLogField(name = "单位")
    private String unitName;

    /**
     * 检验项目组编码
     */
    @Schema(description = "检验项目组编码")
    @TableField(value = "group_code")
    @OpLogField(name = "检验项目组编码")
    private String groupCode;

    /**
     * 检验项目组名称
     */
    @Schema(description = "检验项目组名称")
    @TableField(exist = false)
    @OpLogField(name = "检验项目组名称")
    private String groupName;

    @Override
    public Serializable pkVal() {
        return this.id;
    }
}
