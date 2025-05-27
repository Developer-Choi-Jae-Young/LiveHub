import { Routes, Route } from 'react-router-dom'
import { useEffect, useState } from 'react'
import { AuthProvider } from './context/AuthContext'
import Header from './components/Header'
import Footer from './components/Footer'
import Home from './pages/Home'
import LiveDetail from './pages/LiveDetail'
import CategoryPage from './pages/CategoryPage'
import Login from './pages/Login'
import Signup from './pages/Signup'
import MyPage from './pages/MyPage'
import NoticeList from './pages/NoticeList'
import NoticeDetail from './pages/NoticeDetail'
import NoticeCreate from './pages/NoticeCreate'
import NoticeEdit from './pages/NoticeEdit'
import { CategoryProvider } from './context/CategoryContext'
import BASE_URL from './config';

function App() {
  const [initialCategories, setInitialCategories] = useState(null)
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    const fetchCategory = async () => {
      try {
        const response = await fetch(`${BASE_URL}/etc/category`, {
          method: 'GET',
          headers: {
            'Content-Type': 'application/json',
          },
          credentials: 'include',
        })
        if (response.ok) {
          const data = await response.json()
          setInitialCategories(data)
          localStorage.setItem('category', JSON.stringify(data))
        } else {
          console.error('카테고리 로딩 실패')
        }
      } catch (err) {
        console.error('서버 오류', err)
      } finally {
        setLoading(false)
      }
    }

    fetchCategory()
  }, [])

  if (loading) return <div>카테고리 불러오는 중...</div>

  return (
    <CategoryProvider initial={initialCategories}>
      <AuthProvider>
        <div className="app">
          <Header />
          <main className="main-content">
            <Routes>
              <Route path="/" element={<Home />} />
              <Route path="/live/:id" element={<LiveDetail />} />
              <Route path="/category/:category" element={<CategoryPage />} />
              <Route path="/login" element={<Login />} />
              <Route path="/signup" element={<Signup />} />
              <Route path="/mypage" element={<MyPage />} />
              <Route path="/notice" element={<NoticeList />} />
              <Route path="/notice/:id" element={<NoticeDetail />} />
              <Route path="/notice/create" element={<NoticeCreate />} />
              <Route path="/notice/edit/:id" element={<NoticeEdit />} />
            </Routes>
          </main>
          <Footer />
        </div>
      </AuthProvider>
    </CategoryProvider>
  )
}

export default App
