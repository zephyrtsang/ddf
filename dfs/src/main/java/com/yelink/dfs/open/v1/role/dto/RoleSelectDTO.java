package com.yelink.dfs.open.v1.role.dto;

import com.yelink.dfscommon.common.sort.BasePageDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import java.util.List;

/**
 * @author idea
 */
@Data
@ToString
@EqualsAndHashCode(callSuper = true)
public class RoleSelectDTO extends BasePageDTO {


    @Schema(description = "权限路径")
    private List<String> paths;

    @Schema(description = "角色名称")
    private String name;

    @Schema(description = "角色编码")
    private String code;


}
