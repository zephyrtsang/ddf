package com.yelink.dfs.entity.order.dto;

import com.yelink.dfscommon.entity.ams.PurchaseEntity;
import com.yelink.dfscommon.entity.ams.PurchaseRequestEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @description: 前端传采购信息实体类
 * @author: zhuangwq
 * @create: 2021-07-20 16:34
 **/
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class PurchaseInfoDTO {

    private List<PurchaseEntity> purchaseEntities;
    private List<PurchaseRequestEntity> requestEntities;

}
