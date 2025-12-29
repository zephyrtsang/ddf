package com.yelink.dfs.entity.target.dto;

import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.yelink.dfs.entity.sys.dto.TableCreateOrUpdateDTO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;


/**
 * 更新指标组
 * @author zengzhengfu
 * @Date 2021-03-08 09:44
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class TargetGroupDeleteDTO extends Model<TargetGroupDeleteDTO> {

    /**
     * 指标名
     */
    private String targetName;

    /**
     * 模型id
     */
    private Integer modelId;

    /**
     * 表
     */
    private TableCreateOrUpdateDTO tableDTO;

    private Integer id;

}
