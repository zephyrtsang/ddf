package com.yelink.dfs.entity.feed;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;
import java.util.List;

/**
 * @author yangyang
 * @Description  质检材料说明记录表
 * @Date 2022/3/29 17:56
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_maintain_material_record")
public class MaintainMaterialRecordEntity {

    private static final long serialVersionUID = 1L;

    /**
     * feedRecordId
     */
    @Schema(description = "主键")
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 维修记录id
     */
    @Schema(description = "维修记录id")
    @TableField(value = "maintain_record_id")
    private Integer maintainRecordId;

    /**
     * 上料记录id
     */
    @Schema(description = "上料记录id")
    @TableField(value = "feed_record_id")
    private Integer feedRecordId;

    /**
     * 物料编码
     */
    @Schema(description = "物料编码")
    @TableField(value = "code")
    private String code;

    /**
     * 物料名称
     */
    @Schema(description = "物料名称")
    @TableField(value = "material_name")
    private String materialName;

    /**
     * 物料编码
     */
    @Schema(description = "物料编码")
    @TableField(value = "material_code")
    private String materialCode;


    /**
     * 说明
     */
    @Schema(description = "说明")
    @TableField(value = "description")
    private String description;


    /**
     * 说明人
     */
    @Schema(description = "说明人")
    @TableField(value = "description_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date descriptionTime;

    /**
     * 说明人
     */
    @Schema(description = "说明人")
    @TableField(value = "description_by")
    private String descriptionBy;

    /**
     * 说明人姓名
     */
    @Schema(description = "说明人姓名")
    @TableField(exist = false)
    private String descriptionByName;

    /**
     * 文件列表
     */
    @Schema(description = "文件列表")
    @TableField(exist = false)
    private List<FeedRecordFileEntity> feedRecordFileEntityList;

    /**
     * 工位名称
     */
    @Schema(description = "工位名称")
    @TableField(exist = false)
    private String facName;

    /**
     * 工艺工序名称
     */
    @Schema(description = "工艺工序名称")
    @TableField(exist = false)
    private String craftProcedureName;

    /**
     * 供应商名称
     */
    @Schema(description = "供应商名称")
    @TableField(exist = false)
    private String supplierName;

}
