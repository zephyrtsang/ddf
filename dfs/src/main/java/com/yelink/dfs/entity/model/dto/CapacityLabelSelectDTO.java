package com.yelink.dfs.entity.model.dto;

import com.yelink.dfscommon.common.sort.BasePageDTO;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

/**
 * 能力标签查询条件对象
 * @author idea
 */
@Data
@ToString
@EqualsAndHashCode(callSuper = true)
public class CapacityLabelSelectDTO extends BasePageDTO {

    private String labelCode;
    private String labelName;
}
