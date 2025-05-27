package org.example.livehub.dto.response;

import lombok.*;

import java.util.Date;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class InfoBoardDto {
    private long id;
    private String title;
    private String important;
    private int views;
    private Date date;
    private String content;
}
