package com.yelink.dfscommon.entity.dfs;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;


/**
 * @Description:
 * @Author: zengzhengfu
 * @Date: 2022/11/23
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class RecordDeviceDayCountEntity {

    private static final long serialVersionUID = 1L;

    /**
     * id
     */
    private Integer id;

    /**
     * 设备id
     */
    private Integer deviceId;

    /**
     * 完成数量
     */
    private Double dayCount;

    /**
     * 不合格数量
     */
    private Double unqualified;

    /**
     * 投入数
     */
    private Double input;

    /**
     * 时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date time;

    /**
     * batch
     */
    private String batch;


}
