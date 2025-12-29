package com.yelink.dfs.service.model;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.model.AreaEntity;
import com.yelink.dfs.entity.model.vo.ExcelLogVO;
import com.yelink.dfs.open.v1.model.dto.AreaSelectDTO;
import org.springframework.web.multipart.MultipartFile;

import java.util.Collection;
import java.util.Map;


/**
 * Service
 *
 * @author zengzhengfu
 * @Date 2020-12-03 11:01
 */
public interface AreaService extends IService<AreaEntity> {

    /**
     * 分页条件查询厂区列表
     *
     * @return
     */
    Page<AreaEntity> list(AreaSelectDTO selectDTO);

    /**
     * 删除厂区并判断是否有关联车间
     *
     * @param id
     * @param username
     * @return
     */
    AreaEntity deleteById(Integer id, String username);

    /**
     * 添加厂区并判断编号是否重复
     *
     * @param entity
     * @return
     */
    void addEntity(AreaEntity entity);

    /**
     * 查询厂区详情
     *
     * @param id
     * @return
     */
    AreaEntity detail(Integer id);

    /**
     * 通过编码获取示例
     * @param instanceCode
     * @return
     */
    AreaEntity getByCode(String instanceCode);

    /**
     * 通过名称获取实例
     * @param name 名称
     * @return 实例
     */
    AreaEntity getByName(String name);

    /**
     * 获取id: 实例的 map
     * @param ids id集合
     * @return map
     */
    Map<Integer, AreaEntity> getMapByIds(Collection<Integer> ids);

    /**
     * 导入
     * @param file 文件
     * @return 日志
     */
    ExcelLogVO importData(MultipartFile file);

}
