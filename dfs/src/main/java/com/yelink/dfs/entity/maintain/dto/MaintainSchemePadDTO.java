package com.yelink.dfs.entity.maintain.dto;

import com.yelink.dfs.entity.defect.dto.FacDTO;
import com.yelink.dfs.entity.defect.dto.TypeEnumDTO;
import com.yelink.dfs.entity.maintain.MaintainDefineEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

/**
 * @author yejiarun
 * @date 2021/10/19 17:23
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class MaintainSchemePadDTO {

    private List<TypeEnumDTO> faultTypes;
    private Map<String, List<MaintainDefineEntity>> map;
    private List<FacDTO> facDtos;

}
