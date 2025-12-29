package com.yelink.dfs.service.receipt;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.receipt.ReceiptProjectContractEntity;
import com.yelink.dfs.open.v1.receipt.dto.ReceiptProjectContractDTO;
import com.yelink.dfscommon.dto.pms.ProjectOrderSelect2DTO;
import com.yelink.dfscommon.dto.pms.ProjectOrderSelectDTO;

import java.util.List;


/**
 * @author wuzhipan
 * @Date 2023-10-11 20:01
 */
public interface ReceiptProjectContractService extends IService<ReceiptProjectContractEntity> {

    Boolean saveRPC(ReceiptProjectContractEntity entity);

    List<ReceiptProjectContractEntity> openList(ReceiptProjectContractDTO params);

    void delete(String type, String relationNumber);

    List<ReceiptProjectContractEntity> getListByOrder(ProjectOrderSelectDTO dto);

    List<String> getListByProject(ProjectOrderSelect2DTO dto);
}
