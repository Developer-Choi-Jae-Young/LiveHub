# LiveHub

**실시간 방송 및 VOD 서비스를 위한 스트리밍 플랫폼**

LiveHub는 사용자가 실시간으로 방송을 송출하고, 녹화된 VOD를 시청하며, 스트리머와 소통할 수 있는 종합 스트리밍 플랫폼입니다. Nginx-RTMP 모듈을 활용하여 안정적인 미디어 서버를 구축하고, WebSocket을 통해 실시간 채팅 기능을 제공하여 사용자 경험을 극대화했습니다.

## 🌟 주요 기능

* **실시간 방송**: OBS (Open Broadcaster Software)와 같은 프로그램을 사용하여 누구나 쉽게 자신의 방송을 송출할 수 있습니다.
* **VOD 서비스**: 진행했던 라이브 방송을 서버에 자동으로 저장하여 VOD(Video on Demand)로 제공합니다.
* **실시간 채팅**: WebSocket 기술을 활용하여 방송 시청 중 스트리머와 시청자 간의 원활한 실시간 소통이 가능합니다.
* **사용자 인증**: Spring Security와 JWT를 적용하여 안전하고 효율적인 사용자 인증 및 인가 시스템을 구현했습니다.
* **반응형 웹**: 다양한 디바이스에서 최적의 화면을 제공하는 반응형 UI를 구현했습니다.

## 🛠️ 기술 스택

| 구분          | 기술                                                     |
| :------------ | :------------------------------------------------------- |
| **Backend** | Java 17, Spring Boot, Spring Security, WebSocket, FFmpeg |
| **Frontend** | HTML, CSS, JavaScript, Thymeleaf, Stomp.js, HLS.js       |
| **Database** | MySQL, JPA (Hibernate)                                   |
| **Media Server** | Nginx (with Nginx-RTMP-Module), HLS                      |
| **Build** | Gradle                                                   |

## ⚙️ 시스템 아키텍처

![LiveHub System Architecture](https://i.imgur.com/your-architecture-image.png)  LiveHub의 시스템 아키텍처는 크게 **애플리케이션 서버**, **미디어 서버**, **데이터베이스** 세 부분으로 구성됩니다.

1.  **스트리머 (User)**: OBS와 같은 방송 프로그램을 통해 RTMP 프로토콜로 미디어 서버에 영상 데이터를 전송합니다.
2.  **Nginx-RTMP (Media Server)**:
    * 스트리머로부터 수신한 RTMP 스트림을 HLS(HTTP Live Streaming) 형식으로 변환(transmuxing)합니다.
    * 변환된 HLS 파일(`.m3u8`, `.ts`)을 지정된 경로에 저장합니다.
    * 방송이 종료되면 `on_done` 설정을 통해 애플리케이션 서버에 녹화 완료를 알리고, FFmpeg을 사용하여 VOD 파일(MP4)을 생성합니다.
3.  **애플리케이션 서버 (Spring Boot)**:
    * **REST API**: 클라이언트의 요청(사용자 인증, 방송 정보 조회 등)을 처리합니다.
    * **WebSocket**: 실시간 채팅 메시지를 중개하고 모든 시청자에게 전달합니다.
    * **VOD 관리**: Nginx를 통해 생성된 VOD 파일 정보를 데이터베이스에 저장하고 관리합니다.
4.  **시청자 (Viewer)**:
    * 웹 브라우저를 통해 LiveHub 서비스에 접속합니다.
    * HLS.js 라이브러리를 사용하여 미디어 서버로부터 HLS 스트림을 받아 실시간 방송을 시청합니다.
    * Stomp.js를 통해 WebSocket에 연결하여 실시간 채팅에 참여합니다.
5.  **데이터베이스 (MySQL)**:
    * 사용자 정보, 방송 정보, VOD 메타데이터 등 서비스 운영에 필요한 데이터를 저장하고 관리합니다.

## 🚀 실행 방법

### 사전 요구사항

* Java 17
* Gradle
* MySQL
* Nginx (RTMP 모듈 포함)
* FFmpeg

### 1. 프로젝트 클론

```bash
git clone [https://github.com/Developer-Choi-Jae-Young/LiveHub.git](https://github.com/Developer-Choi-Jae-Young/LiveHub.git)
cd LiveHub
```

### 2. 백엔드 서버 빌드
```bash
./Back/livehub/gradlew build
```

### 3. 도커 컴포즈 구동
```bash
docker compose up -d
```
