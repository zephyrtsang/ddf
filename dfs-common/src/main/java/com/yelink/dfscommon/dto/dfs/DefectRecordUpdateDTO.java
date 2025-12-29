package com.yelink.dfscommon.dto.dfs;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author yejiarun
 * @date 2021/10/19 17:23
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class DefectRecordUpdateDTO {

    @Schema(description = "id")
    private Integer id;

    /**
     * 工位质检扩展字段1
     */
    @Schema(description = "工位质检扩展字段1")
    private String recordWorkOrderUnqualifiedExtendOne;

    /**
     * 工位质检扩展字段2
     */
    @Schema(description = "工位质检扩展字段2")
    private String recordWorkOrderUnqualifiedExtendTwo;

    /**
     * 工位质检扩展字段3
     */
    @Schema(description = "工位质检扩展字段3")
    private String recordWorkOrderUnqualifiedExtendThree;

    /**
     * 工位质检扩展字段4
     */
    @Schema(description = "工位质检扩展字段4")
    private String recordWorkOrderUnqualifiedExtendFour;

    /**
     * 工位质检扩展字段5
     */
    @Schema(description = "工位质检扩展字段5")
    private String recordWorkOrderUnqualifiedExtendFive;

}
