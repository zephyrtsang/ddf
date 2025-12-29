package com.yelink.dfscommon.pojo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema
public class PageBaseReq {

    @Schema(description = "页数，默认为1")
    private Integer current = 1;

    @Schema(description = "每页大小")
    private Integer size = 10;

    public Integer getSize() {
//        if(size == null || size <= 0 || size >= 200){
//            size = 10;
//        }
        return size;
    }

    public Integer getCurrent() {
        if(current == null || current <= 0){
            current = 1;
        }
        return current;
    }
}