package com.yelink.dfs.entity.product.dto;

import com.yelink.dfs.entity.product.MaterialTypeConfigFieldEntity;
import com.yelink.dfscommon.entity.dfs.DictEntity;
import com.yelink.dfscommon.entity.dfs.MaterialTypeConfigAttributeEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import jakarta.validation.Valid;
import java.util.List;

/**
 * @author xiong
 * @Date 2022/3/2 14:49
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class MaterialTypeAddDTO {
    private static final long serialVersionUID = 1L;

    @Valid
    private DictEntity dictEntity;


    /**
     * 可配置字段列表
     */
    private List<MaterialTypeConfigFieldEntity> materialTypeConfigFieldEntityList;

    /**
     * 物料属性配置列表
     */
    private List<MaterialTypeConfigAttributeEntity> materialTypeConfigAttributeEntityList;

}
