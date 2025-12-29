package com.yelink.dfs.mapper.common;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yelink.dfs.entity.common.VersionChangeRecordEntity;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * @author idea
 */
public interface VersionChangeRecordMapper extends BaseMapper<VersionChangeRecordEntity> {

    /**
     * 获取最大的变更次数
     * @param relateType 关联类型
     * @param firstId 根id
     * @return 最大的变更次数
     */
    @Select("SELECT ifNULL(max(change_count), 0) from dfs_version_change_record WHERE relate_type = #{relateType} and first_id = #{firstId};")
    Integer getMaxChangeCount(@Param("relateType") String relateType, @Param("firstId") Integer firstId);
}
