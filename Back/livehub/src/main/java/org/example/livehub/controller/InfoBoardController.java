package org.example.livehub.controller;

import lombok.RequiredArgsConstructor;
import org.example.livehub.dto.request.InfoBoardListDto;
import org.example.livehub.dto.request.UpdateInfoBoardDto;
import org.example.livehub.dto.request.WriteInfoBoardDto;
import org.example.livehub.dto.response.InfoBoardDto;
import org.example.livehub.service.InfoBoardService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/infoboard")
@RequiredArgsConstructor
public class InfoBoardController {
    private final InfoBoardService infoBoardService;

    @GetMapping("/list")
    public ResponseEntity<List<InfoBoardDto>> getList(@ModelAttribute InfoBoardListDto infoBoardListDto) {
        return new ResponseEntity<>(infoBoardService.selectInfoBoardList(infoBoardListDto), HttpStatus.OK);
    }

    @PostMapping("/write")
    public ResponseEntity<String> saveInfoBoard(@RequestBody WriteInfoBoardDto writeInfoBoardDto) {
        return new ResponseEntity<>(infoBoardService.saveInfoBoard(writeInfoBoardDto), HttpStatus.OK);
    }

    @GetMapping("/count")
    public ResponseEntity<Integer> getListCount() {
        return new ResponseEntity<>(infoBoardService.selectInfoBoardListCount(), HttpStatus.OK);
    }

    @PostMapping("/delete/{id}")
    public ResponseEntity<Boolean> deleteInfoBoard(@PathVariable long id) {
        return new ResponseEntity<>(infoBoardService.deleteInfoBoard(id), HttpStatus.OK);
    }

    @PostMapping("/view/{id}")
    public ResponseEntity<InfoBoardDto> selectInfoBoard(@PathVariable long id) {
        return new ResponseEntity<>(infoBoardService.selectInfoBoard(id), HttpStatus.OK);
    }

    @PostMapping("/update/{id}")
    public ResponseEntity<Boolean> updateInfoBoard(@PathVariable long id, @RequestBody UpdateInfoBoardDto updateInfoBoardDto) {
        return new ResponseEntity<>(infoBoardService.updateInfoBoard(id, updateInfoBoardDto), HttpStatus.OK);
    }
}
