package com.yelink.dfscommon.dto.dfs;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author sunwu
 * @Date 2023/4/19 10:16
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class PackageRecordAddDTO {

    private String workOrderNumber;

    private String boxNumber;

    private Integer packageLevelId;

    private String sn;

    /**
     * PackageRecordTypeEnum
     * PACKAGING("packaging", "包装"),
     *     DEVANNING("devanning", "拆箱"),
     */
    private String packType;

    private String username;

    /**
     * 数量
     */
    private Integer number;


    /**
     * 重量
     */
    private Double weight;

    /**
     * 物料编号
     */
    private String materialCode;

    /**
     * 产线ID
     */
    @Schema(description = "产线ID")
    private Integer lineId;

    /**
     * 工位ID
     */
    @Schema(description = "工位ID")
    private Integer fid;

}
