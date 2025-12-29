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

/**
 * @author yangyang
 * @Description 扫码记录扩展表
 * @Date 2022/3/31 14:30
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_product_flow_code_record_extend")
public class ProductFlowCodeRecordExtendEntity extends Model<ProductFlowCodeRecordExtendEntity> {

    @Schema(hidden = true)
    private static final long serialVersionUID = 1L;

    /**
     * 记录扩展id
     */
    @Schema(description = "记录扩展id")
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 流水码记录id
     */
    @Schema(description = "流水码记录id")
    @TableField(value = "code_record_id")
    private Integer codeRecordId;

    /**
     * 是否补报
     */
    @Schema(description = "是否补报")
    @TableField(value = "supplementary_report")
    private Boolean supplementaryReport;

}
