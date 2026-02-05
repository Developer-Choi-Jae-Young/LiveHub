package org.example.livehub.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.bramp.ffmpeg.FFmpeg;
import net.bramp.ffmpeg.FFmpegExecutor;
import net.bramp.ffmpeg.FFprobe;
import net.bramp.ffmpeg.builder.FFmpegBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.env.Environment;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Slf4j
@Service
@RequiredArgsConstructor
public class HlsService {
    private final Environment env;
    
    @Value("${hls.base.path:/usr/share/nginx/temp/hls}")
    private String hlsBasePath;
    
    @Value("${ffmpeg.windows.path:src/main/resources/ffmpeg/windows/ffmpeg-7.1/bin/ffmpeg.exe}")
    private String windowsFfmpegPath;
    
    @Value("${ffmpeg.linux.path:/usr/bin/ffmpeg}")
    private String linuxFfmpegPath;
    
    @Value("${ffprobe.windows.path:src/main/resources/ffmpeg/windows/ffmpeg-7.1/bin/ffprobe.exe}")
    private String windowsFfprobePath;
    
    @Value("${ffprobe.linux.path:/usr/bin/ffprobe}")
    private String linuxFfprobePath;
    
    public Resource getVideoRes(String tsFile, String streamKey) throws IOException {
        Path filePath = Paths.get(getConvertVideoPath(tsFile, streamKey));
        
        if (!Files.exists(filePath)) {
            log.error("Video file not found: {}", filePath);
            throw new IOException("Video file not found: " + tsFile);
        }
        
        if (!Files.isReadable(filePath)) {
            log.error("Video file is not readable: {}", filePath);
            throw new IOException("Video file is not readable: " + tsFile);
        }
        
        return new FileSystemResource(filePath.toFile().getCanonicalPath());
    }

    private String getRawVideoPath(String videoFileName, String streamKey) {
        return hlsBasePath + "/" + streamKey + "/" + videoFileName;
    }

    private String getRawVideoPath(String videoFileName) {
        return "../resource/file" + videoFileName;
    }

    private String getConvertVideoPath(String outputFileName, String streamKey) {
        return hlsBasePath + "/" + streamKey + "/" + outputFileName;
    }

    private String getConvertVideoPath(String outputFileName) {
        return "../resource/convert" + outputFileName;
    }

    private String getFfmpegPath() throws IOException {
        if (isWindows()) {
            File ffmpegFile = new File(windowsFfmpegPath);
            if (!ffmpegFile.exists()) {
                throw new IOException("FFmpeg not found at: " + windowsFfmpegPath);
            }
            return ffmpegFile.getCanonicalPath();
        } else {
            return linuxFfmpegPath;
        }
    }

    private String getFfprobePath() throws IOException {
        if (isWindows()) {
            File ffprobeFile = new File(windowsFfprobePath);
            if (!ffprobeFile.exists()) {
                throw new IOException("FFprobe not found at: " + windowsFfprobePath);
            }
            return ffprobeFile.getCanonicalPath();
        } else {
            return linuxFfprobePath;
        }
    }
    
    private boolean isWindows() {
        String os = env.getProperty("operation.system");
        return "windows".equalsIgnoreCase(os);
    }

    public void convertHls() throws IOException {
        String videoFilePath = new File(getRawVideoPath("/alpha_.mp4")).getCanonicalPath();
        String convertPath = new File(getConvertVideoPath("/playlist.m3u8")).getCanonicalPath();

        // 입력 파일 검증
        if (!Files.exists(Paths.get(videoFilePath))) {
            throw new IOException("Input video file not found: " + videoFilePath);
        }

        String ffprobePath = getFfprobePath();
        String ffmpegPath = getFfmpegPath();
        
        log.info("Starting HLS conversion - Input: {}, Output: {}", videoFilePath, convertPath);

        try {
            FFmpegBuilder builder = new FFmpegBuilder()
                    .setInput(videoFilePath)
                    .addOutput(convertPath)
                    .addExtraArgs("-profile:v", "baseline")
                    .addExtraArgs("-level", "3.0")
                    .addExtraArgs("-start_number", "0")
                    .addExtraArgs("-hls_time", "10")
                    .addExtraArgs("-hls_list_size", "0")
                    .addExtraArgs("-f", "hls")
                    .done();

            FFmpegExecutor executor = new FFmpegExecutor(new FFmpeg(ffmpegPath), new FFprobe(ffprobePath));
            executor.createJob(builder).run();
            
            log.info("HLS conversion completed successfully");
        } catch (Exception e) {
            log.error("HLS conversion failed", e);
            throw new IOException("HLS conversion failed: " + e.getMessage(), e);
        }
    }
}
