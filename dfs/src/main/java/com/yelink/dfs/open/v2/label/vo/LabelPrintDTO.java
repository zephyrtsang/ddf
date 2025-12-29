package com.yelink.dfs.open.v2.label.vo;

import com.yelink.dfscommon.entity.dfs.barcode.PrintElementTypeDTO;
import com.yelink.dfscommon.entity.dfs.barcode.PrintOptionDTO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * 标签打印  前端需要的对象
 * @author zhuangweiqin
 * @Date 2021-08-05 15:34
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class LabelPrintDTO {

    /**
     * 标签类型
     */
    private String ruleType;
    /**
     * 标签规则编号
     */
    private String ruleCode;
    /**
     * 标签内容
     */
    private List<ParamDto> panels;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class ParamDto{
        private Integer index;
        private Double height;
        private Double width;
        private Integer paperHeader;
        private Double paperFooter;
        private Double paperNumberLeft;
        private Double paperNumberTop;
        private Double gap;
        private Double column;
        private Double dpi;
        private Double columns;
        private Double lines;
        private Integer direction;

        private List<Content> printElements;
        @Data
        @Builder
        @AllArgsConstructor
        @NoArgsConstructor
        public static class Content{

            private PrintOptionDTO options;
            private PrintElementTypeDTO printElementType;
        }
    }

}

