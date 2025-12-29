package com.yelink.dfs.open.v2.code.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.ArrayList;
import java.util.List;

@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class CodeDetailSelectDTO {
    /**
     * 条码
     */
    @Schema(description = "条码")
    private String code;

    /**
     * 附加查询信息
     */
    @Schema(description = "附加查询信息：\n" +
            "materialFields：物料信息\n" +
            "extendMap：扩展信息\n"
    )
    private List<String> queryAddition;

    public List<String> getQueryAddition() {
        return queryAddition == null ? new ArrayList<>() : queryAddition;
    }

}
