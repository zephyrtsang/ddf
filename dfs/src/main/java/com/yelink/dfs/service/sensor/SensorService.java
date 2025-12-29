package com.yelink.dfs.service.sensor;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.sensor.SensorEntity;
import com.yelink.dfs.entity.sensor.SensorRecordDocument;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;


/**
 * Service
 *
 * @author zengzhengfu
 * @Date 2020-12-03 11:16
 */
public interface SensorService extends IService<SensorEntity> {

//    /**
//     * 添加
//     *
//     * @param sensorEntity
//     */
//    void add(SensorEntity sensorEntity);

    /**
     * 删除
     *
     * @param eui
     */
    void deleteByEui(String eui);

    /**
     * 分页条件查询设备列表
     *
     * @param pageSize
     * @param currentPage
     * @param eui
     * @param name
     * @param sensorType
     * @return
     */
    Page<SensorEntity> listByPage(int pageSize, int currentPage, String eui, String name, String sensorType);


    List<SensorEntity> getListByEuis(List<String> euis);

    void showName(List<SensorEntity> list);

    /**
     * 设备大屏
     *
     * @return
     */
    Page<SensorEntity> screenList(int pageSize, int currentPage);

    /**
     * 更新设备信息
     *
     * @param sensorEntity
     */
    void updateSensor(SensorEntity sensorEntity);

    /**
     * 入网数据
     *
     * @param sensorEntity
     */
    void sensorAccessNet(SensorEntity sensorEntity);

    /**
     * 测试数据
     *
     * @param sensorEntity
     */
    void measureMessage(SensorEntity sensorEntity);

    /**
     * 是否存在传感器
     *
     * @param eui
     * @return
     */
    boolean sensorExist(String eui);

    /**
     * 根据eui更新或者新增
     *
     * @param sensor
     */
    void saveOrUpdateByEui(SensorEntity sensor);

    /**
     * 通过fid查询到自带的传感器
     *
     * @param fid
     * @return
     */
    SensorEntity getByFid(Integer fid);

    /**
     * 关键设备状态监控
     *
     * @param pageSize
     * @param currentPage
     * @return
     */
    Page<SensorEntity> saftyList(int pageSize, int currentPage);

    /**
     * 添加采集器
     *
     * @param sensorEntity
     */
    void addEntity(SensorEntity sensorEntity);

    /**
     * 通过Eui查询sensor
     *
     * @param eui
     * @return
     */
    SensorEntity getByEui(String eui);

    /**
     * 批量处理设备消息
     *
     * @param sensorEntities
     */
    void measureBatchMessage(List<SensorEntity> sensorEntities);

    void getSensorRecordEntitiesAndSaveRedisAsync(List<SensorEntity> sensorEntities);

    List<SensorRecordDocument> getSensorRecordEntitiesAndSaveRedis(List<SensorEntity> sensorEntities);

    /**
     * 根据采集设备类型获取采集设备  后期界面改成弹窗选取数据，该方法需要弃用
     *
     * @param sensorType
     * @return
     */
    @Deprecated
    List<SensorEntity> getListBySensorType(String sensorType);

    List<SensorEntity> getTableExistEnumList();

    List<SensorEntity> getByEuiNames(String euiNames);

    /**
     * 采集设备excel导入
     *
     * @param
     * @return
     */
    void excelImport(MultipartFile file, String username);

    /**
     * 查询所有符合条件的采集设备（不分页）
     *
     * @param eui 设备编码
     * @param name 设备名称
     * @param sensorType 设备类型
     * @return 设备列表
     */
    List<SensorEntity> listAll(String eui, String name, String sensorType);
}
