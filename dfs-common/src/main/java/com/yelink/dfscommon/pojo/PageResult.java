package com.yelink.dfscommon.pojo;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author sunwu
 * @Date 2022/5/23 11:17
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PageResult<T> {
    /**
     * 当前页
     */
    @Schema(description = "当前页")
    private long current = 1;
    /**
     * 每页显示条数，默认 10
     */
    @Schema(description = "每页显示条数，默认 10")
    private long size = 10;
    /**
     * 总数
     */
    @Schema(description = "总数")
    private long total = 0;
    /**
     * 查询数据列表
     */
    @Schema(description = "查询数据列表")
    private List<T> records;
    /**
     * 总页数
     */
    @Schema(description = "总页数")
    private long pages;

    public PageResult(long current, long size, long total, List<T> records) {
        this.current = current;
        this.total = total;
        this.size = size;
        this.records = records;
    }

    public PageResult(Page<T> page) {
        this(page.getCurrent(), page.getSize(), page.getTotal(), page.getRecords());
    }

    public long getPages() {
        if (getSize() == 0) {
            return 0L;
        }
        long pages = getTotal() / getSize();
        if (getTotal() % getSize() != 0) {
            pages++;
        }
        return pages;
    }
}
