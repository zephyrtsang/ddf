package com.yelink.dfscommon.common.sort;

import com.asyncexcel.core.ExportRow;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * @author shiqidi
 */
@Data
@EqualsAndHashCode(callSuper = true)
public abstract class BasePageDTO extends ExportRow {


    @Schema(description = "当前页")
    private Integer current;

    @Schema(description = "每页显示条数")
    private Integer size;

    public <T> Page<T> buildPage() {
        int current = getCurrent() == null ? 1 : getCurrent();
        int size = getSize() == null ? Integer.MAX_VALUE : getSize();
        // 添加排序项
        return new Page<>(current, size);
    }
}
