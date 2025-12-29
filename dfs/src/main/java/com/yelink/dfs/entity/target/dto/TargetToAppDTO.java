package com.yelink.dfs.entity.target.dto;

import com.yelink.dfs.entity.device.dto.IndicatorEntityDTO;
import com.yelink.dfs.entity.target.record.RecordManualCollectionEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @author xiong
 * @Date 2021/6/1 11:47
 */
@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class TargetToAppDTO {
    /**
     * 手动采集指标
     */
    private RecordManualCollectionEntity manualTarget;
    /**
     * 自动采集指标记录
     */
    private List<IndicatorEntityDTO> autoTargetList;

}
