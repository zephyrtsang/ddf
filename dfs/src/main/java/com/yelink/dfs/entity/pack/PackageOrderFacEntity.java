package com.yelink.dfs.entity.pack;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;

/**
 * 包装层级
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_package_order_fac")
public class PackageOrderFacEntity extends Model<PackageOrderFacEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * Id
     */
    @Schema(description = "Id")
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 包装工单id
     */
    @Schema(description = "包装工单id")
    @TableField(value = "package_order_id")
    private Integer packageOrderId;

    /**
     * 包装工单号
     */
    @Schema(description = "包装工单号")
    @TableField(value = "package_order_number")
    private String packageOrderNumber;

    /**
     * 工位id
     */
    @Schema(description = "工位id")
    @TableField(value = "fid")
    private Integer fid;

    /**
     * 工位名称
     */
    @Schema(description = "工位名称")
    @TableField(value = "fname")
    private String fname;

    @Override
    public Serializable pkVal() {
        return this.id;
    }

}
