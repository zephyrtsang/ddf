package com.yelink.dfscommon.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * @author idea
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class DefectDefineVO {

    @Schema(description = "不良id")
    private Integer defectId;

    /**
     * 不良编号
     */
    @Schema(description = "不良编号")
    private String defectCode;

    /**
     * 不良名称
     */
    @Schema(description = "不良名称")
    private String defectName;

    /**
     * 不良类型
     */
    @Schema(description = "不良类型")
    private String defectType;

    /**
     * 状态
     */
    @Schema(description = "状态")
    private Integer state;

    /**
     * 不良描述
     */
    @Schema(description = "不良描述")
    private String description;

    /**
     * 备注
     */
    @Schema(description = "备注")
    private String remark;

    /**
     * 不良类型
     */
    @Schema(description = "不良类型")
    private String defectTypeName;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    private Date createTime;

    /**
     * 更新时间
     */
    @Schema(description = "更新时间")
    private Date updateTime;

    /**
     * 按键信号量
     */
    private String semaphore;
    
}
