package com.yelink.dfs.open.v1.notice.dto;

import com.yelink.dfs.constant.notice.NoticeStateEnum;
import com.yelink.dfscommon.common.sort.BaseSortPageDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author zengzhengfu
 * @Date 2020-12-03 11:10
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class NoticeSelectDTO extends BaseSortPageDTO {

    /**
     * 消息通知类型
     */
    @Schema(description = "消息通知类型")
    private String noticeType;

    /**
     * 消息状态
     * {@link NoticeStateEnum}
     */
    @Schema(description = "消息状态(1-启用  2-停用)")
    private Integer state;

}
