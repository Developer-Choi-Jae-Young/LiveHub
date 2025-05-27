import { useState, useEffect } from "react"
import { useParams, Link, useNavigate } from "react-router-dom"
import { useAuth } from "../context/AuthContext" // 인증 컨텍스트 추가
import "./NoticeDetail.css"
import BASE_URL from '../config';

function NoticeDetail() {
  const { id } = useParams()
  const [notice, setNotice] = useState(null)
  const [loading, setLoading] = useState(true)
  const { user, isAuthenticated } = useAuth() // 사용자 정보 가져오기
  const navigate = useNavigate()

  // 관리자 여부 확인
  const isAdmin = isAuthenticated && user && user.role === "ADMIN"

  useEffect(() => {
    // 실제 구현에서는 API 호출로 대체
    const fetchNoticeDetail = async () => {
      try {
        const response = await fetch(`${BASE_URL}/infoboard/view/${id}`, {
          method: "POST",
          headers: {
            "Content-Type": "application/json",
          },
          credentials: "include",
        })
  
        if (response.ok) {
          const currentNotice = await response.json();
          setNotice(currentNotice)
          setLoading(false)
        } else {
          console.error("공지사항 조회 실패")
        }
      } catch (error) {
        console.error("공지사항을 불러오는 중 오류가 발생했습니다:", error)
        setLoading(false)
      }
    }

    fetchNoticeDetail()
  }, [id, navigate])


  // 날짜 포맷팅 함수
  const formatDate = (dateString) => {
    const date = new Date(dateString)
    const year = date.getFullYear()
    const month = String(date.getMonth() + 1).padStart(2, "0")
    const day = String(date.getDate()).padStart(2, "0")
    return `${year}.${month}.${day}`
  }

  return (
    <div className="notice-detail-page">
      <div className="container">
        {loading ? (
          <div className="loading">
            <div className="spinner"></div>
            <p>공지사항을 불러오는 중입니다...</p>
          </div>
        ) : notice ? (
          <>
            <div className="notice-detail">
              <div className="notice-detail-header">
                {notice.important === "Y" && <span className="important-badge">중요</span>}
                <h1>{notice.title}</h1>
                <div className="notice-meta">
                  <span className="notice-date">
                    <i className="far fa-calendar-alt"></i> {formatDate(notice.date)}
                  </span>
                  <span className="notice-views">
                    <i className="far fa-eye"></i> {notice.views.toLocaleString()}
                  </span>
                </div>
              </div>

              <div className="notice-content">
                {notice.content.split("\n").map((line, index) => (
                  <p key={index}>{line}</p>
                ))}
              </div>
            </div>

            <div className="notice-actions">
              <Link to="/notice" className="list-button">
                <i className="fas fa-list"></i> 목록으로
              </Link>
            </div>
          </>
        ) : (
          <div className="not-found">
            <h2>공지사항을 찾을 수 없습니다.</h2>
            <p>요청하신 공지사항이 존재하지 않거나 삭제되었습니다.</p>
            <Link to="/notice" className="list-button">
              <i className="fas fa-list"></i> 목록으로
            </Link>
          </div>
        )}
      </div>
    </div>
  )
}

export default NoticeDetail
