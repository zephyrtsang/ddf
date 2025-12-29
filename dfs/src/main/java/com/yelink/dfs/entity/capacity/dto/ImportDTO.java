package com.yelink.dfs.entity.capacity.dto;

import com.yelink.dfs.entity.capacity.CapacityEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @author yejiarun
 * @date 2022/1/6 15:50
 */

@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ImportDTO {


    private List<CapacityEntity> list;
    private List<CapacityExcelDTO> wrong;

}
