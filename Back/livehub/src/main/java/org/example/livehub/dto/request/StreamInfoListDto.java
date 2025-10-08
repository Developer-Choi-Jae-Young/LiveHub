package org.example.livehub.dto.request;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class StreamInfoListDto {
    private String category = ""; // defaultValue = ""
    private String search = "";   // defaultValue = ""
    private int page = 0;         // defaultValue = "0"
    private int size = 10;        // defaultValue = "10"
}
