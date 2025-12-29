package com.yelink.dfs.service.order;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.order.CustomerMaterialListEntity;
import com.yelink.dfs.entity.order.dto.CustomerMaterialBatchUpdateDTO;
import com.yelink.dfs.open.v1.production.dto.CustomerMaterialListSelectDTO;
import com.yelink.dfs.open.v2.customer.dto.CustomerMaterialQueryDTO;
import com.yelink.dfscommon.entity.CommonType;
import org.springframework.web.multipart.MultipartFile;

import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;


/**
 * Service
 *
 * @author xiong
 * @Date 2021-04-06 21:00
 */
public interface CustomerMaterialListService extends IService<CustomerMaterialListEntity> {

    Page<CustomerMaterialListEntity> list(CustomerMaterialListSelectDTO selectDTO);

    List<CommonType> getAllState();

    CustomerMaterialListEntity removeEntityById(String materialCode, String customerCode);

    void exportTemplate(HttpServletResponse response) throws IOException;

    void uploadCustomerMaterialList(MultipartFile file, String username);

    void batchUpdateSupplierMaterials(CustomerMaterialBatchUpdateDTO batchUpdateDTO);

    Page<CustomerMaterialListEntity> getList(CustomerMaterialQueryDTO dto);
}
