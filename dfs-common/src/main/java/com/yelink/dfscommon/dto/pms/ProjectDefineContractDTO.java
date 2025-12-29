package com.yelink.dfscommon.dto.pms;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author zhuangweiqin
 * @Date 2021-08-05 15:34
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ProjectDefineContractDTO {



    /**
     * 项目定义名称
     */
    private String projectDefineName;

    /**
     * 合同名称
     */
    private String contractName;

    /**
     * 类型
     */
    private String type;
}
