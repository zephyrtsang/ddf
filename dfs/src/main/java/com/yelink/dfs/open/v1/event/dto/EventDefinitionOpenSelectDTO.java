package com.yelink.dfs.open.v1.event.dto;

import com.yelink.dfscommon.dto.CommSelectPageDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author shenzm
 * @Date 2022/10/11 20:12
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class EventDefinitionOpenSelectDTO extends CommSelectPageDTO {

    /**
     * 事件类型名称
     */
    @Schema(description = "事件类型名称")
    private String eventClassifyName;

    /**
     * 事件定义名称
     */
    @Schema(description = "事件定义名称")
    private String eventDefinitionName;

}
