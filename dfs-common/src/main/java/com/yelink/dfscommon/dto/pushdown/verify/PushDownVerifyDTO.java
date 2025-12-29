package com.yelink.dfscommon.dto.pushdown.verify;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * 下推数量校验接口
 * @author idea
 */
@Data
@ToString
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class PushDownVerifyDTO {

    /**
     * 上游单据号
     */
    @NotEmpty
    private String sourceNumber;

    /**
     * 下游单据列表
     */
    @NotEmpty
    private List<Target> targets;

    @Data
    @ToString
    @Valid
    public static class Target {
        /**
         * 下游单据号
         */
        @NotEmpty
        private String targetNumber;
        /**
         * 数量
         */
        @NotNull
        private Double quantity;
    }
}
