package com.yelink.dfs.entity.code;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * @author huangxiaocheng
 * @Date 2022-05-10 18:06
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_material_replace")
public class MaterialReplaceEntity extends Model<MaterialReplaceEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * id
     */
    @Schema(description = "id")
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 物料code
     */
    @Schema(description = "物料code")
    @TableField(value = "material_code")
    private String materialCode;

    /**
     * 物料code
     */
    @Schema(description = "物料code")
    @TableField(value = "material_name")
    private String materialName;

    /**
     * 替换物料code
     */
    @Schema(description = "替换物料code")
    @TableField(value = "replace_material_code")
    private String replaceMaterialCode;

    /**
     * 替换物料名字
     */
    @Schema(description = "替换物料名字")
    @TableField(value = "replace_material_name")
    private String replaceMaterialName;

    /**
     * 扫码记录id
     */
    @Schema(description = "扫码记录id")
    @TableField(value = "code_record_id")
    private Integer codeRecordId;

    /**
     * 上料记录id
     */
    @Schema(description = "上料记录id")
    @TableField(value = "feed_record_id")
    private Integer feedRecordId;

    /**
     * 替换人
     */
    @Schema(description = "替换人")
    @TableField(value = "replace_by")
    private String replaceBy;

    /**
     * 替换时间
     */
    @Schema(description = "替换时间")
    @TableField(value = "replace_time")
    private Date replaceTime;
}
