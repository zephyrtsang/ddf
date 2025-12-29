package com.yelink.dfs.entity.code.dto;

import com.yelink.dfs.entity.code.MaterialReplaceEntity;
import com.yelink.dfs.entity.feed.FeedRecordEntity;
import com.yelink.dfs.entity.maintain.dto.MaintainDefineDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @author yangyang
 * @Description 维修工位机提交实体
 * @Date 2021-04-07 15:34
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class MaintainSubmitDTO {

    /**
     * 流水码
     */
    @Schema(description = "流水码")
    private String productFlowCode;

    /**
     * 流水码
     */
    @Schema(description = "流水码")
    private String workOrderNumber;

    /**
     * 维修类型
     */
    @Schema(description = "维修类型")
    private Integer maintainType;

    /**
     * 指定返修工艺工序id
     */
    @Schema(description = "指定返修工艺工序id")
    private Integer backCraftProcedureId;

    /**
     *  工艺工序id
     */
    @Schema(description = "工艺工序id")
    private Integer craftProcedureId;

    /**
     * 工位id
     */
    @Schema(description = "工位id")
    private Integer fid;

    /**
     * 班组id
     */
    @Schema(description = "班组id")
    private Integer teamId;
    /**
     * 替换流水码
     */
    @Schema(description = "替换流水码")
    private String replaceCode;

    /**
     * 物料替换列表
     */
    @Schema(description = "物料替换列表")
    private List<MaterialReplaceEntity> materialReplaceEntityList;


    /**
     * 维修信息
     */
    @Schema(description = "维修信息")
    private List<MaintainDefineDTO> maintainDefineDTOList;


    /**
     * 上料记录
     */
    @Schema(description = "上料记录")
    private List<FeedRecordEntity> feedRecordEntityList;

    /**
     * 删除上料记录列表
     */
    @Schema(description = "删除上料记录列表")
    private List<FeedRecordEntity> deleteFeedRecordEntityList;

    /**
     * 登录名
     */
    @Schema(description = "登录名")
    private String userName;

    /**
     * 数量
     */
    @Schema(description = "数量")
    private Double quantity;


}

