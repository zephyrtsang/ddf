package com.yelink.dfs.entity.product.dto;

import com.yelink.dfs.entity.product.CraftProcedureEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @author yangyang
 * @Description 
 * @Date 2021/12/5 16:05
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class CraftProcedureWorkCenterGroupDTO {

    
    /**
     * 工作中心
     */
    private String workCenterNames;
    
    /**
     * 工作中心
     */
    private String workCenterIds;

    /**
     * 下级工序
     */
    private List<CraftProcedureEntity> groups;

  
}
