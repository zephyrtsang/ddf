package com.yelink.dfs.entity.model.dto;

import com.yelink.dfs.constant.model.BusinessUnitStateEnum;
import com.yelink.dfscommon.common.sort.BasePageDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;
import lombok.ToString;

import java.util.List;

/**
 * @author idea
 */
@Data
@ToString
@Builder
public class BusinessUnitSelectDTO extends BasePageDTO {

    /**
     * 编码
     */
    @Schema(description = "编码，模糊匹配")
    private String code;
    /**
     * 编码
     */
    @Schema(description = "编码, 完全匹配")
    private String fullCode;

    @Schema(description = "编码列表")
    private List<String> codes;


    /**
     * 名称
     */
    @Schema(description = "名称，模糊匹配")
    private String name;

    @Schema(description = "状态")
    private BusinessUnitStateEnum state;

    @Schema(description = "创建人姓名")
    private String createBy;

    @Schema(description = "更新人姓名")
    private String updateBy;

}
