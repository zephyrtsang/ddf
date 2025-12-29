package com.yelink.dfscommon.common.sort;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import org.springframework.util.CollectionUtils;

import java.util.List;


/**
 * 可进行列表排序的类
 * @author shiqidi
 */
public interface SortableList extends Sortable{

    /**
     * 获取带有自定义排序的 wrapper查询类
     * @param <T> 对应表的实体类
     * @return 配置入参
     */
    default <T extends Model<T>> QueryWrapper<T> sortWrapper() {
        List<SortDTO> sortList = getSortList();
        // 添加排序项
        QueryWrapper<T> wrapper = Wrappers.query();
        if(!CollectionUtils.isEmpty(sortList)) {
            // 1.驼峰 -> 下划线
            // 2.过滤
            // 3.组装
            sortList.stream()
                    .peek(e -> e.setColumn(StrUtil.toUnderlineCase(e.getColumn())))
                    .filter(e -> columnSet().contains(e.getColumn()))
                    .forEach(e -> {
                        if (e.getDesc()) {
                            wrapper.orderByDesc(e.getColumn());
                        } else {
                            wrapper.orderByAsc(e.getColumn());
                        }
                    });
        }
        return wrapper;
    }

    /**
     * 获取带有自定义排序的 wrapper查询类
     * @param clazz 实体类class
     * @return 配置入参
     */
    default <T extends Model<T>> QueryWrapper<T> sortWrapper(Class<T> clazz) {
        return sortWrapper();
    }
}
