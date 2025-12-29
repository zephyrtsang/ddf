package com.yelink.dfs.entity.approve.config.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;

/**
 * @author sunwu
 * @Date 2022/11/1 15:12
 */
@Builder
@Data
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ApproveNodeSelectDTO implements Serializable {

    @Schema(description = "业务大类名称")
    private String parentName;

    @Schema(description = "审批节点名称")
    private String nodeName;

}
