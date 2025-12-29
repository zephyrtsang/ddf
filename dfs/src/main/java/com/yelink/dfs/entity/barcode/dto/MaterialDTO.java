package com.yelink.dfs.entity.barcode.dto;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.yelink.dfs.entity.product.BomEntity;
import com.yelink.dfs.entity.product.dto.MaterialRelateDataDTO;
// import com.yelink.dfscommon.annotation.LogTag;
import com.yelink.oplog.annotation.OpLogField;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * @author zhuangweiqin
 * @Date 2021-04-14 14:20
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class MaterialDTO extends Model<MaterialDTO> {

    private static final long serialVersionUID = 1L;

    /**
     * 物料ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 状态（1-创建 2-启用 3-停用 4-废弃）
     */
    private Integer state;

    /**
     * 物料编码（根据生成规则生成或输入）
     */
    private String code;

    /**
     * 物料类型
     */
    private Integer type;

    /**
     * 物料名称
     */
    private String name;

    /**
     * 物料规格
     */
    private String standard;

    /**
     * 单位
     */
    private String comp;

    /**
     * 描述
     */
    private String bomDescribe;

    /**
     * 版本
     */
    private String version;

    /**
     * 分类（采购品-purchase  生产品-product）
     */
    private String sort;

    /**
     * 更新人
     */
    private String updateBy;

    /**
     * 创建人
     */
    private String createBy;

    /**
     * 更新时间
     */
    private Date updateTime;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 子物料
     */
    @TableField(exist = false)
    private List<MaterialDTO> materialEntities;

    /**
     * 成品/半成品 关联的bom清单
     */
    @TableField(exist = false)
    private List<BomEntity> bomEntities;

    /**
     * 保存原料列表数据(0-否   1-是)
     */
    @TableField(exist = false)
    private Integer saveBom;

    /**
     * 数量
     */
    @TableField(exist = false)
    private Double quantity;

    /**
     * 创建人姓名
     */
    @TableField(exist = false)
    private String createByNickname;

    /**
     * 状态名称
     */
    @TableField(exist = false)
    // @LogTag(name = "状态")
    @OpLogField(name = "状态")
    private String stateName;
    /**
     * 实际数量
     */
    @TableField(exist = false)
    private Double actualQuantity;
    /**
     * 单价
     */
    @TableField(exist = false)
    private BigDecimal price;
    /**
     * 物料需要停用/废弃时，关联的数据
     */
    @TableField(exist = false)
    List<MaterialRelateDataDTO> materialRelateDataDTOS;

    /**
     * 类型名称
     */
    @TableField(exist = false)
    private String typeName;

    /**
     * 分类名称
     */
    @TableField(exist = false)
    // @LogTag(name = "分类")
    @OpLogField(name = "分类")
    private String sortName;

    @Override
    public Serializable pkVal() {
        return this.id;
    }

}
