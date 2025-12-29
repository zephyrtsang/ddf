package com.yelink.dfs.open.v2.code.vo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author yangyang
 * @Description 生产流水码记录表
 * @Date 2022/3/31 14:30
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class CodeRecordResultVO {

    @Schema(hidden = true)
    private static final long serialVersionUID = 1L;

    /**
     * 过站记录id
     */
    @Schema(description = "过站记录id")
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;


}
