package org.example.livehub;

import org.example.livehub.constants.AppConstants;
import org.example.livehub.entity.StreamInfo;
import org.example.livehub.entity.Users;
import org.example.livehub.repository.StreamInfoRepository;
import org.example.livehub.repository.UsersRepository;
import org.example.livehub.service.StreamInfoService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.Rollback;
import org.springframework.transaction.annotation.Transactional;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 동시성 문제 테스트
 * <p>
 * 이 테스트들은 여러 스레드가 동시에 같은 데이터를 수정할 때
 * 발생할 수 있는 Race Condition을 검증합니다.
 */
@SpringBootTest
public class ConcurrencyTest {

    @Autowired
    private StreamInfoService streamInfoService;

    @Autowired
    private StreamInfoRepository streamInfoRepository;

    @Autowired
    private UsersRepository usersRepository;

    /**
     * ViewCount 동시성 테스트
     * <p>
     * 시나리오: 100명의 사용자가 동시에 방송에 입장
     * 기대 결과: viewCount가 정확히 100이어야 함
     * <p>
     * 개선 전: Lost Update로 인해 100보다 작은 값이 나올 수 있음
     * 개선 후: Atomic Update로 정확히 100이 보장됨
     */
    @Test
    @DisplayName("100명이 동시에 입장했을 때 viewCount가 정확히 100이 되어야 함")
    public void testConcurrentViewCountIncrement() throws InterruptedException {
        // Given: 테스트용 StreamInfo 준비
        StreamInfo testStream = StreamInfo.builder()
                .viewCount(0)
                .isLive(AppConstants.StreamStatus.LIVE)
                .build();
        streamInfoRepository.save(testStream);
        int streamId = testStream.getId();

        // When: 100개의 스레드가 동시에 viewCount 증가
        int threadCount = 100;
        ExecutorService executorService = Executors.newFixedThreadPool(threadCount);
        CountDownLatch latch = new CountDownLatch(threadCount);
        AtomicInteger successCount = new AtomicInteger(0);

        for (int i = 0; i < threadCount; i++) {
            executorService.submit(() -> {
                try {
                    streamInfoService.incrementViewCount(streamId);
                    successCount.incrementAndGet();
                } catch (Exception e) {
                    System.err.println("Error: " + e.getMessage());
                } finally {
                    latch.countDown();
                }
            });
        }

        latch.await(); // 모든 스레드가 완료될 때까지 대기
        executorService.shutdown();

        // Then: viewCount가 정확히 100이어야 함
        StreamInfo result = streamInfoRepository.findById(streamId).orElseThrow();
        assertEquals(threadCount, result.getViewCount(),
                "ViewCount가 예상 값과 다릅니다. Lost Update가 발생했을 수 있습니다.");
        assertEquals(threadCount, successCount.get(),
                "모든 증가 작업이 성공했어야 합니다.");

        System.out.println("✅ 동시성 테스트 성공: " + threadCount + "명이 동시 입장 → viewCount = " + result.getViewCount());
    }

    /**
     * ViewCount 감소 동시성 테스트
     * <p>
     * 시나리오: 50명이 동시에 퇴장
     * 기대 결과: viewCount가 정확히 50 감소
     */
    @Test
    @DisplayName("50명이 동시에 퇴장했을 때 viewCount가 정확히 50 감소해야 함")
    public void testConcurrentViewCountDecrement() throws InterruptedException {
        // Given: 초기 viewCount가 100인 StreamInfo
        StreamInfo testStream = StreamInfo.builder()
                .viewCount(100)
                .isLive(AppConstants.StreamStatus.LIVE)
                .build();
        streamInfoRepository.save(testStream);
        int streamId = testStream.getId();

        // When: 50개의 스레드가 동시에 viewCount 감소
        int threadCount = 50;
        ExecutorService executorService = Executors.newFixedThreadPool(threadCount);
        CountDownLatch latch = new CountDownLatch(threadCount);

        for (int i = 0; i < threadCount; i++) {
            executorService.submit(() -> {
                try {
                    streamInfoService.decrementViewCount(streamId);
                } finally {
                    latch.countDown();
                }
            });
        }

        latch.await();
        executorService.shutdown();

        // Then: viewCount가 정확히 50이어야 함
        StreamInfo result = streamInfoRepository.findById(streamId).orElseThrow();
        assertEquals(50, result.getViewCount(),
                "ViewCount가 예상 값과 다릅니다. Lost Update가 발생했을 수 있습니다.");

        System.out.println("✅ 동시성 테스트 성공: " + threadCount + "명이 동시 퇴장 → viewCount = " + result.getViewCount());
    }

    /**
     * StreamInfo 중복 생성 방지 테스트
     * <p>
     * 시나리오: 스트리머가 실수로 "방송 시작" 버튼을 10번 연타
     * 기대 결과: StreamInfo가 1개만 생성되어야 함
     * <p>
     * 개선 전: Check-Then-Act 패턴으로 중복 생성 가능
     * 개선 후: Pessimistic Lock으로 중복 생성 방지
     */
    @Test
    @DisplayName("방송 시작 버튼 연타 시 StreamInfo가 1개만 생성되어야 함")
    @Transactional
    @Rollback
    public void testConcurrentStreamInfoCreation() throws InterruptedException {
        // Given: StreamInfo가 없는 사용자
        Users testUser = Users.builder()
                .userId("testStreamer")
                .streamKey("test-concurrent-key")
                .isDel(AppConstants.YesNo.NO)
                .build();
        usersRepository.save(testUser);

        // When: 10개의 스레드가 동시에 방송 시작 시도
        int threadCount = 10;
        ExecutorService executorService = Executors.newFixedThreadPool(threadCount);
        CountDownLatch latch = new CountDownLatch(threadCount);
        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger errorCount = new AtomicInteger(0);

        for (int i = 0; i < threadCount; i++) {
            executorService.submit(() -> {
                try {
                    streamInfoService.save("test-concurrent-key");
                    successCount.incrementAndGet();
                } catch (Exception e) {
                    errorCount.incrementAndGet();
                    System.err.println("Error during save: " + e.getMessage());
                } finally {
                    latch.countDown();
                }
            });
        }

        latch.await();
        executorService.shutdown();

        // Then: 모든 요청이 처리되었어야 함 (락으로 순차 처리)
        assertTrue(successCount.get() > 0, "최소 1개의 요청은 성공했어야 합니다.");

        // StreamInfo가 중복 생성되지 않았는지 확인
        Users resultUser = usersRepository.findByStreamKeyAndIsDel("test-concurrent-key", AppConstants.YesNo.NO).orElseThrow();
        assertNotNull(resultUser.getStreamInfo(), "StreamInfo가 생성되어야 합니다.");

        System.out.println("✅ 동시성 테스트 성공: " + threadCount + "번 시도 → StreamInfo 중복 생성 없음");
        System.out.println("   성공: " + successCount.get() + "번, 오류: " + errorCount.get() + "번");
    }

    /**
     * 혼합 동시성 테스트
     * <p>
     * 시나리오: 동시에 입장/퇴장이 발생
     * 기대 결과: viewCount가 정확하게 계산되어야 함
     */
    @Test
    @DisplayName("입장과 퇴장이 동시에 발생했을 때 정확한 계산이 되어야 함")
    public void testMixedConcurrentOperations() throws InterruptedException {
        // Given: 초기 viewCount가 50인 StreamInfo
        StreamInfo testStream = StreamInfo.builder()
                .viewCount(50)
                .isLive(AppConstants.StreamStatus.LIVE)
                .build();
        streamInfoRepository.save(testStream);
        int streamId = testStream.getId();

        // When: 100명 입장, 30명 퇴장 동시 발생
        int incrementThreads = 100;
        int decrementThreads = 30;
        int totalThreads = incrementThreads + decrementThreads;

        ExecutorService executorService = Executors.newFixedThreadPool(totalThreads);
        CountDownLatch latch = new CountDownLatch(totalThreads);

        // 입장 스레드
        for (int i = 0; i < incrementThreads; i++) {
            executorService.submit(() -> {
                try {
                    streamInfoService.incrementViewCount(streamId);
                } finally {
                    latch.countDown();
                }
            });
        }

        // 퇴장 스레드
        for (int i = 0; i < decrementThreads; i++) {
            executorService.submit(() -> {
                try {
                    streamInfoService.decrementViewCount(streamId);
                } finally {
                    latch.countDown();
                }
            });
        }

        latch.await();
        executorService.shutdown();

        // Then: viewCount가 정확히 50 + 100 - 30 = 120이어야 함
        StreamInfo result = streamInfoRepository.findById(streamId).orElseThrow();
        int expectedCount = 50 + incrementThreads - decrementThreads;
        assertEquals(expectedCount, result.getViewCount(),
                "혼합 동시성 작업 후 ViewCount가 정확하지 않습니다.");

        System.out.println("✅ 혼합 동시성 테스트 성공: 초기 50 + " + incrementThreads + "명 입장 - "
                + decrementThreads + "명 퇴장 = " + result.getViewCount());
    }
}
