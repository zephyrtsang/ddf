package com.yelink.dfs.open.v1.code.dto;

import com.baomidou.mybatisplus.annotation.TableField;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * @author zengzhengfu
 * @Date 2021-02-22 17:23
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class CodeLogInsertDTO {

    /**
     * 条码
     */
    @Schema(description = "条码", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "条码不能为空")
    private String code;

    /**
     * 操作类型：登录，新增，更新，删除
     */
    @Schema(description = "操作类型：登录，新增，更新，删除")
    private String type;

    /**
     * 操作描述
     */
    @Schema(description = "操作描述", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "操作描述不能为空")
    private String des;

    /**
     * 操作人账号
     */
    @Schema(description = "操作人账号", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "操作人账号不能为空")
    private String username;

    /**
     * 操作人姓名
     */
    @Schema(description = "操作人姓名", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "操作人姓名不能为空")
    private String nickname;

    /**
     * 日期
     */
    @Schema(description = "日期")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "create_time")
    private Date createTime;

    /**
     * 关联类型
     */
    @Schema(description = "关联类型", requiredMode = Schema.RequiredMode.REQUIRED)
    private String relationType;

    /**
     * 关联编码
     */
    @Schema(description = "关联编码", requiredMode = Schema.RequiredMode.REQUIRED)
    private String relationNumber;

    @Schema(description = "备注")
    @TableField(value = "remark")
    private String remark;

    /**
     * 链接类型，小程序app，其他other
     */
    @Schema(description = "链接类型，小程序app，其他other")
    @TableField(value = "url_type")
    private String urlType;

    @Schema(description = "appId")
    @TableField(value = "app_id")
    private String appId;

    @Schema(description = "链接信息")
    @TableField(value = "url")
    private String url;

}
