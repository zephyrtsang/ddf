package com.yelink.dfscommon.entity.dfs;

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
 * 页面跳转参数表
 *
 * @author zwq
 * @Date 2024-04-28 15:59
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_page_redirect_param")
public class PageRedirectParamEntity extends Model<PageRedirectParamEntity> {

    private static final long serialVersionUID = 1L;

    @Schema(description = "Id")
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    @Schema(description = "唯一标识编码")
    @TableField(value = "redirect_code")
    private String redirectCode;

    @Schema(description = "参数编码")
    @TableField(value = "param_code")
    private String paramCode;

    @Schema(description = "参数值类型（固定值fixedValue  变量variable）")
    @TableField(value = "type")
    private String type;

    @Schema(description = "参数取值位置")
    @TableField(value = "value_vocation")
    private String valueVocation;

}
