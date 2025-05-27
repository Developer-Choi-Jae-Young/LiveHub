import { useEffect, useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'
import { useCategory } from '../context/CategoryContext'
import Notifications from './Notifications'
import './Header.css'

function Header() {
  const [isMenuOpen, setIsMenuOpen] = useState(false)
  const [isUserMenuOpen, setIsUserMenuOpen] = useState(false)
  const [logoHovered, setLogoHovered] = useState(false)
  const { user, isAuthenticated, logout } = useAuth()
  const { getCategory, categories } = useCategory()
  const [searchTerm, setSearchTerm] = useState('')
  const navigate = useNavigate()
  
  const handleSearch = (e) => {
    e.preventDefault();
  
    // 검색어가 비어있으면 리턴
    if (!searchTerm.trim()) {
      return;
    }
  
    // 현재 경로가 /category/로 시작하지 않으면 리턴
    if (!location.pathname.startsWith('/category/')) {
      return;
    }
  
    // 현재 카테고리 경로에 검색어 쿼리 파라미터 추가
    navigate(`${location.pathname}?q=${encodeURIComponent(searchTerm.trim())}`);
  };

  useEffect(() => {
    getCategory()
  }, [])

  const toggleMenu = () => {
    setIsMenuOpen(!isMenuOpen)
  }

  const toggleUserMenu = () => {
    setIsUserMenuOpen(!isUserMenuOpen)
  }

  const handleLogout = () => {
    logout()
    navigate('/')
  }

  return (
    <header className="header">
      <div className="container">
        <div className="header-content">
          <Link to="/" className="main-logo">
            <svg
              width="120"
              height="40"
              viewBox="0 0 200 80"
              xmlns="http://www.w3.org/2000/svg"
              onMouseEnter={() => setLogoHovered(true)}
              onMouseLeave={() => setLogoHovered(false)}
              className={`logo-svg ${logoHovered ? "logo-hovered" : ""}`}
            >
              {/* 배경 원 */}
              <circle cx="40" cy="40" r="30" fill="#ff3e3e" className="logo-circle" />

              {/* 재생 버튼 아이콘 */}
              <path d="M35 25L55 40L35 55Z" fill="white" className="play-icon" />

              {/* 라이브 표시기 */}
              <circle
                cx="40"
                cy="40"
                r="36"
                fill="none"
                stroke="#ff3e3e"
                strokeWidth="2"
                strokeDasharray="6,3"
                className="live-indicator"
              />

              {/* 텍스트 부분 */}
              <text
                x="80"
                y="45"
                fontFamily="Arial, sans-serif"
                fontSize="28"
                fontWeight="bold"
                fill="#333333"
                className="logo-text"
              >
                <tspan fill="#ff3e3e">Live</tspan>
                <tspan>Hub</tspan>
              </text>
            </svg>
          </Link>

          <nav className={`main-nav ${isMenuOpen ? 'active' : ''}`}>
            <ul>
              <li><Link to="/">Home</Link></li>
              <li><Link to={`/category/${categories[0].id}`}>Live</Link></li>
              <li><Link to="/notice">Notice</Link></li>
            </ul>
          </nav>

          <div className="search-bar">
            <form style={{width:'100%'}} onSubmit={handleSearch}>
              <input
                className="search-bar-input"
                type="text"
                placeholder="검색어를 입력하세요"
                value={searchTerm}
                onChange={(e) => setSearchTerm(e.target.value)}
              />
              <button type="submit" className="search-button">
                <i className="fas fa-search"></i>
              </button>
            </form>
          </div>

          <div className="user-actions">
            {isAuthenticated ? (
              <>
                <Notifications />
                
                <div className="user-menu">
                  <button className="user-avatar" onClick={toggleUserMenu}>
                      <img
                        src={user.avatar}
                        alt={user.name}
                        onError={(e) => {
                          e.target.onerror = null; // 무한 루프 방지
                          e.target.src = "/placeholder.svg"; // 대체 이미지
                        }}
                        className="avatar-img"
                      />
                  </button>
                  
                  {isUserMenuOpen && (
                    <div className="user-dropdown">
                      <div className="user-info">
                        <img
                          src={user.avatar}
                          alt={user.name}
                          onError={(e) => {
                            e.target.onerror = null; // 무한 루프 방지
                            e.target.src = "/placeholder.svg"; // 대체 이미지
                          }}
                          className="avatar-img"
                        />
                        <div>
                          <p className="user-name">{user.name}</p>
                          <p className="user-username">@{user.userId}</p>
                        </div>
                      </div>
                      
                      <ul className="user-menu-items">
                        <li>
                          <Link to="/mypage">
                            <i className="fas fa-user"></i> 마이페이지
                          </Link>
                        </li>
                        <li>
                          <button onClick={handleLogout}>
                            <i className="fas fa-sign-out-alt"></i> 로그아웃
                          </button>
                        </li>
                      </ul>
                    </div>
                  )}
                </div>
              </>
            ) : (
              <>
                <Link to="/login" className="about-user-button">로그인</Link>
                <Link to="/signup" className="about-user-button">회원가입</Link>
              </>
            )}
          </div>

          <button className="mobile-menu-toggle" onClick={toggleMenu}>
            <span className={isMenuOpen ? 'open' : ''}></span>
          </button>
        </div>
      </div>
    </header>
  )
}

export default Header