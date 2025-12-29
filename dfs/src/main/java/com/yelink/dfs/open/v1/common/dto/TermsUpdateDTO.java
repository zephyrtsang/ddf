package com.yelink.dfs.open.v1.common.dto;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfs.constant.TermsType;
import com.yelink.dfscommon.entity.dfs.DictFileEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import java.util.Date;
import java.util.List;

/**
 * @author zengzhengfu
 * @Date 2021-02-22 17:23
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
public class TermsUpdateDTO {

    /**
     * 条款id
     */
    @Schema(description = "条款id", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelIgnore
    @NotNull(message = "id不能为空")
    private Integer id;

    /**
     * 条款编号
     */
    @Schema(description = "条款编号")
    private String code;

    /**
     * 条款名称
     */
    @Schema(description = "条款名称", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "条款名称不能为空")
    private String name;

    /**
     * 类型
     * {@link TermsType}
     */
    @Schema(description = "条款类型\n" +
            "贸易条款: tradeAgreement\n" +
            "付款条件: paymentAgreement\n" +
            "运输条款: transportAgreement", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "条款类型不能为空")
    private String type;

    /**
     * 描述
     */
    @Schema(description = "描述")
    private String des;

    /**
     * 链接地址
     */
    @Schema(description = "链接地址")
    private String url;

    /**
     * 更新时间
     */
    @Schema(description = "更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    /**
     * 更新人
     */
    @Schema(description = "更新人")
    private String updateBy;

    /**
     * 附件列表
     */
    @Schema(description = "附件列表")
    private List<DictFileEntity> fileList;

}
