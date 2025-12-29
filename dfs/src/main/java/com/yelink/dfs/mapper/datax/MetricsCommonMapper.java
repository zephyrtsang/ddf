package com.yelink.dfs.mapper.datax;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.yelink.dfs.constant.DsName;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 指标库通用的mapper
 * @author idea
 */
@DS(DsName.METRICS)
public interface MetricsCommonMapper {

    /**
     * 判读试图 是否存在
     * @param view 视图名
     * @return 是否存在
     */
    @Select("SELECT count(1) from information_schema.`TABLES` WHERE table_name = #{view} and table_schema = ( SELECT DATABASE () ) LIMIT 1")
    boolean exitView(@Param("view") String view);

}
