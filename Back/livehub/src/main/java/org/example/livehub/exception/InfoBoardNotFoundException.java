package org.example.livehub.exception;

/**
 * 공지사항을 찾을 수 없을 때 발생하는 예외
 */
public class InfoBoardNotFoundException extends RuntimeException {
    public InfoBoardNotFoundException(String message) {
        super(message);
    }
}
