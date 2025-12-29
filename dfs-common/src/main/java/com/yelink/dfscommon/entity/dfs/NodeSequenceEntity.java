package com.yelink.dfscommon.entity.dfs;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * @author sunwu
 * @Date 2022/8/31 17:39
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class NodeSequenceEntity {
    /**
     * Id
     */
    @Schema(description = "Id")
    private Integer id;
    /**
     * 节点配置代号
     */
    @Schema(description = "节点配置代号")
    private String nodeConfigureCode;
    /**
     * 顺序
     */
    @Schema(description = "顺序")
    private Integer sequence;

    /**
     * 节点定义编号
     */
    @Schema(description = "节点定义编号")
    private String nodeDefinitionCode;

    /**
     * 节点定义名称
     */
    @Schema(description = "节点定义名称")
    private String nodeDefinitionName;
    /**
     * 是否选择
     */
    @Schema(description = "是否选择")
    private Boolean isSelect;

    /**
     * 创建人
     */
    @Schema(description = "创建人")
    private String createBy;

    /**
     * 修改人
     */
    @Schema(description = "修改人")
    private String updateBy;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /**
     * 修改时间
     */
    @Schema(description = "修改时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

}
