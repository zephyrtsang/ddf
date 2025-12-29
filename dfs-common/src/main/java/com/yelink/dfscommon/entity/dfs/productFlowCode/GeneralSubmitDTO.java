package com.yelink.dfscommon.entity.dfs.productFlowCode;

import com.yelink.dfscommon.dto.dfs.DefectRecordDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @author yangyang
 * @Description 一般工位机提交实体
 * @Date 2021-04-07 15:34
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class GeneralSubmitDTO {

    @Schema(description = "条码号")
    private String productFlowCode;

    @Schema(description = "工位id")
    private Integer fid;

    @Schema(description = "工位code")
    private String fcode;

    /**
     * 工艺工序id
     */
    @Schema(description = "工艺工序id")
    Integer craftProcedureId;
    /**
     * 工单号
     */
    @Schema(description = "工单号")
    String workOrderNumber;
    /**
     * 流水码扫码记录id
     */
    @Schema(description = "流水码扫码记录id")
    private Integer codeRecordId;

    /**
     * 物料code,顿号分割
     */
    @Schema(description = "物料code,顿号分割")
    private String materialCodes;

    /**
     * 物料code，支持反向添加物料码
     */
    @Schema(description = "物料code，支持反向添加物料码")
    private List<AddMaterialCodeDTO> materialCodeList;

    /**
     * 物料检测: 物料匹配、bom物料匹配、用料清单匹配、工序物料匹配
     */
    @Schema(description = "物料检测类型")
    private String checkType;

    /**
     * 工序检验项集合
     */
    @Schema(description = "工序检验项集合")
    private List<ProcedureInspectionConfigEntity> procedureInspectionConfigEntityList;


    /**
     * 质检记录
     */
    @Schema(description = "质检记录")
    DefectRecordDTO defectRecordDTO;
    /**
     * 登录人
     */
    @Schema(description = "登录人")
    String userName;

    private Boolean isCheck;

    /**
     * 设备id
     */
    @Schema(description = "设备id")
    private String deviceId;

    /**
     * 过站状态
     */
    @Schema(description = "过站状态")
    private Integer state;

}

