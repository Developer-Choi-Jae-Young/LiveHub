package org.example.livehub.controller;

import lombok.RequiredArgsConstructor;
import org.example.livehub.dto.request.StreamInfoListDto;
import org.example.livehub.dto.response.StreamInfoDto;
import org.example.livehub.dto.response.StreamInfoViewDto;
import org.example.livehub.service.StreamInfoService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/streaminfo")
public class StreamInfoController {
    private final StreamInfoService streamInfoService;

    @GetMapping("/list")
    public ResponseEntity<List<StreamInfoDto>> selectStreamInfoList(@ModelAttribute StreamInfoListDto streamInfoListDto) {
        return new ResponseEntity<>(streamInfoService.selectStreamInfoList(streamInfoListDto), HttpStatus.OK);
    }

    @GetMapping("/view/{id}")
    public ResponseEntity<StreamInfoViewDto> selectStreamInfoView(@PathVariable int id) {
        return new ResponseEntity<>(streamInfoService.selectStreamInfoView(id), HttpStatus.OK);
    }
}
