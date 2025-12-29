package com.yelink.dfs.entity.defect.dto;

import com.yelink.oplog.annotation.OpLogField;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author yejiarun
 * @date 2021/10/19 17:23
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class FacDTO {

    @Schema(description = "工位id")
    @OpLogField(name = "工位id")
    private Integer fid;

    @Schema(description = "工位名称")
    @OpLogField(name = "工位名称", isKey = true)
    private String fname;

}
