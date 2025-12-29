package com.yelink.dfs.service.statement;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.entity.statement.dto.ProcedureStatementSelectDTO;
import com.yelink.dfs.entity.statement.vo.ProcedureStatementVO;


/**
 * Service
 *
 * @author zengzhengfu
 * @Date 2021-02-22 17:23
 */
public interface ProcedureStatementService {


    /**
     * 查询数据
     *
     * @param selectDTO
     * @return
     */
    Page<ProcedureStatementVO> getList(ProcedureStatementSelectDTO selectDTO);
}
