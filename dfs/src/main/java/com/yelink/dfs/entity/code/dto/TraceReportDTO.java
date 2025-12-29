package com.yelink.dfs.entity.code.dto;

import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * @author yangyang
 * @Description 单品追溯实体
 * @Date 2022/3/31 14:30
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class TraceReportDTO extends Model<TraceReportDTO> {

    private static final long serialVersionUID = 1L;


    /**
     * 生产流水码
     */
    private String productFlowCode;

    /**
     * 类型
     */
    private String type;

    /**
     * 关联单号
     */
    private String relationNumber;

    /**
     * 生产订单编号
     */
    private String productOrderNumber;

    /**
     * 物料码信息
     */
    private String materialNames;

    /**
     * 物料名称
     */
    private String materialName;

    /**
     * 物料编码
     */
    private String materialCode;


    /**
     * 开始时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date startTime;


    /**
     * 开始时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date endTime;

    /**
     * 关联批次
     */
    @Schema(description = "关联批次")
    private String batch;

    /**
     * 页数
     */
    private Integer  currentPage;

    /**
     * 每页大小
     */
    private Integer size;

}
