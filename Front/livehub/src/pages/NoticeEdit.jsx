import { useState, useEffect } from "react"
import { useParams, useNavigate } from "react-router-dom"
import { useAuth } from "../context/AuthContext"
import "./NoticeForm.css"
import BASE_URL from '../config';

function NoticeEdit() {
  const { id } = useParams()
  const [formData, setFormData] = useState({
    title: "",
    content: "",
    important: false,
  })
  const [isSubmitting, setIsSubmitting] = useState(false)
  const [loading, setLoading] = useState(true)
  const [previewMode, setPreviewMode] = useState(false)
  const { user, isAuthenticated } = useAuth()
  const navigate = useNavigate()

  // 관리자 권한 확인
  const isAdmin = isAuthenticated && user && user.role === "ADMIN"

  // 공지사항 데이터 가져오기
  useEffect(() => {
    const fetchNoticeData = async () => {
      try {
        const response = await fetch(`${BASE_URL}/infoboard/view/${id}`, {
          method: "POST",
          headers: {
            "Content-Type": "application/json",
          },
          credentials: "include",
        })
  
        if (response.ok) {
          const notice = await response.json();
          if (notice) {
            setFormData({
              title: notice.title,
              content: notice.content,
              important: notice.important,
            })
          }else {
            alert("공지사항을 찾을 수 없습니다.")
            navigate("/notice")
          }
        } else {
          console.error("공지사항 조회 실패")
        }

        setLoading(false)
      } catch (error) {
        console.error("공지사항을 불러오는 중 오류가 발생했습니다:", error)
        alert("공지사항을 불러오는데 실패했습니다.")
        navigate("/notice")
      }
    }

    fetchNoticeData()
  }, [id, navigate])

  // 권한이 없으면 리다이렉트
  if (!isAdmin) {
    navigate("/notice")
    return null
  }

  const handleChange = (e) => {
    const { name, value, type, checked } = e.target
    setFormData({
      ...formData,
      [name]: type === "checkbox" ? checked : value,
    })
  }

  const handleSubmit = async (e) => {
    e.preventDefault()

    if (!formData.title.trim()) {
      alert("제목을 입력해주세요.")
      return
    }

    if (!formData.content.trim()) {
      alert("내용을 입력해주세요.")
      return
    }

    setIsSubmitting(true)

    try {
      const response = await fetch(`${BASE_URL}/infoboard/update/${id}`, {
        method: "POST",
        headers: {
          "Content-Type": "application/json",
        },
        credentials: "include",
        body: JSON.stringify(formData)
      })

      if (response.ok) {
          alert("공지사항이 수정되었습니다.")
          navigate(`/notice/${id}`)
        }else {
          alert("공지사항을 수정 할수 없습니다.")
        }
    } catch (error) {
      console.error("공지사항 수정 중 오류가 발생했습니다:", error)
      alert("공지사항 수정에 실패했습니다.")
      setIsSubmitting(false)
    }
  }

  // 현재 날짜 포맷팅
  const formatDate = () => {
    const now = new Date()
    const year = now.getFullYear()
    const month = String(now.getMonth() + 1).padStart(2, "0")
    const day = String(now.getDate()).padStart(2, "0")
    return `${year}.${month}.${day}`
  }

  if (loading) {
    return (
      <div className="notice-form-page">
        <div className="container">
          <div className="loading">
            <div className="spinner"></div>
            <p>공지사항을 불러오는 중입니다...</p>
          </div>
        </div>
      </div>
    )
  }

  return (
    <div className="notice-form-page">
      <div className="container">
        <div className="notice-form-header">
          <h1>공지사항 수정</h1>
          <p>기존 공지사항을 수정합니다.</p>
        </div>

        <div className="notice-form-tabs">
          <button className={`tab-button ${!previewMode ? "active" : ""}`} onClick={() => setPreviewMode(false)}>
            <i className="fas fa-edit"></i> 수정
          </button>
          <button className={`tab-button ${previewMode ? "active" : ""}`} onClick={() => setPreviewMode(true)}>
            <i className="fas fa-eye"></i> 미리보기
          </button>
        </div>

        {previewMode ? (
          <div className="notice-preview">
            <div className="notice-detail">
              <div className="notice-detail-header">
                {formData.important && <span className="important-badge">중요</span>}
                <h1>{formData.title || "(제목 없음)"}</h1>
                <div className="notice-meta">
                  <span className="notice-date">
                    <i className="far fa-calendar-alt"></i> {formatDate()}
                  </span>
                  <span className="notice-views">
                    <i className="far fa-eye"></i> 0
                  </span>
                </div>
              </div>

              <div className="notice-content">
                {formData.content ? (
                  formData.content.split("\n").map((line, index) => <p key={index}>{line}</p>)
                ) : (
                  <p className="empty-content">(내용 없음)</p>
                )}
              </div>
            </div>
          </div>
        ) : (
          <form onSubmit={handleSubmit} className="notice-form">
            <div className="form-group">
              <div className="form-row">
                <div className="important-checkbox">
                  <input
                    type="checkbox"
                    id="important"
                    name="important"
                    checked={formData.important}
                    onChange={handleChange}
                  />
                  <label htmlFor="important">중요</label>
                </div>
              </div>
            </div>

            <div className="form-group">
              <label htmlFor="title">제목</label>
              <input
                type="text"
                id="title"
                name="title"
                value={formData.title}
                onChange={handleChange}
                placeholder="공지사항 제목을 입력하세요"
                required
              />
            </div>

            <div className="form-group">
              <label htmlFor="content">내용</label>
              <textarea
                id="content"
                name="content"
                value={formData.content}
                onChange={handleChange}
                placeholder="공지사항 내용을 입력하세요"
                rows="15"
                required
              ></textarea>
              <p className="form-hint">줄바꿈은 자동으로 적용됩니다. 마크다운은 지원하지 않습니다.</p>
            </div>

            <div className="form-actions">
              <button
                type="button"
                className="cancel-button"
                onClick={() => navigate(`/notice/${id}`)}
                disabled={isSubmitting}
              >
                취소
              </button>
              <button type="submit" className="submit-button" disabled={isSubmitting}>
                {isSubmitting ? (
                  <>
                    <span className="spinner-small"></span>
                    <span>수정 중...</span>
                  </>
                ) : (
                  "수정하기"
                )}
              </button>
            </div>
          </form>
        )}
      </div>
    </div>
  )
}

export default NoticeEdit
