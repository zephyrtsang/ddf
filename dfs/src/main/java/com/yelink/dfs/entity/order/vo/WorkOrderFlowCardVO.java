package com.yelink.dfs.entity.order.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @author shenzm
 * @Description 康居人流程卡打印
 * @Date 2022/3/29 17:56
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class WorkOrderFlowCardVO {
   /**
    * 单据模板地址
    */
   private String fileAddress;

   /**
    * 单据名称
    */
   private String fileName;
   /**
    * 成品码列表
    */
   private List<String>  flowCardCodes;
}
