import { useEffect, useState } from 'react';
import { useAuth } from '../context/AuthContext';
import './Notifications.css';
import BASE_URL from '../config';

function Notifications() {
  const { isAuthenticated, user } = useAuth();
  const [isOpen, setIsOpen] = useState(false);
  const [notifications, setNotifications] = useState([]);

  useEffect(() => {
    const fetchNotificationList = async () => {
      try {
        const response = await fetch(`${BASE_URL}/notification/list`, {
          method: "GET",
          headers: {
            "Content-Type": "application/json",
          },
          credentials: "include",
        })
  
        if (response.ok) {
          const data = await response.json()
          setNotifications(data)
        } else {
          console.error("알림 로딩 실패")
        }
      } catch (error) {
        console.error("알림을 불러오는 중 오류가 발생했습니다:", error)
      }
    }

    if(isAuthenticated) {
      fetchNotificationList()
    }
  }, [])

  useEffect(() => {
    if(isAuthenticated) {
      const eventSource = new EventSource(`${BASE_URL}/sse/stream?userId=${encodeURIComponent(user.userId)}`);

      eventSource.addEventListener('addMessage', (event) => {
        try {
          const data = JSON.parse(event.data); // notificationDto가 JSON이라면
          setNotifications(prev => [...prev, data]);
        } catch (e) {
          console.error("파싱 실패", e);
        }
      });

      eventSource.onerror = (error) => {
        console.error("SSE 오류:", error);
        eventSource.close();
      };

      return () => {
        eventSource.close(); // 컴포넌트 언마운트 시 연결 종료
      };
    }
  }, [])
  

  if (!isAuthenticated) {
    return null; // 로그인하지 않은 경우 알림 아이콘을 표시하지 않음
  }

  const readAll = async() => {
    if(isAuthenticated) {
      try {
        const response = await fetch(`${BASE_URL}/notification/readall`, {
          method: "POST",
          headers: {
            "Content-Type": "application/json",
          },
          credentials: "include",
        })

        if (response.ok) {
          const updatedNotifications = notifications.map(n => ({
            ...n,
            read: true,
          }));
          setNotifications(updatedNotifications);
        } else {
          console.error("알림 모두읽기 실패")
        }
      } catch (error) {
        console.error("알림 모두읽기 중 오류가 발생했습니다:", error)
      }
    } 
  };

  return (
    <div className="notifications">
      <button 
        className="notifications-icon" 
        onClick={() => setIsOpen(!isOpen)}
      >
        <i className="fas fa-bell"></i>
        <span className="notifications-badge">{notifications.filter(n => n.read === false).length}</span>
      </button>
      
      {isOpen && (
        <div className="notifications-dropdown">
          <div className="notifications-header">
            <h3>알림</h3>
            <button className="mark-all-read" onClick={readAll}>모두 읽음 표시</button>
          </div>
          
          <div className="notifications-list">
            {notifications.length > 0 ? (
              notifications.map(notification => (
                <div 
                  key={notification.id} 
                  className={`notification-item ${!notification.read ? 'unread' : ''}`}
                >
                  <div className="notification-icon">
                    {notification.type === 'FOLLOW' && <i className="fas fa-user-plus"></i>}
                    {notification.type === 'LIVE' && <i className="fas fa-video"></i>}
                    {notification.type === 'COMMENT' && <i className="fas fa-comment"></i>}
                    {notification.type === 'SYSTEM' && <i className="fas fa-cog"></i>}
                  </div>
                  <div className="notification-content">
                    <p className="notification-message">{notification.message}</p>
                    <span className="notification-time">{notification.time}</span>
                  </div>
                </div>
              ))
            ) : (
              <div className="no-notifications">
                <p>알림이 없습니다.</p>
              </div>
            )}
          </div>
        </div>
      )}
    </div>
  );
}

export default Notifications;