package com.yelink.dfscommon.dto.dfs.push;

import com.baomidou.mybatisplus.annotation.TableField;
import com.yelink.oplog.annotation.OpLogField;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.ToString;

/**
 * 按工艺路线下推工单的工艺工序对象
 *
 * @author sunwu
 * @Date 2024/9/10 9:22
 */
@Data
@ToString
public class CraftProcedureVO {

    /**
     * Id
     */
    @Schema(description = "Id")
    private Integer id;

    /**
     * 工序名称
     */
    @Schema(description = "工序名称")
    private String procedureName;

    /**
     * 报工系数
     */
    @Schema(description = "报工系数")
    private Double coefficient;

}
