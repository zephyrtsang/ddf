package com.yelink.dfs.open.v1.common.dto;

import com.yelink.dfscommon.common.sort.BaseLimitCountPageDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author zengzhengfu
 * @Date 2021-02-22 17:23
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class OperationLogPageDTO extends BaseLimitCountPageDTO {

    /**
     * 模块名称
     */
    @Schema(description = "模块名称")
    private String module;

    /**
     * 操作类型：登录，新增，更新，删除
     */
    @Schema(description = "操作类型：登录，新增，更新，删除")
    private String type;

    /**
     * 操作人姓名
     */
    @Schema(description = "操作人姓名")
    private String nickname;

    /**
     * 开始时间
     */
    @Schema(description = "操作时间--开始")
    private String startDate;

    /**
     * 结束时间
     */
    @Schema(description = "操作时间--结束")
    private String endDate;

    /**
     * 操作描述
     */
    @Schema(description = "操作描述")
    private String des;

    /**
     * ip
     */
    @Schema(description = "ip")
    private String ip;
    /**
     * uri
     */
    @Schema(description = "uri")
    private String uri;
    /**
     * 操作方法
     */
    @Schema(description = "操作方法")
    private String method;

    /**
     * 当前页
     */
    @Schema(description = "当前页")
    private Integer current;

    /**
     * 每页显示条数
     */
    @Schema(description = "每页显示条数")
    private Integer size;
    private String templateSheetName;
    private Integer templateId;

    /**
     * 关联类型
     */
    @Schema(description = "关联类型")
    private String relationType;

    /**
     * 关联编码
     */
    @Schema(description = "关联编码")
    private String relationNumber;

}
