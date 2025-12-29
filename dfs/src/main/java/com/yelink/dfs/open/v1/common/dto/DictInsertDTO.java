package com.yelink.dfs.open.v1.common.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfscommon.entity.dfs.DictFileEntity;
import io.swagger.v3.oas.annotations.media.Schema;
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
public class DictInsertDTO {

    /**
     * 码值
     */
    @Schema(description = "码值")
    private String code;

    /**
     * 名称
     */
    @Schema(description = "名称")
    private String name;

    /**
     * 类型
     */
    @Schema(description = "类型")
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
     * 单位
     */
    @Schema(description = "单位")
    private String unit;

    /**
     * 键
     */
    @Schema(description = "键")
    private String key;

    /**
     * 值
     */
    @Schema(description = "值")
    private String value;

    /**
     * 上级id
     */
    @Schema(description = "上级id")
    private Integer pid;

    /**
     * 上级编码
     */
    @Schema(description = "上级编码")
    private String pCode;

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
