package com.yelink.dfscommon.common.sort;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfscommon.utils.FieldUtil;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Collection;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * 查询的DTO继承后，可根据 dto属性, 生成特定的IPage参数
 *   a.全部为空 && 近似值 > 100w  -> page 不走mp的自动count。
 *   b.不全部为空 -> page按照原本的逻辑。
 *   用法与BaseSortPageDTO类似
 * @author shiqidi
 */
@Data
@EqualsAndHashCode(callSuper = true)
public abstract class BaseLimitCountPageDTO extends BasePageDTO{
    private static final Set<String> FIELD_NAME_SET = Stream.of(
            Arrays.asList(BasePageDTO.class.getDeclaredFields()),
            Arrays.asList(BaseLimitCountPageDTO.class.getDeclaredFields())
    ).flatMap(Collection::stream).map(Field::getName).collect(Collectors.toSet());

    public <T> LimitCountPage<T> limitPage(Class<T> clazz) {
        Page<T> p = super.buildPage();
        LimitCountPage<T> r = new LimitCountPage<>(clazz);
        BeanUtil.copyProperties(p, r);
        // 当带有条件时, 不走近似值逻辑
        if(FieldUtil.objectIsNull(this, FIELD_NAME_SET)) {
            r.formatTotal();
        }
        return r;
    }


}
