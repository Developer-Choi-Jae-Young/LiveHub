import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import './Login.css';

function Login() {
  const [username, setUsername] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState('');
  const [isLoading, setIsLoading] = useState(false);
  const { login } = useAuth();
  const navigate = useNavigate();

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setIsLoading(true);
    
    try {
      // 실제 구현에서는 비동기 로그인 처리
      const result = await login(username, password);

      if (result.success) {
        navigate('/');
      } else {
        setError(result.message || '로그인에 실패했습니다.');
      }
    } catch (err) {
      setError('로그인 중 오류가 발생했습니다.');
      console.error(err);
    } finally {
      setIsLoading(false);
    }
  };

  // 테스트 계정으로 로그인
  const loginWithTestAccount = (e) => {
    e.preventDefault();
    setUsername('test');
    setPassword('password');
    // 폼 제출은 사용자가 직접 하도록 함
  };

  return (
    <div className="login-page">
      <div className="login-container">
        <div className="login-card">
          <div className="login-header">
            <div className="logo-container">
              <div className="logo">
                <i className="fas fa-video"></i>
              </div>
            </div>
            <h1>로그인</h1>
            <p className="login-subtitle">계정에 로그인하고 라이브 스트리밍을 시작하세요</p>
          </div>
          
          {error && (
            <div className="error-message">
              <i className="fas fa-exclamation-circle"></i>
              <span>{error}</span>
            </div>
          )}
          
          <form onSubmit={handleSubmit} className="login-form">
            <div className="form-group">
              <div className="input-with-icon">
                <input
                  type="text"
                  id="username"
                  placeholder="아이디"
                  value={username}
                  onChange={(e) => setUsername(e.target.value)}
                  required
                />
                <i className="fas fa-user"></i>
              </div>
            </div>
            
            <div className="form-group">
              <div className="input-with-icon">
                <input
                  type="password"
                  id="password"
                  placeholder="비밀번호"
                  value={password}
                  onChange={(e) => setPassword(e.target.value)}
                  required
                />
                <i className="fas fa-lock"></i>
              </div>
            </div>
            
            <div className="remember-forgot">
              <label className="remember-me">
                <input type="checkbox" /> 로그인 상태 유지
              </label>
            </div>
            
            <button 
              type="submit" 
              className={`login-button ${isLoading ? 'loading' : ''}`}
              disabled={isLoading}
            >
              {isLoading ? (
                <>
                  <span className="spinner"></span>
                  <span>로그인 중...</span>
                </>
              ) : '로그인'}
            </button>
            
            <div className="divider">
              <span>또는</span>
            </div>
            
            <div className="social-login">
              <button type="button" className="social-button google">
                <i className="fab fa-google"></i>
                <span>Google로 로그인</span>
              </button>
            </div>
          </form>
        </div>
      </div>
    </div>
  );
}

export default Login;