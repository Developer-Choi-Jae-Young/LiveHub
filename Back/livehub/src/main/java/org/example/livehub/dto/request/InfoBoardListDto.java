package org.example.livehub.dto.request;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class InfoBoardListDto {
    int page;
    int size;
    String search;
    String important;
}
