package com.yelink.dfs.mapper.pack;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yelink.dfs.entity.pack.PackageTempRelateCodeEntity;
import org.apache.ibatis.annotations.Mapper;

/**
 * 临时保存可以被包装码(DfsPackageTempRelateCode)表数据库访问层
 *
 * @author makejava
 * @since 2024-03-29 11:10:02
 */
@Mapper
public interface PackageTempRelateCodeMapper extends BaseMapper<PackageTempRelateCodeEntity> {

}

