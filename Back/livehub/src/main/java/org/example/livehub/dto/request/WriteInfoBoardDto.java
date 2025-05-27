package org.example.livehub.dto.request;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class WriteInfoBoardDto {
    private Boolean important;
    private String title;
    private String content;
}
