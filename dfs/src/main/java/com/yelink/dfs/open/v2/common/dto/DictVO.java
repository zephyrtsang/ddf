package com.yelink.dfs.open.v2.common.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;
import java.util.List;

@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class DictVO {

    @Schema(description = "id")
    private Integer id;

    @Schema(description = "名称")
    private String name;

    @Schema(description = "类型(tradeAgreement--贸易条款  paymentAgreement--收付款条件  transportAgreement--运输条款)")
    private String type;

    @Schema(description = "描述")
    private String des;

    @Schema(description = "收付款周期")
    private String unit;

    @Schema(description = "收付款类型(receivables--应付  accountsPayable--应收)")
    private String value;

    @Schema(description = "附件列表")
    private List<DictFileVO> fileList;

    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    @Schema(description = "更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    @Schema(description = "创建人")
    private String createBy;

    @Schema(description = "更新人")
    private String updateBy;

}
