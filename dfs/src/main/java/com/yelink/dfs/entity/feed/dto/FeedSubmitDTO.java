package com.yelink.dfs.entity.feed.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * 提交上料 入参
 * @author idea
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class FeedSubmitDTO {

    @NotNull
    private String workOrderNumber;

    @NotNull
    private String materialMatching;

    /**
     * 工序id
     */
    private Integer craftProcedureId;

    /**
     * 工位id
     */
    @NotNull
    private Integer fid;

    @NotEmpty
    @Valid
    private List<Record> records;

    @Data
    public static class Record {
        @NotNull
        private String materialCode;

        @NotNull
        private Double num;
    }
}
