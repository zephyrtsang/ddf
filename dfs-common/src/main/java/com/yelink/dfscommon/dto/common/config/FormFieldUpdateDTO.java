package com.yelink.dfscommon.dto.common.config;

import com.yelink.dfscommon.constant.Constants;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.apache.commons.lang3.StringUtils;

import java.io.Serializable;
import java.util.List;

/**
 *
 * @author sunwu
 * @Date 2022/11/1 15:12
 */
@Builder
@Data
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class FormFieldUpdateDTO implements Serializable {

    /**
     * 配置的全路径编码
     */
    @Schema(description = "配置的全路径编码")
    private String fullPathCode;

    /**
     * 需要更新的表单字段列表
     */
    @Schema(description = "需要更新的表单字段列表")
    private List<FieldUpdateDTO> updateFieldList;

    /**
     * 是否同步更新同单据的字段
     */
    @Schema(description = "是否同步更新同单据的字段")
    private Boolean isSyncSameOrderFieldName;

    @Builder
    @Data
    public static class FieldUpdateDTO {
        /**
         * 字段编码
         */
        @Schema(description = "字段编码")
        private String fieldCode;
//        /**
//         * 字段类型编码
//         */
//        @Schema(description = "字段类型编码")
//        private String typeCode;
        /**
         * 可自定义重命名编辑的字段名称
         */
        @Schema(description = "可自定义重命名编辑的字段名称")
        private String fieldName = "";

        @Schema(description = "模块编码")
        private String moduleCode;

        public String getModuleCode() {
            if (StringUtils.isBlank(moduleCode)) {
                return Constants.BASE_FIELD;
            }
            return moduleCode;
        }

    }

}
