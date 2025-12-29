package com.yelink.dfs.service.capacity;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.capacity.CapacityEntity;
import com.yelink.dfs.entity.capacity.DefaultCapacityEntity;
import com.yelink.dfs.entity.capacity.dto.CapacityGetDTO;
import com.yelink.dfs.entity.capacity.dto.CapacitySelectDTO;
import com.yelink.dfs.entity.capacity.dto.DefaultCapacityDTO;
import com.yelink.dfs.entity.capacity.dto.DefaultCapacityUpdateDTO;
import com.yelink.dfs.entity.capacity.dto.ImportDTO;
import com.yelink.dfs.entity.capacity.dto.ProductionResourceDTO;
import com.yelink.dfs.entity.capacity.vo.CapacityVO;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfscommon.common.service.ImportDataExtendService;
import com.yelink.dfscommon.entity.dfs.DictEntity;
import org.springframework.web.multipart.MultipartFile;

import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import java.util.Map;


/**
 * Service
 *
 * @author xiong
 * @Date 2021-08-18 16:12
 */
public interface CapacityService extends IService<CapacityEntity>, ImportDataExtendService {

    /***
     * 产能配置列表
     * @return
     */
    Page<CapacityEntity> getList(CapacitySelectDTO selectDTO);

    /***
     *产能配置新增
     * @param entity
     * @return
     */
    boolean addCapacity(CapacityEntity entity);

    /***
     * 产能配置修改
     * @param entity
     * @return
     */
    boolean editCapacity(CapacityEntity entity);

    /**
     * 产能配置详情
     *
     * @param capacityId
     * @return
     */
    CapacityEntity getDetail(Integer capacityId);

//    /**
//     * 导入
//     *
//     * @param file
//     * @param username
//     * @return
//     */
//    ImportDTO importExcel(MultipartFile file, String username);

    /**
     * 按条件查询导出
     *
     * @param response
     */
    void exportExcel(CapacitySelectDTO selectDTO, HttpServletResponse response) throws IOException;

    /**
     * 保存导入的列表
     *
     * @param list
     */
    void saveImport(List<CapacityEntity> list);


    /**
     * 查询工厂产能及每月标准产能
     * @return
     */
    List<DictEntity> getDefaultStandardCapacity();
    /**
     * 根据资源编号和物料编码查询对应的产线产能
     *
     * @param resourceCode
     * @param materialCode
     * @return
     */
    Double getYieldByCapacity(String resourceCode, String materialCode);

    /**
     * 查询默认产能
     *
     * @return
     */
    List<DictEntity> getDefaultCapacity();

    /**
     * 更新默认产能
     *
     */
    void updateDefaultCapacity(DefaultCapacityUpdateDTO updateDTO);

    void removeCapacityById(Integer capacityId);

    /**
     * 批量获取生产工单的产能
     * 如果找不到， 则向上找。 规则： 产线+物料 产能 -> 默认产线产能 -> 默认工厂产能
     * @param workOrderList 工单列表
     * @return map: 工单号 -> 产能
     */
    Map<String, CapacityVO> getWorkOrderListCapacity(List<WorkOrderEntity> workOrderList);

    /**
     * 获取产能
     *
     */
    CapacityEntity getCapacity(CapacityGetDTO selectDTO);

    /**
     * 获取工单的关联资源集合
     *
     */
    Map<Integer, List<ProductionResourceDTO>> getRelatedResourceByWorkOrder(List<String> workOrderNumbers);

    /**
     * 查询某基本单元类型下的默认产能
     *
     * @param
     * @return
     */
    List<DefaultCapacityEntity> getDefaultCapacityByIds(DefaultCapacityDTO defaultCapacityDTO);

    /**
     * 查询默认产能取值逻辑列表
     *
     * @return
     */
    List<DictEntity> getDefaultCapacityValueLogic();

    void delete(String capacityId);
}
