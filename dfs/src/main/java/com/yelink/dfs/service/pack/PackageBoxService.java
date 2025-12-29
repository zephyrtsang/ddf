package com.yelink.dfs.service.pack;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.order.dto.WorkOrderInspectionPackageSelectDTO;
import com.yelink.dfs.entity.order.vo.InspectionPackageCountVO;
import com.yelink.dfs.entity.pack.PackageBoxEntity;
import com.yelink.dfs.entity.pack.dto.PackageBoxAddDTO;
import com.yelink.dfs.entity.pack.dto.PackageBoxBatchAddDTO;
import com.yelink.dfs.entity.pack.dto.PackageBoxPrintBagDTO;
import com.yelink.dfs.entity.pack.dto.PackageBoxSelectDTO;
import com.yelink.dfs.entity.pack.dto.PackageUnpackDTO;
import com.yelink.dfs.entity.pack.vo.PackageBoxViewVO;
import com.yelink.dfs.open.v1.locationMachine.dto.PackageBoxOpenSelectDTO;
import com.yelink.dfs.open.v1.locationMachine.dto.PackageCompleteDTO;
import com.yelink.dfs.open.v1.locationMachine.dto.PackageCreateBoxDTO;
import com.yelink.dfs.open.v1.locationMachine.dto.PackageNumUpdateDTO;
import com.yelink.dfs.open.v1.locationMachine.dto.PackageScanDTO;
import com.yelink.dfscommon.entity.dfs.barcode.PrintDTO;
import com.yelink.dfscommon.utils.PageData;

import java.util.List;

/**
 * @description:
 * @author: shuang
 * @time: 2023/3/3
 */
public interface PackageBoxService extends IService<PackageBoxEntity> {

    /**
     * 包装追溯-包装视图列表
     *
     * @param selectDTO
     * @return
     */
    PageData<PackageBoxViewVO> listWorkPackageBox(PackageBoxSelectDTO selectDTO);

    /**
     * 包装追溯-包装视图列表-详情
     *
     * @param boxId
     * @return
     */
    PackageBoxViewVO getPackageBoxById(Integer boxId);

    /**
     * 通用包装工位机-生成箱标
     *
     * @return
     */
    PackageBoxEntity createBox(PackageCreateBoxDTO dto);

    /**
     * 通用包装工位机-扫码,添加关联
     *
     * @param scanCode
     * @param boxNumber
     * @param workOrderNumber
     * @param facId
     * @param packageLevelId
     * @param enableScanSnAdd 产品支持扫码添加
     */
    void packageScanSn(String scanCode, String boxNumber, String workOrderNumber, Integer facId, Integer packageLevelId, Boolean enableScanSnAdd);


    /**
     * 通用包装工位机-移除此箱
     *
     * @param nameplateSn
     * @param boxNumber
     * @param facId
     */
    void generalPackageRemoveRelation(String nameplateSn, String boxNumber, String workOrderNumber, Integer facId, String relateType);

    /**
     * getPackageBox
     *
     * @param boxNumber
     * @param workOrderNumber
     * @return
     */
    PackageBoxEntity getPackageBoxByNumber(String boxNumber, String workOrderNumber);

    PackageBoxEntity getPackageBoxByNumber(String boxNumber, String relateNumber, String relateType);

    /**
     * 根据打印状态查询工单关联的包装列表
     * @param states
     * @param workOrderNumber
     * @param packageLevelId
     * @return
     */
    List<PackageBoxEntity> listPackageBox(String workOrderNumber, String states, Integer packageLevelId);

    List<PackageBoxEntity> generalListPackageBox(String workOrderNumber, String states, Integer packageLevelId);


    /**
     * 更新盒子状态
     * @param boxId
     * @param state
     */
    void updateBoxState(Integer boxId, int state);

    /**
     * 完成包装
     *
     * @param dto
     */
    Boolean generalPackageComplete(PackageCompleteDTO dto);

    /**
     * 通用拆箱工位机-扫码,得到容器sn
     *
     * @param scanCode
     * @param workOrderNumber
     * @return
     */
    PackageBoxEntity generalsUnpackingScanCodeGetPackageBox(String scanCode, String workOrderNumber, Integer packageLevelId);

    /**
     * 通用拆箱工位机-扫码,得到sn
     *
     * @param scanCode
     * @param boxNumber
     * @param workOrderNumber
     * @param packageLevelId
     * @return
     */
    String generalUnpackingScanCodeGetSn(String scanCode, String boxNumber, String workOrderNumber, Integer packageLevelId);

    /**
     * 通用拆箱工位机-确定拆箱
     *
     * @param packageUnpacking
     */
    void generalUnpackingConfirm(PackageUnpackDTO packageUnpacking, String username);

    /**
     * 通用拆箱工位机-整箱拆分
     *
     * @param packageUnpacking
     */
    void generalUnpackingWholeBoxSplit(PackageUnpackDTO packageUnpacking, String username);

    /**
     * 通用包装工位机 打印-返回数据 增加工序过站记录
     * @param boxNumber
     * @param workOrderNumber
     * @param ruleId
     * @return
     */
    PrintDTO printPackage(String boxNumber, String workOrderNumber, Integer ruleId);

    PrintDTO printBag(PackageBoxPrintBagDTO packageBoxPrintBagDTO, String username);

    PrintDTO printBox(PackageBoxPrintBagDTO packageBoxPrintBagDTO, String username);

    /**
     * 质检包装工位机: 查询左上角的计划总数、已完成数据、本工序过站数、包装箱、包装数
     *
     * @param selectDTO
     * @return
     */
    InspectionPackageCountVO inspectionPackageSelectCount(WorkOrderInspectionPackageSelectDTO selectDTO);

    /**
     * 质检包装工位机, 包装，并添加包装记录，包装完成
     *
     * @param packageBox
     */
    void inspectionPackageBox(PackageBoxAddDTO packageBox);

    void addPackageBox(PackageBoxAddDTO packageBox);

    void generalMachePackageComplete(String boxNumber, String workOrderNumber, String username);

    void generalMachePackageRemoveRelation(Integer id);

    void packageScanCode(PackageScanDTO dto);

    /**
     * 批量新增包装码
     */
    void batchAddPackageCode(PackageBoxBatchAddDTO packageBoxBatchAddDTO, String userName);

    void packageScanRelevanceCode(PackageScanDTO dto);

    void packageRemoveAllRelation(PackageCompleteDTO dto);

    List<PackageBoxEntity> listPackageBox(PackageBoxOpenSelectDTO dto);

    Boolean packageUnboxing(PackageCompleteDTO dto);

    void updateBatchNum(PackageNumUpdateDTO dto);

    PackageBoxEntity deleteById(Integer id);
}
