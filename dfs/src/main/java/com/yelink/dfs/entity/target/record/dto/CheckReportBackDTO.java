package com.yelink.dfs.entity.target.record.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.apache.commons.lang3.StringUtils;

/**
 * @author Chensn
 * @date 2022/5/25 19:40
 */

@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class CheckReportBackDTO {
    @Schema(description = "是否限制")
    private Boolean isLimit;
    @Schema(description = "是否提示")
    private Boolean isTips;
    @Schema(description = "限制信息")
    private String limitMessage;
    @Schema(description = "提示信息")
    private String tipsMessage;

    /**
     * 设置拼接提示语
     * @param tipsMessage
     */
    public void setAppendTipsMessage(String tipsMessage) {
        if (StringUtils.isBlank(tipsMessage)) {
            return;
        }
        // 拼接句号
        if (!tipsMessage.endsWith("。")) {
            tipsMessage = tipsMessage + "。";
        }
        if (StringUtils.isBlank(this.tipsMessage)) {
            this.tipsMessage = tipsMessage;
        } else {
            this.tipsMessage = this.tipsMessage + tipsMessage;
        }
    }
}
