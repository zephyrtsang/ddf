package com.yelink.dfs.entity.order.dto;

import com.yelink.dfs.entity.maintain.MaintainRecordEntity;
import com.yelink.dfs.entity.order.RecordWorkOrderUnqualifiedEntity;
import com.yelink.dfs.entity.order.vo.PassRateVO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * @description: 前端传质量信息实体类
 * @author: zhuangwq
 * @create: 2021-07-20 16:34
 **/
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class QualityInfoDTO {

    private List<RecordWorkOrderUnqualifiedEntity> orderUnqualifiedEntities;
    private Map<Date, List<PassRateVO>> passRateMap;

    /**
     * 工单的工位质检记录
     */
    private List<RecordWorkOrderUnqualifiedEntity> unqualifiedRecords;
    /**
     * 工单的维修记录（质检返工）
     */
    private List<MaintainRecordEntity> maintainRecords;
}
