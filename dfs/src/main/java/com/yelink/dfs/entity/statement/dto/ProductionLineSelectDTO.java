package com.yelink.dfs.entity.statement.dto;

import com.yelink.dfscommon.dto.CommSelectPageDTO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author sunwu
 * @Date 2024/3/5 11:41
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ProductionLineSelectDTO extends CommSelectPageDTO {
    private String name;
    private String modelName;

}
