package com.yelink.dfs.open.v2.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.ToString;


/**
 * @author idea
 */
@Data
@ToString
public class FacilitiesUserVO {

    /**
     * 员工账号
     */
    @Schema(description = "维修工位选择的维修方案")
    private String userName;

    /**
     * 员工真实姓名
     */
    @Schema(description = "维修工位选择的维修方案")
    private String nickName;
}
