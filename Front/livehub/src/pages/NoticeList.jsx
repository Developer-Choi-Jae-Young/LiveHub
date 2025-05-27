"use client"

import { useState, useEffect } from "react"
import { Link } from "react-router-dom"
import { useAuth } from "../context/AuthContext" // 인증 컨텍스트 추가
import "./NoticeList.css"
import BASE_URL from '../config';

function NoticeList() {
  const [notices, setNotices] = useState([])
  const [loading, setLoading] = useState(true)
  const [currentPage, setCurrentPage] = useState(1) // 1페이지부터 시작
  const [searchTerm, setSearchTerm] = useState("")
  const [sortBy, setSortBy] = useState("date") // 'date' or 'views'
  const [sortOrder, setSortOrder] = useState("desc") // 'asc' or 'desc'
  const { user, isAuthenticated } = useAuth() // 사용자 정보 가져오기
  const [totalPages, setTotalPages] = useState(0)
  const [totalCount, setTotalCount] = useState(0)

  // 관리자 여부 확인 (실제 구현에서는 역할 기반으로 확인)
  const isAdmin = isAuthenticated && user && user.role === "ADMIN"

  const noticesPerPage = 5

  // 초기 로딩 시 전체 게시글 수를 가져오는 함수
  const fetchTotalCount = async () => {
    try {
      // 전체 게시글 수를 가져오는 API가 없다면 첫 페이지 데이터를 가져와서 totalPages를 설정
      const response = await fetch(`${BASE_URL}/infoboard/count`, {
        method: "GET",
        headers: {
          "Content-Type": "application/json",
        },
        credentials: "include",
      })

      if (response.ok) {
        const data = await response.json()
        setTotalCount(data || 0)
        setTotalPages(Math.ceil((data || 0) / noticesPerPage))
      } else {
        console.error("게시글 수 로딩 실패")
      }
    } catch (error) {
      console.error("게시글 수를 불러오는 중 오류가 발생했습니다:", error)
    }
  }

  // 컴포넌트 마운트 시 전체 게시글 수 가져오기
  useEffect(() => {
    fetchTotalCount()
  }, [])

  // 공지사항 데이터 가져오기
  useEffect(() => {
    fetchNotices(currentPage, searchTerm, sortBy, sortOrder)
  }, [currentPage, sortBy, sortOrder])

  const fetchNotices = async (page = 1, search = "", sort = "date", order = "desc") => {
    setLoading(true)
    try {
      // 서버는 0부터 시작하는 페이지 인덱스를 사용하므로 1을 빼줍니다
      const serverPage = page - 1

      const params = new URLSearchParams({
        page: serverPage.toString(),
        size: noticesPerPage.toString(),
        search: search,
        sort: sort,
        order: order,
      })

      const response = await fetch(`${BASE_URL}/infoboard/list?${params}`, {
        method: "GET",
        headers: {
          "Content-Type": "application/json",
        },
        credentials: "include",
      })

      if (response.ok) {
        const data = await response.json()
        setNotices(data.content || data.notices || data) // 서버 응답 구조에 맞게 조정
        
        // 검색 결과가 있을 경우 totalPages 업데이트
        if (search) {
          setTotalPages(Math.ceil((data.length || 0) / noticesPerPage))
          setTotalCount(data.length || 0)
        } else {
          fetchTotalCount()
        }
        
        setLoading(false)
      } else {
        console.error("공지사항 로딩 실패")
        setLoading(false)
      }
    } catch (error) {
      console.error("공지사항을 불러오는 중 오류가 발생했습니다:", error)
      setLoading(false)
    }
  }

  // 공지사항 삭제 함수
  const handleDeleteNotice = async (id) => {
    if (window.confirm("정말로 이 공지사항을 삭제하시겠습니까?")) {
      try {
        const response = await fetch(`${BASE_URL}/infoboard/delete/${id}`, {
          method: "POST",
          headers: {
            "Content-Type": "application/json",
          },
          credentials: "include",
        })
  
        if (response.ok) {
          setNotices(notices.filter((notice) => notice.id !== id))
          alert("공지사항이 삭제되었습니다.")

          // 게시글이 삭제되면 전체 카운트 다시 가져오기
          fetchTotalCount()
        } else {
          console.error("공지사항 삭제 실패")
        }
      } catch (error) {
        console.error("공지사항 삭제 중 오류가 발생했습니다:", error)
        alert("공지사항 삭제에 실패했습니다.")
      }
    }
  }

  // 검색 처리
  const handleSearch = (e) => {
    e.preventDefault()
    fetchNotices(1, searchTerm, sortBy, sortOrder)
    setCurrentPage(1)
    // useEffect에서 자동으로 fetchNotices가 호출됨
  }

  // 정렬 처리
  const handleSort = (sortType) => {
    if (sortBy === sortType) {
      setSortOrder(sortOrder === "asc" ? "desc" : "asc")
    } else {
      setSortBy(sortType)
      setSortOrder("desc")
    }
    setCurrentPage(1) // 정렬 변경 시 첫 페이지로 이동
  }

  const paginate = (pageNumber) => {
    setCurrentPage(pageNumber)
    // useEffect에서 자동으로 fetchNotices가 호출됨
  }

  // 날짜 포맷팅 함수
  const formatDate = (dateString) => {
    const date = new Date(dateString)
    const year = date.getFullYear()
    const month = String(date.getMonth() + 1).padStart(2, "0")
    const day = String(date.getDate()).padStart(2, "0")
    return `${year}.${month}.${day}`
  }

  // 페이지네이션 버튼 생성 함수
  const renderPaginationButtons = () => {
    const buttons = []

    // 처음 페이지로 이동 버튼
    buttons.push(
      <button key="first" onClick={() => paginate(1)} disabled={currentPage === 1} className="page-button">
        <i className="fas fa-angle-double-left"></i>
      </button>,
    )

    // 이전 페이지 버튼
    buttons.push(
      <button key="prev" onClick={() => paginate(currentPage - 1)} disabled={currentPage === 1} className="page-button">
        <i className="fas fa-chevron-left"></i>
      </button>,
    )

    // 페이지 번호 버튼
    const startPage = Math.max(1, currentPage - 2)
    const endPage = Math.min(totalPages, currentPage + 2)
    // 시작 페이지가 1보다 크면 첫 페이지 버튼 추가
    if (startPage > 1) {
      buttons.push(
        <button key={1} onClick={() => paginate(1)} className="page-button">
          1
        </button>,
      )

      // 첫 페이지와 시작 페이지 사이에 간격이 있으면 ... 추가
      if (startPage > 2) {
        buttons.push(
          <span key="ellipsis1" className="page-ellipsis">
            ...
          </span>,
        )
      }
    }

    // 페이지 번호 버튼 생성
    for (let i = startPage; i <= endPage; i++) {
      buttons.push(
        <button key={i} onClick={() => paginate(i)} className={`page-button ${currentPage === i ? "active" : ""}`}>
          {i}
        </button>,
      )
    }

    // 마지막 페이지와 끝 페이지 사이에 간격이 있으면 ... 추가
    if (endPage < totalPages - 1) {
      buttons.push(
        <span key="ellipsis2" className="page-ellipsis">
          ...
        </span>,
      )
    }

    // 끝 페이지가 전체 페이지보다 작으면 마지막 페이지 버튼 추가
    if (endPage < totalPages) {
      buttons.push(
        <button key={totalPages} onClick={() => paginate(totalPages)} className="page-button">
          {totalPages}
        </button>,
      )
    }

    // 다음 페이지 버튼
    buttons.push(
      <button
        key="next"
        onClick={() => paginate(currentPage + 1)}
        disabled={currentPage === totalPages | currentPage > totalPages}
        className="page-button"
      >
        <i className="fas fa-chevron-right"></i>
      </button>
    )

    // 마지막 페이지로 이동 버튼
    buttons.push(
      <button
        key="last"
        onClick={() => paginate(totalPages)}
        disabled={currentPage === totalPages | currentPage > totalPages}
        className="page-button"
      >
        <i className="fas fa-angle-double-right"></i>
      </button>
    )

    return buttons
  }

  return (
    <div className="notice-list-page">
      <div className="container">
        <div className="notice-header">
          <h1>공지사항</h1>
          <p>LiveHub의 중요한 소식과 업데이트 정보를 확인하세요.</p>
        </div>

        <div className="notice-search-bar">
          <form onSubmit={handleSearch}>
            <input
              type="text"
              placeholder="검색어를 입력하세요"
              value={searchTerm}
              onChange={(e) => setSearchTerm(e.target.value)}
            />
            <button type="submit">
              <i className="fas fa-search"></i>
            </button>
          </form>
        </div>

        <div className="notice-actions-bar">
          <div className="notice-sort">
            <button className={`sort-button ${sortBy === "date" ? "active" : ""}`} onClick={() => handleSort("date")}>
              날짜순 {sortBy === "date" && (sortOrder === "desc" ? "▼" : "▲")}
            </button>
            <button className={`sort-button ${sortBy === "views" ? "active" : ""}`} onClick={() => handleSort("views")}>
              조회순 {sortBy === "views" && (sortOrder === "desc" ? "▼" : "▲")}
            </button>
          </div>

          {/* 관리자만 볼 수 있는 작성 버튼 */}
          {isAdmin && (
            <Link to="/notice/create" className="admin-button create-button">
              <i className="fas fa-plus"></i> 공지사항 작성
            </Link>
          )}
        </div>

        {loading ? (
          <div className="loading">
            <div className="spinner"></div>
            <p>공지사항을 불러오는 중입니다...</p>
          </div>
        ) : (
          <>
            <div className="notice-list">
              <div className="notice-list-header">
                <span className="notice-number">번호</span>
                <span className="notice-title">제목</span>
                <span className="notice-date">등록일</span>
                <span className="notice-views">조회수</span>
                {isAdmin && <span className="notice-admin">관리</span>}
              </div>

              {notices.length > 0 ? (
                <ul>
                  {notices.map((notice) => (
                    <li key={notice.id} className={notice.important ? "important" : ""}>
                      <div className="notice-item">
                        <span className="notice-number">
                          {notice.important === "Y" ? <span className="important-badge">중요</span> : notice.id}
                        </span>
                        <span className="notice-title">
                          <Link to={`/notice/${notice.id}`}>{notice.title}</Link>
                        </span>
                        <span className="notice-date">{formatDate(notice.date)}</span>
                        <span className="notice-views">{notice.views.toLocaleString()}</span>

                        {/* 관리자 기능 */}
                        {isAdmin && (
                          <span className="notice-admin">
                            <Link to={`/notice/edit/${notice.id}`} className="admin-button edit-button">
                              <i className="fas fa-edit"></i>
                            </Link>
                            <button
                              className="admin-button delete-button"
                              onClick={() => handleDeleteNotice(notice.id)}
                            >
                              <i className="fas fa-trash-alt"></i>
                            </button>
                          </span>
                        )}
                      </div>
                    </li>
                  ))}
                </ul>
              ) : (
                <div className="no-results">
                  <p>검색 결과가 없습니다.</p>
                </div>
              )}
            </div>

            {/* 페이지네이션 - 항상 표시 */}
            <div className="pagination">{renderPaginationButtons()}</div>
          </>
        )}
      </div>
    </div>
  )
}

export default NoticeList
