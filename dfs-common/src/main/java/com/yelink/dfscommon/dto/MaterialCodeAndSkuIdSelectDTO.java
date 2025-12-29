package com.yelink.dfscommon.dto;

import com.yelink.dfscommon.constant.Constants;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Objects;

/**
 * @author sunwu
 * @Date 2023/3/3 15:53
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MaterialCodeAndSkuIdSelectDTO {
    /**
     * 物料code
     */
    private String materialCode;
    /**
     * skuId
     */
    private Integer skuId;

    public Integer getSkuId(){
        if (skuId == null) {
            return Constants.SKU_ID_DEFAULT_VAL;
        }
        return skuId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        MaterialCodeAndSkuIdSelectDTO that = (MaterialCodeAndSkuIdSelectDTO) o;
        return Objects.equals(materialCode, that.materialCode) && Objects.equals(getSkuId(), that.getSkuId());
    }

    @Override
    public int hashCode() {
        return Objects.hash(materialCode, getSkuId());
    }
}
