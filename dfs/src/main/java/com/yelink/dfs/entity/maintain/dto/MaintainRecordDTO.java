package com.yelink.dfs.entity.maintain.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author yejiarun
 * @date 2021/10/19 17:23
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class MaintainRecordDTO {

    private String barCode;
    private String workOrder;
    private Integer fid;
    private Integer quantity;
    private List<MaintainDefineDTO> defines;
    private List<String> picUrls;
    private Integer codeRecordId;
    private Integer teamId;
    /**
     *     FINISHED(1, "成品"),
     *     REPAIR(2, "返修"),
     *     SCRAP(3, "报废");
     */
    private Integer maintianType;

    private Integer backCraftProcedureId;
    private Integer craftProcedureId;
}
