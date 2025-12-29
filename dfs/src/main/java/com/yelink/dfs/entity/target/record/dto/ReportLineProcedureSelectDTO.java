package com.yelink.dfs.entity.target.record.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfscommon.common.sort.BasePageDTO;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import java.util.Date;
import java.util.List;

/**
 * @author idea
 */
@Data
@ToString
@EqualsAndHashCode(callSuper = true)
public class ReportLineProcedureSelectDTO extends BasePageDTO {

    private String workOrderNumber;

    /**
     * 工序id列表
     */
    private List<Integer> craftProcedureIds;
    /**
     * 班次id
     */
    private Integer shiftId;

    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date recordDateStart;

    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date recordDateEnd;

    /**
     * 关联资源-设备编号
     */
    private String resourceDeviceCode;

    /**
     * 关联资源-班组编码
     */
    private String resourceTeamCode;

    /**
     * 关联资源-产线编码
     */
    private String resourceLineCode;

}
