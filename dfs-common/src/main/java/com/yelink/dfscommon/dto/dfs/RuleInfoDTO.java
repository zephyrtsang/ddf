package com.yelink.dfscommon.dto.dfs;

import com.yelink.dfscommon.entity.dfs.barcode.PrintOptionDTO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * 标签规则组成信息, 前端需要的格式DTO
 * @author yejiarun
 * @date 2021/8/4 19:26
 */

@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class RuleInfoDTO {

    /**
     * 注册标识 唯一
     */
    private String tid;

    /**
     * 标题
     */
    private String title;

    /**
     * 预览时的示例数据
     */
    private String data;

    /**
     * 类型(暂时无用,默认为text)
     */
    private String type;

    /**
     * 对象
     */
    private PrintOptionDTO options;

}
