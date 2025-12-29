package com.yelink.dfs.entity.valuation.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfscommon.common.sort.BaseSortPageDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;
import java.util.List;

/**
 * @author idea
 */
@Data
@ToString
@EqualsAndHashCode(callSuper = false)
public class ValuationCalReportSelectDTO extends BaseSortPageDTO {

    /**
     * 物料编码
     */
    @Schema(description = "物料编码")
    private String materialCode;

    /**
     * 物料名称
     */
    @Schema(description = "物料名称")
    private String materialName;


    @Schema(description = "物料编码列表")
    private List<String> materialCodes;

    /**
     * 人员名称
     */
    @Schema(description = "人员姓名")
    private String usernameNick;

    @Schema(description = "用户名列表")
    private List<String> usernames;

    /**
     * 工作中心
     */
    @Schema(description = "工作中心id")
    private String workCenterIds;

    @Schema(description = "工作中心id列表")
    private List<Integer> workCenterIdList;

    /**
     * 产线id
     */
    @Schema(description = "产线id")
    private String lineIds;

    @Schema(description = "产线id列表")
    private List<Integer> lineIdList;

    /**
     * 开始日期
     */
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date startRecordDate;

    /**
     * 结束日期
     */
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date endRecordDate;

    private Integer templateId;
}
