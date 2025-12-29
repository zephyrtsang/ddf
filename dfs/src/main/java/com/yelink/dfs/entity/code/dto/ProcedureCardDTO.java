package com.yelink.dfs.entity.code.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @author yangyang
 * @Description 
 * @Date 2022/4/1 10:30
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ProcedureCardDTO {

    private String productFlowCode;
    private List<FlowCodeRecordExportDTO> flowCodeRecordExports;
    private List<FeedRecordExportDTO> feedRecordExports;
    private List<CodeTargetRecordExportDTO> targetRecordExports;
    private List<DeviceInformationExportDTO> deviceInformationExports;
    private List<UnqualifiedExportDTO> unqualifiedExports;
    private List<MaintainRecordExportDTO> maintainRecordExports;

}
