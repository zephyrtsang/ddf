package com.yelink.dfs.entity.user.vo;

import com.yelink.oplog.annotation.OpLogField;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;


/**
 * @Description:
 * @Author: zhengfu
 * @Date: 2020/11/19
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Builder
public class PermissionLogVO {

    /**
     * 权限id
     */
    @Schema(description = "权限id")
    @OpLogField(name = "权限id", isKey = true)
    private String id;
    /**
     * 权限代码
     */
    @Schema(description = "权限代码")
    @OpLogField(name = "权限名称", isKey = true)
    private String name;
}
