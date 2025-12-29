package com.yelink.dfscommon.common.sort;

import com.baomidou.mybatisplus.core.metadata.OrderItem;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfscommon.constant.ParamException;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @author shiqidi
 */
@Data
@EqualsAndHashCode(callSuper = true)
public abstract class BaseSortPageDTO extends BaseLimitCountPageDTO implements SortableList{

    @Schema(description = "排序项列表,按照数组先后进行排序")
    private List<SortDTO> sortList;
    /**
     * 获取带有自定义排序的 mp分页查询类
     * 执行this.page(dto.getSortPage(), wrapper)时，wrapper排序的优先级在page的后面
     * @param <T> 对应表的实体类
     * @return 分页配置入参
     */
    public <T extends Model<T>> Page<T> sortPage() {
        List<SortDTO> sortList = getSortList();
        // 添加排序项
        Page<T> r = super.buildPage();
        // 添加排序条件
        addSortQuery(sortList, r);
        return r;
    }

    /**
     * 获取带有自定义排序的 mp分页查询类
     * 执行this.page(dto.getSortPage(), wrapper)时，wrapper排序的优先级在page的后面
     * @param <T> 对应表的实体类
     * @return 分页配置入参
     */
    public <T extends Model<T>> Page<T> sortAndLimitPage(Class<T> clazz) {
        List<SortDTO> sortList = getSortList();
        // 添加排序项
        Page<T> r = super.limitPage(clazz);
        // 添加排序条件
        addSortQuery(sortList, r);
        return r;
    }

    /**
     * 添加排序条件
     */
    private <T extends Model<T>> void addSortQuery(List<SortDTO> sortList, Page<T> r) {
        if(!CollectionUtils.isEmpty(sortList)) {
            Map<String, String> columnMap = columnMap();
            Set<String> columnSet = columnMap.keySet();
            sortList.forEach(e -> {
                String column = e.getColumn();
                // 字段校验
                if (!columnSet.contains(column)) {
                    throw new ParamException(column + "字段不可排序");
                }
                // 可排序实体类字段转成表字段
                e.setColumn(columnMap.get(column));
            });
            // 添加排序配置
            List<OrderItem> orderItems = sortList.stream()
                    .filter(e -> e.getDesc() != null)
                    .map(e -> e.getDesc() ? OrderItem.desc(e.getColumn()) : OrderItem.asc(e.getColumn()))
                    .collect(Collectors.toList());
            r.addOrder(orderItems);
        }
    }

    /**
     * 获取带有自定义排序的 mp分页查询类
     * @param clazz 实体类class
     * @return 分页配置入参
     */
    public <T extends Model<T>> Page<T> sortPage(Class<T> clazz) {
        return sortPage();
    }
}
