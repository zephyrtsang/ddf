package com.yelink.dfs.entity.defect.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.oplog.annotation.OpLogField;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @author yejiarun
 * @date 2021/10/19 17:23
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TypeEnumDTO {

    @Schema(description = "编码")
    @OpLogField(name = "故障类型编码")
    private String code;

    @Schema(description = "名称")
    @OpLogField(name = "故障类型名称", isKey = true)
    private String name;

    @Schema(hidden = true)
    private String createByName;

    @Schema(hidden = true)
    private String updateByName;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @Schema(hidden = true)
    private Date createTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @Schema(hidden = true)
    private Date updateTime;

    /**
     * 使用到的编码规则id
     *
     * @param
     * @return
     */
    @Schema(hidden = true)
    private Integer numberRuleId;

    @Schema(hidden = true)
    private Boolean isInner;

}
