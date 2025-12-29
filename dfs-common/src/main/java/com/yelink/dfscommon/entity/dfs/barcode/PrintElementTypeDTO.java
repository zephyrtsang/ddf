package com.yelink.dfscommon.entity.dfs.barcode;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * 打印时  前端需要的格式DTO
 * @author yejiarun
 * @date 2021/8/4 19:26
 */

@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class PrintElementTypeDTO {

    /**
     * 打印信息
     */
    private String title;

    private String type;

}
