  import { useState, useEffect, useRef } from 'react'
  import { useParams, Link } from 'react-router-dom'
  import { useAuth } from '../context/AuthContext'
  import Hls from 'hls.js'
  import './LiveDetail.css'
  import BASE_URL from '../config';
  import { Client } from '@stomp/stompjs';
  import SockJS from 'sockjs-client';

  const handleCopyClipBoard = async () => {
    try {
      const path = location.origin + location.pathname
      await navigator.clipboard.writeText(path);
      alert("클리보드에 복사가 완료되었습니다.");
    } catch (e) {
      alert("클립보드에 복사를 실패하였습니다.");
    }
  };

  // HLS 플레이어 컴포넌트
  const HLSPlayer = ({ stream }) => {
    const videoRef = useRef(null);
    const hlsRef = useRef(null);

    useEffect(() => {
      const video = videoRef.current;
      if (!video) return;

      // 기존 HLS 인스턴스 정리
      if (hlsRef.current) {
        hlsRef.current.destroy();
      }

      // HLS.js가 지원되는지 확인
      if (Hls.isSupported()) {
        const hls = new Hls({
          enableWorker: true,
          lowLatencyMode: true,
          backBufferLength: 90
        });

        hls.loadSource(stream.streamUrl);
        hls.attachMedia(video);

        hls.on(Hls.Events.MANIFEST_PARSED, () => {
          video.play().catch(error => {
            console.log('자동 재생 실패:', error);
            // 자동 재생 정책으로 인해 실패할 수 있음
            // 사용자 상호작용이 필요할 수 있음
          });
        });

        hls.on(Hls.Events.ERROR, (event, data) => {
          if (data.fatal) {
            switch (data.type) {
              case Hls.ErrorTypes.NETWORK_ERROR:
                console.log('네트워크 오류, 복구 시도 중...');
                hls.startLoad();
                break;
              case Hls.ErrorTypes.MEDIA_ERROR:
                console.log('미디어 오류, 복구 시도 중...');
                hls.recoverMediaError();
                break;
              default:
                console.log('복구할 수 없는 오류, 스트림을 중지합니다.');
                hls.destroy();
                break;
            }
          }
        });

        hlsRef.current = hls;
      }
      // HLS.js가 지원되지 않지만 브라우저가 네이티브 HLS를 지원하는 경우 (Safari 등)
      else if (video.canPlayType('application/vnd.apple.mpegurl')) {
        video.src = stream.streamUrl;
        video.addEventListener('loadedmetadata', () => {
          video.play().catch(error => {
            console.log('자동 재생 실패:', error);
          });
        });
      }

      return () => {
        if (hlsRef.current) {
          hlsRef.current.destroy();
        }
      };
    }, [stream]);

    return (
      <div className="video-container">
        <video
          ref={videoRef}
          controls
          autoPlay
          playsInline
          className="hls-player"
        />
        <div className="stream-stats">
          <div className="live-badge">LIVE</div>
          <div className="viewers-count">
            <i className="fas fa-eye"></i> {stream.viewers.toLocaleString()}명 시청 중
          </div>
        </div>
      </div>
    );
  };

  // 채팅 메시지 컴포넌트
  const ChatMessage = ({ message }) => {
    return (
      <div className={`chat-message ${message.isOwn ? 'own-message' : ''}`}>
        <span className="chat-username" style={{ color: message.color || '#333' }}>
          {message.userName}
        </span>
        <span className="chat-text">{message.message}</span>
      </div>
    );
  };

  function LiveDetail() {
    const [stompClient, setStompClient] = useState(null);
    const { id } = useParams();
    const { isAuthenticated, user } = useAuth();
    const [stream, setStream] = useState(null);
    const [loading, setLoading] = useState(true);
    const [chatMessages, setChatMessages] = useState([]);
    const [newMessage, setNewMessage] = useState('');
    const [isFollowing, setIsFollowing] = useState(false);
    const chatContainerRef = useRef(null);

    const reqLeaveData = async () => {
        try {
            const response = await fetch(`${BASE_URL}/chatting/leave/${id}`, {
              method: "POST",
              headers: {
                "Content-Type": "application/json",
              },
              credentials: "include",
            });
  
            if (response.ok) {
              console.log("채팅 나가기 완료")
            } else {
              console.error("채팅 나가기 실패");
            }
            console.log('POST 응답:', response);
        } catch (error) {
            console.error('POST 요청 실패:', error);
        }
    };  

    useEffect(() => {
        const socket = new SockJS(`${BASE_URL}/chatting`);
        const client = new Client({
            webSocketFactory: () => socket,
            connectHeaders: {},
            onConnect: () => {
                console.log('Connected to STOMP server');
                setStompClient(client);

                // STOMP 연결 성공 시 상태 확인
                if (client.connected) {
                    console.log('STOMP connection successful');
                } else {
                    console.error('STOMP client not connected');
                }

                if (id) {
                    client.subscribe(`/topic/chat/${id}`, (message) => {
                        const data = JSON.parse(message.body);

                        data.timestamp = new Date().toISOString();
                        data.color = randomColor();
                        setChatMessages(prevMessages => [...prevMessages, data]);
                    });

                    client.publish({
                      destination: `/app/chat/enter/${id}`,
                      body: JSON.stringify({ message: `${user.userId} has entered`, userName: user.userId }),
                    });
                }
            },
            onStompError: (error) => {
                console.error('STOMP error:', error);
            },
        });

        client.activate();

        return () => {
            reqLeaveData();
            if (client) {
                client.deactivate(); // 클라이언트 연결 종료
                console.log('Disconnected from STOMP server');
            }
        };
    }, [id]); 

    useEffect(() => {
      const fetchLiveDetail = async () => {
        try {
          const response = await fetch(`${BASE_URL}/streaminfo/view/${id}`, {
            method: "GET",
            headers: {
              "Content-Type": "application/json",
            },
            credentials: "include",
          })

          if (response.ok) {
            const foundStream = await response.json();
            foundStream.streamUrl = `${BASE_URL}/hls/${foundStream.streamUrl}/index.m3u8`;
            foundStream.tags = ["테스트"];
            setStream(foundStream);
            setLoading(false);
          } else {
            setLoading(false)
            console.error("라이브 조회 실패")
          }
        } catch (error) {
          console.error("라이브 불러오는 중 오류가 발생했습니다:", error)
          setLoading(false)
        }
      }

      const fetchGetFollow = async () => {
        try {
          const response = await fetch(`${BASE_URL}/favorite/isfollow/${id}`, {
            method: "GET",
            headers: {
              "Content-Type": "application/json",
            },
            credentials: "include",
          })

          if (response.ok) {
            const isFollowData = await response.text();

            console.log(isFollowData == "Y");
            setIsFollowing(isFollowData == "Y");
          } else {
            console.error("팔로우 조회 실패")
          }
        } catch (error) {
          console.error("팔로우 조회 중 오류가 발생했습니다:", error)
        }
      }
      
      fetchGetFollow()
      fetchLiveDetail()
    }, [id]);

    useEffect(() => {
      if (chatContainerRef.current) {
        chatContainerRef.current.scrollTop = chatContainerRef.current.scrollHeight;
      }
    }, [chatMessages]);

    const handleSendMessage = (e) => {
      e.preventDefault();
      if (!newMessage.trim() || !isAuthenticated) return;

      if (stompClient && stompClient.connected && newMessage.length > 0) {
        stompClient.publish({
            destination: `/app/chat/send/${id}`,
            body: JSON.stringify({ message: newMessage, userName: user.userId }),
        });

        setNewMessage('');
      }
    };

    const randomColor = () => '#' + Math.floor(Math.random()*16777215).toString(16);

    const toggleFollow = async() => {
      if(isAuthenticated) {
        try {
          const response = await fetch(`${BASE_URL}/favorite/follow/${id}`, {
            method: "POST",
            headers: {
              "Content-Type": "application/json",
            },
            credentials: "include",
          })

          if (response.ok) {
            setIsFollowing(!isFollowing);
          } else {
            console.error("팔로우 실패")
          }
        } catch (error) {
          console.error("팔로우 중 오류가 발생했습니다:", error)
        }
      } 
    };

    if (loading) {
      return (
        <div className="container">
          <div className="loading">
            <div className="loading-spinner"></div>
            <p>방송 정보를 불러오는 중...</p>
          </div>
        </div>
      );
    }

    if (!stream) {
      return (
        <div className="container">
          <div className="not-found">
            <i className="fas fa-exclamation-circle"></i>
            <h2>방송을 찾을 수 없습니다.</h2>
            <p>요청하신 방송이 존재하지 않거나 종료되었을 수 있습니다.</p>
            <Link to="/" className="back-home">홈으로 돌아가기</Link>
          </div>
        </div>
      );
    }

    return (
      <div className="live-detail-page">
        <div className="container">
          <div className="live-detail-layout">
            <div className="live-stream-container">
              <HLSPlayer stream={stream} />

              <div className="stream-info">
                <div className="stream-header">
                  <div className="streamer-profile">
                    <img src={stream.streamerAvatar || "/placeholder.svg"} alt={stream.streamerName} />
                    <div>
                      <h3>{stream.streamerName}</h3>
                      <div className="streamer-stats">
                        <span className="followers">
                          <i className="fas fa-user"></i> {stream.followers.toLocaleString()} 팔로워
                        </span>
                        <span className="total-views">
                          <i className="fas fa-play-circle"></i> {stream.totalViews.toLocaleString()} 총 조회수
                        </span>
                      </div>
                    </div>
                  </div>
                  <div className="stream-actions">
                    <button
                      className={`follow-button ${isFollowing ? 'following' : ''}`}
                      onClick={toggleFollow}
                    >
                      {isFollowing ? '팔로잉' : '팔로우'}
                    </button>
                    <button className="action-button" onClick={handleCopyClipBoard}>
                      <i className="fas fa-share"></i> 공유
                    </button>
                    {/* <div className="more-actions">
                      <button className="action-button">
                        <i className="fas fa-ellipsis-h"></i>
                      </button>
                      <div className="more-actions-dropdown">
                        <button><i className="fas fa-flag"></i> 신고하기</button>
                        <button><i className="fas fa-volume-mute"></i> 차단하기</button>
                      </div>
                    </div> */}
                  </div>
                </div>

                <h1 className="stream-title">{stream.title}</h1>

                <div className="stream-meta">
                  <span className="stream-category">
                    <i className="fas fa-tag"></i> {stream.category}
                  </span>
                  <span className="stream-time">
                    <i className="far fa-clock"></i> {new Date(stream.startedAt).toLocaleString()}부터 방송 중
                  </span>
                </div>

                <div className="stream-tags">
                  {stream.tags.map((tag, index) => (
                    <span key={index} className="tag">#{tag}</span>
                  ))}
                </div>

                <div className="stream-description-container">
                  <p className="stream-description">{stream.description}</p>
                </div>
              </div>
            </div>

            <div className="chat-container">
              <div className="chat-header">
                <h3>실시간 채팅</h3>
                <button className="chat-settings">
                  <i className="fas fa-cog"></i>
                </button>
              </div>

              <div className="chat-messages" ref={chatContainerRef}>
                {chatMessages.map((msg, index) => (
                  <ChatMessage key={index} message={msg} />
                ))}
              </div>

              {isAuthenticated ? (
                <form className="chat-input-form" onSubmit={handleSendMessage}>
                  <input
                    type="text"
                    placeholder="메시지를 입력하세요..."
                    value={newMessage}
                    onChange={(e) => setNewMessage(e.target.value)}
                  />
                  <button type="submit" disabled={!newMessage.trim()}>
                    <i className="fas fa-paper-plane"></i>
                  </button>
                </form>
              ) : (
                <div className="chat-login-prompt">
                  <p>채팅에 참여하려면 로그인하세요.</p>
                  <Link to="/login" className="chat-login-button">로그인</Link>
                </div>
              )}
            </div>
          </div>
        </div>
      </div>
    );
  }

  export default LiveDetail;