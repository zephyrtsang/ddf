package com.yelink.dfscommon.entity.dfs.productFlowCode;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @author yangyang
 * @Description 扫描批次后展示给前端的对象
 * @Date 2022/4/1 10:30
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class AddFlowCodeBatchDTO {

    /**
     * 单品码
     */
    private List<String> productFlowCodeList;

    /**
     * 条码类型
     */
    private Integer type;
    /**
     * 工位id
     */
    Integer fid;

    /**
     * 工位code
     */
    String fcode;
    /**
     * 工艺工序id
     */
    Integer craftProcedureId;
    /**
     * 操作人
     */
    String userName;
    /**
     * 过站记录状态：0-创建 1-完成 2-失效
     */
    Integer state;
    /**
     * 如果为true  本次扫码记录会自动将上一次扫码的追溯记录更新结束时间 用于计算单品过站时间长
     */
    Boolean isEndTime;

    /**
     * 自动添加流水码，默认为true
     */
    private Boolean autoAddCode;
    /**
     * 工单号
     */
    String workOrderNumber;

    public Boolean getAutoAddCode() {
        if (autoAddCode == null) {
            return true;
        }
        return autoAddCode;
    }

    /**
     * 是否需要工位信息，默认为true
     */
    private Boolean needFid;

    public Boolean getNeedFid() {
        if (needFid == null) {
            return true;
        }
        return needFid;
    }

    /**
     * 是否参与报工
     */
    private Boolean isReport;

    /**
     * 是否计算投入数
     */
    private Boolean isInput;

    /**
     * 是否参与不良报工
     */
    private Boolean isUnqualified;


    /**
     * 备注
     */
    private String remark;

    /**
     * 单品码列表
     */
    private List<String> productFlowCodes;

    /**
     * 产线id
     */
    private Integer lineId;

    /**
     * 是否检查，如工序控制检查
     */
    private Boolean isCheck;

    public Boolean getIsCheck() {
        if (isCheck == null) {
            return true;
        }
        return isCheck;
    }

    /**
     * 设备id
     */
    @Schema(description = "设备id")
    private String deviceId;

    /**
     * 用户签名地址
     */
    private String signatureUrl;

    /**
     * 是否补报
     */
    private Boolean supplementaryReport;

}
