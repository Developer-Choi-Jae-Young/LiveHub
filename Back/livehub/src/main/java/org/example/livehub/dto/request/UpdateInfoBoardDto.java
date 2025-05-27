package org.example.livehub.dto.request;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateInfoBoardDto {
    private String title;
    private String content;
    private boolean importent;
}
