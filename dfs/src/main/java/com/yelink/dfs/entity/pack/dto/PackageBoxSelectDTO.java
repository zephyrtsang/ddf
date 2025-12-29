package com.yelink.dfs.entity.pack.dto;

import com.yelink.dfscommon.dto.CommSelectPageDTO;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

/**
 * @author sunwu
 * @Date 2023/5/16 11:57
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Builder
@ToString
public class PackageBoxSelectDTO extends CommSelectPageDTO {
    private String boxNumber;
    private String workOrderNumber;
    private String packageMaterialCode;
    private String packageMaterialName;
    private String productOrderNumber;
    private String relateTypes;
    private Boolean isPrint;
    //private String containerName;
    //private String packageFactor;
}
