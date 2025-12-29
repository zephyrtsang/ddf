package com.yelink.fakedata.service;


/**
 * Service
 *
 * @author zhuangweiqin
 * @Date 2021-08-05 15:34
 */
public interface CreateDataService {

    /**
     * 生成工单数据
     *
     */
    void createWorkOrderData();

    void effectedWorkOrderData();
    
    void investmentWorkOrderData();


    void createProcedureData(Integer flowCodeCount);


    void createMaintainData();
    
}
