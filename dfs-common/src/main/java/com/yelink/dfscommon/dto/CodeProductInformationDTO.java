package com.yelink.dfscommon.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * @author zhuang
 * @date 2022/6/21 15:26
 */

@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class CodeProductInformationDTO {
    /**
     * 生产日期
     */
    @Schema(description = "生产日期")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date endTime;

    /**
     * 质量等级
     */
    @Schema(description = "质量等级")
    private String level;


    /**
     * 生产企业
     */
    @Schema(description = "生产企业")
    private String companyName;

    /**
     * 生产批次
     */
    @Schema(description = "生产批次")
    private String batchNumber;

    /**
     * 生产流水码
     */
    @Schema(description = "生产流水码")
    private String code;



    /**
     * 生产产线
     */
    @Schema(description = "生产产线")
    private String lineName;


}
