import { createContext, useState, useContext, useEffect } from 'react';
import BASE_URL from '../config';
import { useNavigate } from 'react-router-dom';

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const navigate = useNavigate();
  const [user, setUser] = useState(null);
  const [isAuthenticated, setIsAuthenticated] = useState(false);

  //로컬 스토리지에서 사용자 정보 불러오기
  useEffect(() => {
    const storedUser = localStorage.getItem('user');
    if (storedUser) {
      setUser(JSON.parse(storedUser));
      setIsAuthenticated(true);
    }
  }, []);

  const login = async (userId, password) => {
    try {
      const response = await fetch(`${BASE_URL}/login`, {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
        },
        credentials: 'include',
        body: JSON.stringify({ userId, password })
      });

      if (response.ok) {
        const responseMember = await fetch(`${BASE_URL}/user/get-current-member`, {
          method: 'GET',
          headers: {
            'Content-Type': 'application/json',
          },
          credentials: 'include'
        });

        if(responseMember.ok) {
          const data = await responseMember.json();
          data.avatar = `${BASE_URL}/etc/uploads/` + data.userId; 
          setUser(data);
          setIsAuthenticated(true);
          localStorage.setItem('user', JSON.stringify(data));
          
          return { success: true };  
        }
        
      } else {
        return { success: false, message: '로그인 실패' };
      }
    } catch (error) {
      return { success: false, message: '서버 오류' };
    }
  };

  // 로그아웃 함수
  const logout = async() => {
    try {
      const response = await fetch(`${BASE_URL}/logout`, {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
        },
        credentials: 'include',
      });

      if (response.ok) {
        setUser(null);
        setIsAuthenticated(false);
        localStorage.removeItem('user');
        navigate("/login");
      } else {
        console.error("로그아웃 실패");
      }
    } catch (error) {
      console.error("로그아웃 실패",error);
    }
  };

  return (
    <AuthContext.Provider value={{ user, isAuthenticated, login, logout }}>
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth() {
  return useContext(AuthContext);
}