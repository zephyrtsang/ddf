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

import java.util.List;

/**
 * 页面跳转表
 *
 * @author zwq
 * @Date 2024-04-28 15:59
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_page_redirect")
public class PageRedirectEntity extends Model<PageRedirectEntity> {

    private static final long serialVersionUID = 1L;

    @Schema(description = "Id")
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    @Schema(description = "唯一标识编码")
    @TableField(value = "redirect_code")
    private String redirectCode;

    @Schema(description = "状态")
    @TableField(value = "state")
    private String state;

    @Schema(description = "标记")
    @TableField(value = "tag")
    private String tag;

    @Schema(description = "标记名称")
    @TableField(exist = false)
    private String tagName;

    @Schema(description = "跳转地址")
    @TableField(value = "redirect_location")
    private String redirectLocation;

    @Schema(description = "备注")
    @TableField(value = "remark")
    private String remark;

    @Schema(description = "请求参数列表")
    @TableField(exist = false)
    private List<PageRedirectParamEntity> params;

}
