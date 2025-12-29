package com.yelink.dfs.entity.product;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yelink.oplog.annotation.OpLogField;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * 工序定义设备
 * @author shiqidi
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@TableName("dfs_procedure_def_device_type")
public class ProcedureDefDeviceTypeEntity extends BaseProcedureDefModel {
    /**
     * 工序定义编码
     */
    @Schema(description = "工序定义编码")
    @TableField(value = "procedure_code")
    @OpLogField(name = "工序定义编码", isKey = true)
    private String procedureCode;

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
    @OpLogField(name = "设备类型名称")
    private String deviceTypeName;

    /**
     * 配方号
     */
    @Schema(description = "配方号")
    @TableField(value = "formula_num")
    @OpLogField(name = "配方号")
    private String formulaNum;

    /**
     * 配方文件url
     */
    @Schema(description = "配方文件url")
    @TableField(value = "formula_file_url")
    private String formulaFileUrl;

    /**
     * 配方文件名称
     */
    @Schema(description = "配方文件名称")
    @TableField(value = "formula_file_name")
    @OpLogField(name = "配方文件名称")
    private String formulaFileName;

    /**
     * 设备理论生产速度
     */
    @Schema(description = "设备理论生产速度")
    @TableField(value = "theoretical_speed")
    @OpLogField(name = "设备理论生产速度")
    private Double theoreticalSpeed;

    /**
     * 单位
     */
    @Schema(description = "单位")
    @TableField(value = "unit")
    @OpLogField(name = "单位")
    private String unit;

    /**
     * 用量
     */
    @Schema(description = "用量")
    @TableField(value = "number")
    @OpLogField(name = "用量")
    private Integer number;



}
