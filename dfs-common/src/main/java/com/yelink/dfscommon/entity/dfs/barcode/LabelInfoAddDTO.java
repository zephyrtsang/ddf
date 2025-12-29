package com.yelink.dfscommon.entity.dfs.barcode;

import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author zhuangweiqin
 * @Date 2021-08-04 17:44
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class LabelInfoAddDTO extends Model<LabelInfoAddDTO> {

    /**
     * 标签类型编号
     */
    @Schema(description = "标签类型编号", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "标签类型编号不能为空")
    private String labelTypeCode;

    /**
     * 标签组成信息对象
     */
    @Schema(description = "标签组成信息对象", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "标签组成信息编号不能为空")
    private LabelInfoConfigEntity infoConfigEntity;


}
