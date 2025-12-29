package com.yelink.dfs.entity.product.dto;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.baomidou.mybatisplus.annotation.TableField;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.Optional;

/**
 * @author Chensn
 * @Description 工艺复制对象
 * @Date 2021/12/5 16:05
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class CraftCopyDTO {

    /**
     * 源工艺id
     */
    @NotNull(message = "工艺id不能为空")
    private Integer id;

    /**
     * 新工艺编码
     */
    private String craftCode;

    /**
     * 使用到的编码规则id
     *
     * @param
     * @return
     */
    @NotNull(message = "编码规则id不能为空")
    private Integer numberRuleId;

    private String craftVersion;

    /**
     * 新工艺名称
     */
    private String craftName;

    /**
     * 是否下推
     */
    private Boolean isPushDown;

    /**
     * 工艺 复制为 工艺模板
     */
    private Boolean toTemplate;

    private Boolean innerCopy;

    /**
     * 内部复制（会复制所有的）
     * @return 默认返回false
     */
    public Boolean getInnerCopy() {
        return Optional.ofNullable(innerCopy).orElse(false);
    }

}
