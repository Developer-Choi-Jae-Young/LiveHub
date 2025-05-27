import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import './Signup.css';
import BASE_URL from '../config';

function Signup() {
  const [formData, setFormData] = useState({
    username: '',
    password: '',
    confirmPassword: '',
    email: '',
    name: ''
  });
  const [error, setError] = useState('');
  const [isLoading, setIsLoading] = useState(false);
  const [passwordStrength, setPasswordStrength] = useState(0);
  const [agreeTerms, setAgreeTerms] = useState(false);
  const navigate = useNavigate();
  const [isUsernameAvailable, setIsUsernameAvailable] = useState(null); // null | true | false
  const [usernameCheckMessage, setUsernameCheckMessage] = useState('');

  const handleChange = (e) => {
    const { name, value } = e.target;
    setFormData(prev => ({
      ...prev,
      [name]: value
    }));

    // 비밀번호 강도 체크
    if (name === 'password') {
      checkPasswordStrength(value);
    }
  };
  
  const checkPasswordStrength = (password) => {
    let strength = 0;
    
    // 길이 체크
    if (password.length >= 8) strength += 1;
    
    // 대문자 포함 체크
    if (/[A-Z]/.test(password)) strength += 1;
    
    // 소문자 포함 체크
    if (/[a-z]/.test(password)) strength += 1;
    
    // 숫자 포함 체크
    if (/[0-9]/.test(password)) strength += 1;
    
    // 특수문자 포함 체크
    if (/[^A-Za-z0-9]/.test(password)) strength += 1;
    
    setPasswordStrength(strength);
  };

  const getStrengthText = () => {
    switch (passwordStrength) {
      case 0:
      case 1:
        return '매우 약함';
      case 2:
        return '약함';
      case 3:
        return '보통';
      case 4:
        return '강함';
      case 5:
        return '매우 강함';
      default:
        return '';
    }
  };

  const getStrengthColor = () => {
    switch (passwordStrength) {
      case 0:
      case 1:
        return '#ff4d4d';
      case 2:
        return '#ffa64d';
      case 3:
        return '#ffff4d';
      case 4:
        return '#4dff4d';
      case 5:
        return '#4d4dff';
      default:
        return '#ddd';
    }
  };

  const checkUsernameAvailability = async () => {
    if (!formData.username.trim()) {
      setUsernameCheckMessage('아이디를 입력해주세요.');
      setIsUsernameAvailable(null);
      return;
    }
  
    try {
      const response = await fetch(`${BASE_URL}/user/check-id?userId=${formData.username}`);
      const data = await response.json();
  
      if (response.ok && data.available) {
        setIsUsernameAvailable(true);
        setUsernameCheckMessage('사용 가능한 아이디입니다.');
      } else {
        setIsUsernameAvailable(false);
        setUsernameCheckMessage('이미 사용 중인 아이디입니다.');
      }
    } catch (error) {
      console.error(error);
      setIsUsernameAvailable(null);
      setUsernameCheckMessage('아이디 확인 중 오류가 발생했습니다.');
    }
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    
    // 비밀번호 확인
    if (formData.password !== formData.confirmPassword) {
      setError('비밀번호가 일치하지 않습니다.');
      return;
    }

    if (isUsernameAvailable === false) {
      setError('아이디가 이미 사용 중입니다.');
      return;
    }
    
    // 이용약관 동의 확인
    if (!agreeTerms) {
      setError('이용약관에 동의해주세요.');
      return;
    }
    
    // 비밀번호 강도 확인
    if (passwordStrength < 3) {
      setError('더 강력한 비밀번호를 사용해주세요.');
      return;
    }

    setIsLoading(true);
    
    try {
      const response = await fetch(`${BASE_URL}/user/signup`, {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json'
        },
        body: JSON.stringify({
          userId: formData.username,
          password: formData.password,
          email: formData.email,
          name: formData.name
        })
      });
  
      if (response.ok) {
        alert('회원가입이 완료되었습니다. 로그인 페이지로 이동합니다.');
        navigate('/login');
      } else {
        const errorData = await response.json();
        setError(errorData.message || '회원가입에 실패했습니다.');
      }
    } catch (err) {
      setError('서버 오류가 발생했습니다.');
      console.error(err);
    } finally {
      setIsLoading(false);
    }
  };

  return (
    <div className="signup-page">
      <div className="signup-container">
        <div className="signup-card">
          <div className="signup-header">
            <div className="logo-container">
              <div className="logo">
                <i className="fas fa-user-plus"></i>
              </div>
            </div>
            <h1>회원가입</h1>
            <p className="signup-subtitle">계정을 만들고 라이브 스트리밍을 시작하세요</p>
          </div>
          
          {error && (
            <div className="error-message">
              <i className="fas fa-exclamation-circle"></i>
              <span>{error}</span>
            </div>
          )}
          
          <form onSubmit={handleSubmit} className="signup-form">
            <div className="form-group">
              <div className="input-with-icon">
                <input
                  style={{width:"75%"}}
                  type="text"
                  id="username"
                  name="username"
                  placeholder="아이디"
                  value={formData.username}
                  onChange={(e) => {
                    handleChange(e);
                    setIsUsernameAvailable(null); // 입력 바뀌면 상태 초기화
                    setUsernameCheckMessage('');
                  }}
                  required
                />
                <i className="fas fa-user"></i>
                <button 
                type="button" 
                className="check-id-button" 
                onClick={checkUsernameAvailability}
                >
                  중복 확인
                </button>
              </div>
              {usernameCheckMessage && (
                <small
                  style={{ 
                    color: isUsernameAvailable === true ? 'green' : isUsernameAvailable === false ? 'red' : 'gray'
                  }}
                >
                  {usernameCheckMessage}
                </small>
              )}
            </div>
            
            <div className="form-group">
              <div className="input-with-icon">
                <input
                  type="text"
                  id="name"
                  name="name"
                  placeholder="이름"
                  value={formData.name}
                  onChange={handleChange}
                  required
                />
                <i className="fas fa-id-card"></i>
              </div>
            </div>
            
            <div className="form-group">
              <div className="input-with-icon">
                <input
                  type="email"
                  id="email"
                  name="email"
                  placeholder="이메일"
                  value={formData.email}
                  onChange={handleChange}
                  required
                />
                <i className="fas fa-envelope"></i>
              </div>
            </div>
            
            <div className="form-group">
              <div className="input-with-icon">
                <input
                  type="password"
                  id="password"
                  name="password"
                  placeholder="비밀번호"
                  value={formData.password}
                  onChange={handleChange}
                  required
                />
                <i className="fas fa-lock"></i>
              </div>
              {formData.password && (
                <div className="password-strength">
                  <div className="strength-bar">
                    <div 
                      className="strength-progress" 
                      style={{ 
                        width: `${(passwordStrength / 5) * 100}%`,
                        backgroundColor: getStrengthColor()
                      }}
                    ></div>
                  </div>
                  <span className="strength-text" style={{ color: getStrengthColor() }}>
                    {getStrengthText()}
                  </span>
                </div>
              )}
              <small className="password-hint">
                8자 이상, 대소문자, 숫자, 특수문자를 포함하세요
              </small>
            </div>
            
            <div className="form-group">
              <div className="input-with-icon">
                <input
                  type="password"
                  id="confirmPassword"
                  name="confirmPassword"
                  placeholder="비밀번호 확인"
                  value={formData.confirmPassword}
                  onChange={handleChange}
                  required
                />
                <i className="fas fa-lock"></i>
              </div>
            </div>
            
            <div className="form-group terms-group">
              <label className="terms-label">
                <input 
                style={{width:"10%"}}
                  type="checkbox" 
                  checked={agreeTerms}
                  onChange={() => setAgreeTerms(!agreeTerms)}
                  required
                />
                <span>
                  <Link to="/terms" className="terms-link">이용약관</Link>과 
                  <Link to="/privacy" className="terms-link"> 개인정보 처리방침</Link>에 동의합니다
                </span>
              </label>
            </div>
            
            <button 
              type="submit" 
              className={`signup-button ${isLoading ? 'loading' : ''}`}
              disabled={isLoading}
            >
              {isLoading ? (
                <>
                  <span className="spinner"></span>
                  <span>처리 중...</span>
                </>
              ) : '회원가입'}
            </button>
          </form>
        </div>
      </div>
    </div>
  );
}

export default Signup;