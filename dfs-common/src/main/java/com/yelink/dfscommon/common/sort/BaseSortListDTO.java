package com.yelink.dfscommon.common.sort;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * @author shiqidi
 */
@Data
public abstract class BaseSortListDTO implements SortableList {

    @Schema(description = "排序项列表,按照数组先后进行排序")
    private List<SortDTO> sortList;

}
