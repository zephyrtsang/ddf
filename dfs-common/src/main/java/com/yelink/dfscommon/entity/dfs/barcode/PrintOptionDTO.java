package com.yelink.dfscommon.entity.dfs.barcode;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * 标签规则组成信息及打印时  前端需要的格式DTO
 *
 * @author yejiarun
 * @date 2021/8/4 19:26
 */

@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class PrintOptionDTO {

    /**
     * 唯一标识
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String uuid;

    /**
     * 组成信息编码 例如: {生产工单号}
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String field;

    /**
     * 组成信息示例数据
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String testData;

    /**
     * 打印信息
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String title;

    /**
     * 截取位数
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String sliceDigits;

    /**
     * 取值公式
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String valueFormula;

    /**
     * 模块编码
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String moduleCode;

    /**
     * 以下为前端使用hi-print插件的扩展字段,默认为空则不展示
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private Double left;
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private Double top;
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private Double height;
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private Double width;
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private Double fontSize;
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String fontWeight;
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String textContentVerticalAlign;
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private Boolean coordinateSync;
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String coordinate;
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private Boolean widthHeightSync;
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String widthHeight;
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String hideTitle;
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String fixed;
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String dataType;
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String fontFamily;
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String letterSpacing;
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String color;
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String backgroundColor;
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String textDecoration;
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String textAlign;
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String lineHeight;
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String transform;
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String zindex;
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String optionsGroup;
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String borderLeft;
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String borderTop;
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String borderRight;
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String borderBottom;
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String borderWidth;
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String borderColor;
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String contentPaddingLeft;
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String contentPaddingTop;
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String contentPaddingRight;
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String contentPaddingBottom;
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String textType;
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String barcodeMode;
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String qrCodeLevel;
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String pageBreak;
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String showInPage;
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String unShowInPage;
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String axis;
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String formatter;
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String styler;
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private Double right;
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private Double bottom;
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private Double vcenter;
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private Double hcenter;
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String src;
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String narrowStripWidth;
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String textPosition;
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String hibarcodeTitle;
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String qrcodeType;

}
