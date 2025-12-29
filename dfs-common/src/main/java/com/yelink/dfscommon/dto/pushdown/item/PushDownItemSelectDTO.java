package com.yelink.dfscommon.dto.pushdown.item;

import com.yelink.dfscommon.common.sort.BasePageDTO;
import com.yelink.dfscommon.constant.dfs.pushdown.PushDownItemTypeEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;


/**
 * @author idea
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class PushDownItemSelectDTO extends BasePageDTO {

    private String configPath;

    private PushDownItemTypeEnum type;
    /**
     * 描述
     */
    private String description;

    private String code;
    /**
     * 是否启用
     */
    private Boolean enable;
    /**
     * 实例类型
     */
    private String instanceType;

    /**
     * 是否展示给前端
     */
    private Boolean isShow;

}
