package com.yelink.dfs.open.v1.craft.vo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.springframework.format.annotation.DateTimeFormat;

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
public class ProcedureInspectionEditDTO {


    /**
     * Id
     */
    @Schema(description = "Id")
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 检验代号
     */
    @Schema(description = "检验代号")
    @TableField(value = "inspection_code")
    private String inspectionCode;

    /**
     * 检验项目
     */
    @Schema(description = "检验项目")
    @TableField(value = "inspection_name")
    private String inspectionName;

    /**
     * 状态
     */
    @Schema(description = "状态,1-创建 2-生效")
    @TableField(value = "status")
    private String status;


    /**
     * 检验标准
     */
    @Schema(description = "检验标准")
    @TableField(value = "inspection_standard")
    private String inspectionStandard;

    /**
     * 检验仪器
     */
    @Schema(description = "检验仪器")
    @TableField(value = "inspection_instrument")
    private String inspectionInstrument;

    /**
     * 数据类型
     */
    @Schema(description = "数据类型")
    @TableField(value = "data_type")
    private String dataType;


    /**
     * 更新人
     */
    @TableField(value = "update_by")
    private String updateBy;

    /**
     * 创建人
     */
    @TableField(value = "create_by")
    private String createBy;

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


}
