package com.yelink.dfs.service.product;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.product.BaseProcedureDefModel;

import java.util.List;


/**
 * Service
 *
 * @author shiqidi
 */
public interface BaseProcedureDefService<T extends BaseProcedureDefModel> extends IService<T> {

    /**
     * 通过工序编码删除
     * @param procedureCode 工序编码
     */
    void removeByProcedureCode(String procedureCode);

    /**
     * 保存
     * @param defModel 模型
     * @param procedureCode 工序编码
     */
    void saveByProcedure(T defModel, String procedureCode);

    /**
     * 保存列表
     * @param defModels 模型集合
     * @param procedureCode 工序编码
     */
    void saveListByProcedure(List<T> defModels, String procedureCode);

    /**
     * 更新
     * @param defModel 模型
     * @param procedureCode 工序编码
     */
    void updateByProcedure(T defModel, String procedureCode);

    /**
     * 更新列表
     * @param defModels 模型集合
     * @param procedureCode 工序编码
     */
    void updateListByProcedure(List<T> defModels, String procedureCode);

    /**
     * 获取列表
     * @param procedureCode 工序编码
     * @return 列表
     */
    List<T> listByProcedure(String procedureCode);

    /**
     * 获取实例
     * @param procedureCode 工序编码
     * @return 实例
     */
    T oneByProcedure(String procedureCode);
}
