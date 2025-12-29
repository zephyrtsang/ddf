package com.yelink.dfs.entity.product.dto.extend;

import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * @author xiong
 * @Date 2022-01-06 15:40
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class InkCollectionRecordDTO extends Model<InkCollectionRecordDTO> {

    private static final long serialVersionUID = 1L;


    /**
     * 工单编号
     */
    private String workOrderNumber;

    /**
     * 计划开始日期
     */
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date startDate;

    /**
     * 客户编号
     */
    private String customerCode;

    /**
     * 颜色规格
     */
    private String colorSpecification;

    /**
     * 颜色
     */
    private String colour;

    /**
     * 单位
     */
    private String unit;

    /**
     * 产线id
     */
    private Integer lineId;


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
