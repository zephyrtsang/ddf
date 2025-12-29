package com.yelink.dfscommon.common.sort;

import cn.hutool.extra.spring.SpringUtil;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfscommon.mapper.CommonMapper;
import lombok.Setter;
import org.apache.commons.lang3.StringUtils;

/**
 * 用于限制自动count的page
 * @see BaseLimitCountPageDTO
 * @author idea
 */
public class LimitCountPage<T> extends Page<T> {
    private static final long LIMIT_NUM = 1000000L;
    @Setter
    private String tableName;

    public LimitCountPage(Class<T> clazz) {
        TableName annotation = clazz.getAnnotation(TableName.class);
        if(annotation != null) {
            this.tableName = annotation.value();
        }
    }
    public LimitCountPage(Integer current, Integer size, String tableName, Boolean formatImmediately) {
        super(current == null ? 1 : current, size == null ? Integer.MAX_VALUE : size);
        this.tableName = tableName;
        if(Boolean.TRUE.equals(formatImmediately)) {
            formatTotal();
        }
    }

    public void formatTotal() {
        if(StringUtils.isNotEmpty(this.tableName)) {
            long approximateTotal = getApproximateTotal();
            if(approximateTotal > LIMIT_NUM) {
                this.setSearchCount(false);
                this.setTotal(approximateTotal);
            }
        }
    }

    /**
     * 获取近似的total
     */
    public long getApproximateTotal() {
        CommonMapper mapper = SpringUtil.getBean(CommonMapper.class);
        return mapper != null? mapper.tableRowCount(tableName) : 0L;

    }
}
