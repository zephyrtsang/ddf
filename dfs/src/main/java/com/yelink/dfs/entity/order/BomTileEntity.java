package com.yelink.dfs.entity.order;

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

import java.io.Serializable;

/**
 * @author zhuang
 * @Date 2022-01-07 11:20
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_bom_tile")
public class BomTileEntity extends Model<BomTileEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * Id
     */
	@TableId(value = "id", type = IdType.AUTO)
	private Integer id;

    /**
     * bom物料编码
     */
	@Schema(description = "bom物料编码")
	@TableField(value = "bom_code")
	private String bomMaterialCode;

    /**
     * bom物料清单的物料编码
     */
	@Schema(description = "bom物料清单的物料编码")
	@TableField(value = "material_code")
	private String materialCode;


	@Override
	public Serializable pkVal() {
		return this.id;
	}

}
