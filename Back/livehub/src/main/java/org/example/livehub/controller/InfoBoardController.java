package org.example.livehub.controller;

import lombok.RequiredArgsConstructor;
import org.example.livehub.dto.request.InfoBoardListDto;
import org.example.livehub.dto.request.UpdateInfoBoardDto;
import org.example.livehub.dto.request.WriteInfoBoardDto;
import org.example.livehub.dto.response.InfoBoardDto;
import org.example.livehub.service.InfoBoardService;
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
        List<InfoBoardDto> infoBoardList = infoBoardService.selectInfoBoardList(infoBoardListDto);
        return ResponseEntity.ok(infoBoardList);
    }

    @PostMapping("/write")
    public ResponseEntity<String> saveInfoBoard(@RequestBody WriteInfoBoardDto writeInfoBoardDto) {
        String result = infoBoardService.saveInfoBoard(writeInfoBoardDto);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/count")
    public ResponseEntity<Integer> getListCount() {
        int count = infoBoardService.selectInfoBoardListCount();
        return ResponseEntity.ok(count);
    }

    @PostMapping("/delete/{id}")
    public ResponseEntity<Boolean> deleteInfoBoard(@PathVariable long id) {
        boolean result = infoBoardService.deleteInfoBoard(id);
        return ResponseEntity.ok(result);
    }

    @PostMapping("/view/{id}")
    public ResponseEntity<InfoBoardDto> selectInfoBoard(@PathVariable long id) {
        InfoBoardDto infoBoardDto = infoBoardService.selectInfoBoard(id);
        return ResponseEntity.ok(infoBoardDto);
    }

    @PostMapping("/update/{id}")
    public ResponseEntity<Boolean> updateInfoBoard(@PathVariable long id, @RequestBody UpdateInfoBoardDto updateInfoBoardDto) {
        boolean result = infoBoardService.updateInfoBoard(id, updateInfoBoardDto);
        return ResponseEntity.ok(result);
    }
}
