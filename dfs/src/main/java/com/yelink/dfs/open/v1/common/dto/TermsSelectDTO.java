package com.yelink.dfs.open.v1.common.dto;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfs.constant.TermsType;
import com.yelink.dfscommon.common.sort.BaseSortPageDTO;
import com.yelink.dfscommon.common.sort.SortField;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import java.util.Date;

/**
 * @author zengzhengfu
 * @Date 2021-02-22 17:23
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
public class TermsSelectDTO extends BaseSortPageDTO {

    /**
     * 条款名称
     */
    @Schema(description = "条款名称（模糊查询）")
    private String name;

    /**
     * 类型
     * {@link TermsType}
     */
    @Schema(description = "条款类型\n" +
            "贸易条款: tradeAgreement\n" +
            "付款条件: paymentAgreement\n" +
            "运输条款: transportAgreement")
    private String type;

    /**
     * 创建时间
     */
    @SortField(column = "create_time")
    @Schema(description = "创建时间，可对该字段排序（create_time）")
    @ExcelIgnore
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /**
     * 更新时间
     */
    @SortField(column = "update_time")
    @Schema(description = "更新时间，可对该字段排序（update_time）")
    @ExcelIgnore
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;
}
