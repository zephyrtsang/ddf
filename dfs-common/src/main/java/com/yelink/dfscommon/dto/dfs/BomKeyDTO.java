package com.yelink.dfscommon.dto.dfs;

import com.yelink.dfscommon.constant.Constants;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.util.Objects;

/**
 * @author zhenghengqiu
 * @Date 2023/2/16 9:43
 */
@Builder
@ToString
@NoArgsConstructor
@Getter
@Setter
public class BomKeyDTO {

    /**
     * 物料编码
     */
    @Schema(description = "物料编码")
    private String materialCode;
    /**
     * 物料特征参数ID
     */
    @Schema(description = "物料特征参数ID")
    private Integer skuId;

    public BomKeyDTO(String materialCode) {
        this.materialCode = materialCode;
        this.skuId = Constants.SKU_ID_DEFAULT_VAL;
    }

    public BomKeyDTO(String materialCode, Integer skuId) {
        this.materialCode = materialCode;
        if (skuId == null) {
            this.skuId = Constants.SKU_ID_DEFAULT_VAL;
        } else {
            this.skuId = skuId;
        }
    }

    public Integer getSkuId(){
        if (skuId == null) {
            return Constants.SKU_ID_DEFAULT_VAL;
        }
        return skuId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        BomKeyDTO bomKeyDTO = (BomKeyDTO) o;
        return Objects.equals(materialCode, bomKeyDTO.materialCode) && Objects.equals(getSkuId(), bomKeyDTO.getSkuId());
    }

    @Override
    public int hashCode() {
        return Objects.hash(materialCode, getSkuId());
    }
}
