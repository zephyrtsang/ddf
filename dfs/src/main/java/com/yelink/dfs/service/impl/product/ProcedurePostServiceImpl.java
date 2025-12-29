package com.yelink.dfs.service.impl.product;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.product.ProcedurePostEntity;
import com.yelink.dfs.mapper.product.ProcedurePostMapper;
import com.yelink.dfs.service.product.ProcedurePostService;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author shenzm
 * @Date 2022-09-21 10:40
 */
@Service
public class ProcedurePostServiceImpl extends ServiceImpl<ProcedurePostMapper, ProcedurePostEntity> implements ProcedurePostService {

    /**
     * 根据工序id获取工序人力信息
     * @return
     */
    @Override
    public List<ProcedurePostEntity> getListById(Integer id) {
        LambdaQueryWrapper<ProcedurePostEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ProcedurePostEntity::getProcedureId, id);
        return this.list(wrapper);
    }

    /**
     * 根据工序id删除对应工序人力信息
     *
     * @return
     */
    @Override
    public boolean deleteByProcedureId(Integer id) {
        LambdaQueryWrapper<ProcedurePostEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ProcedurePostEntity::getProcedureId, id);
        return this.remove(wrapper);
    }

    @Override
    public boolean saveEntity(ProcedurePostEntity entity) {
        LambdaQueryWrapper<ProcedurePostEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ProcedurePostEntity::getProcedureId, entity.getProcedureId());
        wrapper.eq(ProcedurePostEntity::getPostCode, entity.getPostCode());
        if (this.count(wrapper) > 0) {
            throw new ResponseException(RespCodeEnum.PROCEDURE_POST_IS_EXIST);
        }
        return  this.save(entity);
    }

}
