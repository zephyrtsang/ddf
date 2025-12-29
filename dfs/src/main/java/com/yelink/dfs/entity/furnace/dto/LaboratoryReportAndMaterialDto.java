package com.yelink.dfs.entity.furnace.dto;

import com.yelink.dfs.entity.furnace.SecondaryMaterialEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.util.List;

/**
 * @author huangxiaocheng
 * @description: 返回前端的化验结果载体
 * @time 2021/8/4 15:38
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class LaboratoryReportAndMaterialDto implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 辅料信息
     */
    private List<SecondaryMaterialEntity> materialEntities;

    /**
     * 出钢量实际值
     */
    private Double tappingCapacityVal;

}
