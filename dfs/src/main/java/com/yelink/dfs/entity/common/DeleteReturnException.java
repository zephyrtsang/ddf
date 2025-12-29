package com.yelink.dfs.entity.common;

import lombok.Getter;

/**
 * @author idea
 */
public class DeleteReturnException extends RuntimeException {

    @Getter
    private final String detail;

    public DeleteReturnException(String message, String detail) {
        super(message);
        this.detail = detail;
    }
}
