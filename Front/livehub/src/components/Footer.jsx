import './Footer.css'
import { useState } from 'react'

function Footer() {
  const [logoHovered, setLogoHovered] = useState(false)
  return (
    <footer className="footer">
      <div className="container">
        <div className="footer-content">
          <div className="footer-logo">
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
          </div>
          
          <div className="footer-links">
            <div className="footer-section">
              <h4>회사</h4>
              <ul>
                <li><a href="/about">회사 소개</a></li>
                <li><a href="/careers">채용 정보</a></li>
                <li><a href="/press">보도자료</a></li>
              </ul>
            </div>
            
            <div className="footer-section">
              <h4>커뮤니티</h4>
              <ul>
                <li><a href="/partners">파트너</a></li>
                <li><a href="/developers">개발자</a></li>
                <li><a href="/blog">블로그</a></li>
              </ul>
            </div>
            
            <div className="footer-section">
              <h4>지원</h4>
              <ul>
                <li><a href="/help">도움말</a></li>
                <li><a href="/safety">안전 센터</a></li>
                <li><a href="/contact">문의하기</a></li>
              </ul>
            </div>
            
            <div className="footer-section">
              <h4>법적 고지</h4>
              <ul>
                <li><a href="/terms">이용약관</a></li>
                <li><a href="/privacy">개인정보처리방침</a></li>
                <li><a href="/guidelines">커뮤니티 가이드라인</a></li>
              </ul>
            </div>
          </div>
        </div>
        
        <div className="footer-bottom">
          <p className="copyright">© 2023 LiveHub. All rights reserved.</p>
          <div className="social-links">
            <a href="https://facebook.com" target="_blank" rel="noopener noreferrer">
              <i className="fab fa-facebook-f"></i>
            </a>
            <a href="https://twitter.com" target="_blank" rel="noopener noreferrer">
              <i className="fab fa-twitter"></i>
            </a>
            <a href="https://instagram.com" target="_blank" rel="noopener noreferrer">
              <i className="fab fa-instagram"></i>
            </a>
            <a href="https://youtube.com" target="_blank" rel="noopener noreferrer">
              <i className="fab fa-youtube"></i>
            </a>
          </div>
        </div>
      </div>
    </footer>
  )
}

export default Footer