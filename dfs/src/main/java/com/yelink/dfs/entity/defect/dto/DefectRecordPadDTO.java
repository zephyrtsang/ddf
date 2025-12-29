package com.yelink.dfs.entity.defect.dto;

import com.yelink.dfs.entity.order.RecordWorkOrderUnqualifiedEntity;
import com.yelink.dfs.entity.order.WorkOrderEntity;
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
public class DefectRecordPadDTO {

    private List<RecordWorkOrderUnqualifiedEntity> list;
    private WorkOrderEntity workOrderEntity;

}
