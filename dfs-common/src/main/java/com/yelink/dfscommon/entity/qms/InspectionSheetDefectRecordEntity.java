package com.yelink.dfscommon.entity.qms;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * @author
 * @Description
 * @Date 2021-12-15 19:25
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class InspectionSheetDefectRecordEntity {

    /**
     * 主键
     */
    private Integer id;

    /**
     * 送检单id
     */
    private Integer inspectionSheetId;

    /**
     * 样次id
     */
    private Integer inspectionNumId;

    /**
     * 不良项目id
     */
    private Integer defectDefineId;

    /**
     * 创建人
     */
    private String createBy;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

}
