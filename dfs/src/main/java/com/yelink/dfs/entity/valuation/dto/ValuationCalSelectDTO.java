package com.yelink.dfs.entity.valuation.dto;

import com.yelink.dfs.constant.valuation.ValuationCalMethodEnum;
import com.yelink.dfs.constant.valuation.ValuationCalStateEnum;
import com.yelink.dfs.constant.valuation.ValuationConfigMethodEnum;
import com.yelink.dfs.constant.valuation.ValuationConfigTypeEnum;
import com.yelink.dfscommon.common.sort.BaseSortPageDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.List;

/**
 * @author idea
 */
@Data
@ToString
@EqualsAndHashCode(callSuper = false)
public class ValuationCalSelectDTO extends BaseSortPageDTO {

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

    /**
     * 物料规格
     */
    @Schema(description = "物料规格")
    private String materialStandard;

    /**
     * @see ValuationConfigTypeEnum
     * 计价类型
     */
    @Schema(description = "计价类型：material-物料, procedure-工序")
    private List<String> valuationTypes;

    /**
     * @see ValuationConfigMethodEnum
     * 计价方式
     */
    @Schema(description = "计价方式：duration-计时, count-计件")
    private List<String> valuationMethods;

    /**
     * @see ValuationCalStateEnum
     * 工资状态:
     */
    @Schema(description = "状态：0-未审批, 1-已审批")
    private List<Integer> states;

    @Schema(description = "计算方式： AUTO-自动计算, MANUAL-接口导入")
    private List<ValuationCalMethodEnum> calMethods;

    /**
     * 人员名称
     */
    @Schema(description = "用户名昵称")
    private String usernameNick;

    /**
     * 用户名
     */
    @Schema(description = "用户账号集合")
    private List<String> usernames;

    /**
     * 审核人
     */
    @Schema(description = "审核人账号集合")
    private List<String> auditors;

    /**
     * 开始日期
     */
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @Schema(description = "开始日期")
    private String startRecordDate;

    /**
     * 结束日期
     */
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @Schema(description = "结束日期")
    private String endRecordDate;

    @Schema(description = "工单号")
    private String workOrderNumber;

    @Schema(description = "工作中心id集合")
    private String workCenterIds;

    @Schema(description = "班组id集合")
    private String teamIds;

    @Schema(description = "产线id集合")
    private String lineIds;

    @Schema(description = "设备id集合")
    private String deviceIds;

    @Schema(description = "工序id集合")
    private List<Integer> procedureIds;

    @Schema(description = "工艺id集合")
    private List<Integer> craftIds;

    @Schema(hidden = true)
    private Integer templateId;
}
