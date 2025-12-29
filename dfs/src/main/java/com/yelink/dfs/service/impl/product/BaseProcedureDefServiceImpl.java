package com.yelink.dfs.service.impl.product;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.product.BaseProcedureDefModel;
import com.yelink.dfs.service.product.BaseProcedureDefService;
import org.springframework.util.CollectionUtils;

import java.lang.reflect.ParameterizedType;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Service
 *
 * @author shiqidi
 */
public abstract class BaseProcedureDefServiceImpl<M extends BaseMapper<T>, T extends BaseProcedureDefModel> extends ServiceImpl<M, T> implements BaseProcedureDefService<T> {

    /**
     * model真正的类型，lambdaQuery的时候需要传进去，不然报异常 can not find lambda cache for this entity
     */
    private final Class<T> clazz;

    @SuppressWarnings("unchecked")
    public BaseProcedureDefServiceImpl() {
        ParameterizedType type = (ParameterizedType)this.getClass().getGenericSuperclass();
        clazz = (Class<T>) type.getActualTypeArguments()[1];
    }

    @Override
    public void removeByProcedureCode(String procedureCode) {
        this.remove(Wrappers.lambdaQuery(clazz)
                .eq(BaseProcedureDefModel::getProcedureCode, procedureCode)
        );
    }

    @Override
    public void saveListByProcedure(List<T> defModels, String procedureCode) {
        if (CollectionUtils.isEmpty(defModels)) {
            return;
        }
        for (BaseProcedureDefModel defModel : defModels) {
            defModel.setId(null);
            defModel.setProcedureCode(procedureCode);
        }
        this.saveBatch(defModels);
    }
    @Override
    public void saveByProcedure(T defModel, String procedureCode) {
        if (Objects.isNull(defModel)) {
            return;
        }
        this.saveListByProcedure(Collections.singletonList(defModel), procedureCode);
    }

    @Override
    public void updateListByProcedure(List<T> defModels, String procedureCode) {
        this.removeByProcedureCode(procedureCode);
        this.saveListByProcedure(defModels, procedureCode);
    }
    @Override
    public void updateByProcedure(T defModel, String procedureCode) {
        if (Objects.isNull(defModel)) {
            return;
        }
        this.updateListByProcedure(Collections.singletonList(defModel), procedureCode);
    }

    @Override
    public List<T> listByProcedure(String procedureCode) {
        return this.list(Wrappers.lambdaQuery(clazz)
                .eq(BaseProcedureDefModel::getProcedureCode, procedureCode)
        );
    }

    @Override
    public T oneByProcedure(String procedureCode) {
        return this.getOne(Wrappers.lambdaQuery(clazz)
                .eq(BaseProcedureDefModel::getProcedureCode, procedureCode)
                .last("limit 1")
        );
    }
}
