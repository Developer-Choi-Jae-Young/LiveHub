package org.example.livehub.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.livehub.service.HlsService;
import org.example.livehub.service.StreamInfoService;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;

@RestController
@RequiredArgsConstructor
@RequestMapping("/hls")
@Slf4j
public class HlsController {
    private final HlsService hlsService;
    private final StreamInfoService streamInfoService;

    @GetMapping("/{streamKey}/{hlsName}.m3u8")
    public ResponseEntity<Resource> getHls(@PathVariable String streamKey, @PathVariable String hlsName) throws IOException {
        Resource resource = hlsService.getVideoRes(hlsName + ".m3u8", streamKey);

        HttpHeaders headers = new HttpHeaders();
        headers.set(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=playlist.m3u8");
        headers.setContentType(MediaType.parseMediaType("application/vnd.apple.mpegurl"));

        return ResponseEntity.ok()
                .headers(headers)
                .body(resource);
    }

    @GetMapping("/{streamKey}/{tsName}.ts")
    public ResponseEntity<Resource> getHlsTs(@PathVariable String streamKey, @PathVariable String tsName) throws IOException {
        tsName = tsName + ".ts";
        Resource resource = hlsService.getVideoRes(tsName, streamKey);

        HttpHeaders headers = new HttpHeaders();
        headers.set(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + tsName);
        headers.setContentType(MediaType.parseMediaType(MediaType.APPLICATION_OCTET_STREAM_VALUE));

        return ResponseEntity.ok()
                .headers(headers)
                .body(resource);
    }

    @GetMapping("/file/{streamKey}/{fileName}")
    public ResponseEntity<Resource> getHlsFile(@PathVariable String streamKey, @PathVariable String fileName) throws IOException {
        Resource resource = hlsService.getVideoRes(fileName, streamKey);
        return ResponseEntity.ok(resource);
    }

    @GetMapping("/convert")
    public ResponseEntity<?> convert() throws IOException {
        hlsService.convertHls();
        return ResponseEntity.ok().build();
    }

    @PostMapping("/publish")
    public ResponseEntity<?> publish(@RequestParam("name") String streamKey) {
        streamInfoService.save(streamKey);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/done")
    public ResponseEntity<?> done(@RequestParam("name") String streamKey) {
        streamInfoService.liveOff(streamKey);
        return ResponseEntity.ok().build();
    }
}
