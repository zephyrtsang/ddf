package com.yelink.dfs.entity.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author zengzhengfu
 * @Date 2020-12-03 11:10
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ModelSnapshot {

    private static final long serialVersionUID = 1L;

    /**
     * 公司id
     */
    private Integer cid;
    /**
     * 公司名称
     */
    private String cname;
    /**
     * 公司地址
     */
    private String cplace;
    /**
     * 公司负责人真实姓名
     */
    private String cmagNickname;
    /**
     * 公司负责人账号
     */
    private String cmagName;
    /**
     * 公司负责人联系方式
     */
    private String cmagPhone;
    /**
     * 厂区id
     */
    private Integer aid;
    /**
     * 厂区编码
     */
    private String acode;
    /**
     * 厂区名称
     */
    private String aname;
    /**
     * 厂区地址
     */
    private String aplace;
    /**
     * 厂区负责人真实姓名
     */
    private String amagNickname;
    /**
     * 厂区负责人账号
     */
    private String amagName;
    /**
     * 厂区负责人联系方式
     */
    private String amagPhone;
    /**
     * 车间id
     */
    private Integer gid;
    /**
     * 车间编码
     */
    private String gcode;
    /**
     * 车间名称
     */
    private String gname;
    /**
     * 车间地址
     */
    private String gplace;
    /**
     * 车间员真实姓名
     */
    private String gmagNickname;
    /**
     * 车间员账号
     */
    private String gmagName;
    /**
     * 车间员手机号码
     */
    private String gmagPhone;
    /**
     * 工作中心id
     */
    private Integer workCenterId;
    /**
     * 工作中心编码
     */
    private String workCenterCode;
    /**
     * 工作中心名称
     */
    private String workCenterName;
    /**
     * 班组id
     */
    private Integer teamId;
    /**
     * 班组编码
     */
    private String teamCode;
    /**
     * 班组名称
     */
    private String teamName;
    /**
     * 产线id
     */
    private Integer productionLineId;
    /**
     * 产线编码
     */
    private String productionLineCode;
    /**
     * 产线名称
     */
    private String productionLineName;
    /**
     * 产线地址
     */
    private String productionLinePlace;
    /**
     * 产线负责人真实姓名
     */
    private String productionLineMagNickName;
    /**
     * 产线负责人姓名
     */
    private String productionLineMagName;
    /**
     * 产线负责人手机号码
     */
    private String productionLineMagPhone;
    /**
     * 产线分支id
     */
    private Integer sublineId;
    /**
     * 产线分支名称
     */
    private String sublineName;

    /**
     * 设施id
     */
    private Integer fid;
    /**
     * 设施名称
     */
    private String fname;
    /**
     * 设施编码
     */
    private String fcode;
    /**
     * 设施经度
     */
    private String flat;
    /**
     * 设施纬度
     */
    private String flng;
    /**
     * 设施海拔
     */
    private String falt;
    /**
     * 设施地址
     */
    private String fplace;
    /**
     * 设施图片
     */
    private String fimgUrl;
    /**
     * 设施负责人真实姓名
     */
    private String fmagNickname;
    /**
     * 设施负责人账号
     */
    private String fmagName;
    /**
     * 设施负责人手机号码
     */
    private String fmagPhone;
    /**
     * 类型1编码
     */
    private Integer typeOneCode;
    /**
     * 类型1编码名称
     */
    private String typeOneName;

    /**
     * 设备id
     */
    private Integer deviceId;
    /**
     * 设备编码
     */
    private String deviceCode;
    /**
     * 设备名称
     */
    private String deviceName;
    /**
     * 设备地址
     */
    private String devicePlace;
    /**
     * 设备负责人
     */
    private String deviceMagName;
    /**
     * 设备负责人真实姓名
     */
    private String deviceMagNickName;
    /**
     * 设备负责人电话号码
     */
    private String deviceMagPhone;
    /**
     * 设备类型id
     */
    private Integer deviceModelId;
    /**
     * 工单id
     */
    private Integer workOrderId;

    /**
     * 工单名称
     */
    private String workOrderName;
    /**
     * 工单编号
     */
    private String workOrderNumber;
    /**
     * 销售订单编号
     */
    private String saleOrderNumber;
    /**
     * 影响工时
     */
    private Double influenceWorkHour;
    /**
     * 生产订单编号
     */
    private String productOrderNumber;
    /**
     * 物料id
     */
    private Integer materialId;
    /**
     * 物料名称
     */
    private String materialName;
    /**
     * 物料编号
     */
    private String materialCode;
    /**
     * 物料编号
     */
    private String materialStandard;
    /**
     * 物料批次
     */
    private String materialBatch;
    /**
     * 备注
     */
    private String remark;

}
