package com.yelink.dfs.service.impl.sys;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.common.TableIndexEntity;
import com.yelink.dfs.mapper.sys.TableIndexMapper;
import com.yelink.dfs.service.sys.TableIndexService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * @author zhuang
 * @Date 2021/4/25
 */
@Service
@AllArgsConstructor
@Slf4j
public class TableIndexServiceImpl extends ServiceImpl<TableIndexMapper, TableIndexEntity> implements TableIndexService {

}
