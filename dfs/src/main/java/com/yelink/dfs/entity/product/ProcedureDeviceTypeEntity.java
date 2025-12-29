package com.yelink.dfs.entity.product;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
// import com.yelink.dfscommon.annotation.LogTag;
import com.yelink.oplog.annotation.OpLogField;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;

/**
 * @author zhuangweiqin
 * @Date 2021-05-25 16:37
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
// @LogTag(bean = "craftProcedureServiceImpl", method = "getById", param = "id")
@TableName("dfs_procedure_device_type")
public class ProcedureDeviceTypeEntity extends Model<ProcedureDeviceTypeEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * Id
     */
    @Schema(description = "Id")
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 工艺id
     */
    @Schema(description = "工艺id")
    @TableField(value = "craft_id")
    private Integer craftId;

    /**
     * 工艺工序ID
     */
    @Schema(description = "工艺工序ID")
    @TableField(value = "procedure_id")
    @OpLogField(name = "关联的工艺工序id", isKey = true)
    private Integer procedureId;

    /**
     * 设备类型id
     */
    @Schema(description = "设备类型id")
    @TableField(value = "device_model_id")
    private Integer deviceModelId;

    /**
     * 设备类型名称
     */
    @Schema(description = "设备类型名称")
    @TableField(value = "device_type_name")
    // @LogTag(name = "设备类型名称")
    @OpLogField(name = "设备类型名称")
    private String deviceTypeName;

//    /**
//     * 配方号
//     */
//    @Schema(description = "配方号")
//    @TableField(value = "formula_num")
//    @LogTag(name = "配方号")
//    private String formulaNum;
//
//    /**
//     * 配方文件url
//     */
//    @Schema(description = "配方文件url")
//    @TableField(value = "formula_file_url")
//    @LogTag(name = "配方文件")
//    private String formulaFileUrl;
//
//    /**
//     * 配方文件名称
//     */
//    @Schema(description = "配方文件名称")
//    @TableField(value = "formula_file_name")
//    private String formulaFileName;

    /**
     * 设备理论生产速度
     */
    @Schema(description = "设备理论生产速度")
    @TableField(value = "theoretical_speed")
    // @LogTag(name = "理论生产速度")
    @OpLogField(name = "理论生产速度")
    private Double theoreticalSpeed;

    /**
     * 单位
     */
    @Schema(description = "单位")
    @TableField(value = "unit")
    // @LogTag(name = "单位")
    @OpLogField(name = "单位")
    private String unit;

//    /**
//     * 用量
//     */
//    @Schema(description = "用量")
//    @TableField(value = "number")
//    private Integer number;


    /**
     * 工艺编码
     */
    @Schema(description = "工艺编码")
    @TableField(exist = false)
    private String craftCode;

    /**
     * 工序名称
     */
    @Schema(description = "工序名称")
    @TableField(exist = false)
    private String procedureName;


    @Override
    public Serializable pkVal() {
        return this.id;
    }

}
