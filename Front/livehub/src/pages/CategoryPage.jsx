import { useState, useEffect } from 'react'
import { useParams, useSearchParams } from 'react-router-dom'
import CategoryNav from '../components/CategoryNav'
import LiveCard from '../components/LiveCard'
import './CategoryPage.css'
import BASE_URL from '../config';
import {useCategory} from '../context/CategoryContext';

function CategoryPage() {
  const { category } = useParams();
  const [streams, setStreams] = useState([]);
  const [loading, setLoading] = useState(true);
  const [sortBy, setSortBy] = useState('viewers');
  const { categories } = useCategory();
  const [searchParams] = useSearchParams();
  const searchQuery = searchParams.get('q');

  useEffect(() => {
    setLoading(true);

    const fetchStreamList = async () => {
      try {
        const params = new URLSearchParams({
          page: 0,
          size: 10,
          search: searchQuery == null ? '' : searchQuery, // search 값 필요 시 반영
          category: categories.find(data => data.id == category).name
        });
        
        const response = await fetch(`${BASE_URL}/streaminfo/list?${params}`, {
          method: "GET",
          headers: {
            "Content-Type": "application/json",
          },
          credentials: "include",
        })
  
        if (response.ok) {
          const data = await response.json()
          setStreams(data)
        } else {
          console.error("알림 로딩 실패")
        }

        setLoading(false);
      } catch (error) {
        console.error("알림을 불러오는 중 오류가 발생했습니다:", error)
      }
    }

    fetchStreamList()
  }, [category, searchQuery]);

  const handleSort = (sortType) => {
    setSortBy(sortType);
    
    let sortedStreams = [...streams];
    
    if (sortType === 'viewers') {
      sortedStreams.sort((a, b) => b.viewers - a.viewers);
    } else if (sortType === 'name') {
      sortedStreams.sort((a, b) => a.streamerName.localeCompare(b.streamerName));
    }
    
    setStreams(sortedStreams);
  };

  const getCategoryTitle = () => {
    return categories.find(data => data.id == category).name;
  };

  return (
    <div className="category-page">
      <CategoryNav />
      
      <div className="container">
        <div className="category-header">
          <h1>{getCategoryTitle()}</h1>
          
          <div className="sort-options">
            <span>정렬: </span>
            <button 
              className={sortBy === 'viewers' ? 'active' : ''} 
              onClick={() => handleSort('viewers')}
            >
              시청자 수
            </button>
            <button 
              className={sortBy === 'name' ? 'active' : ''} 
              onClick={() => handleSort('name')}
            >
              스트리머 이름
            </button>
          </div>
        </div>
        
        {loading ? (
          <div className="loading">로딩 중...</div>
        ) : streams.length === 0 ? (
          <div className="no-streams">
            <p>해당 카테고리에 스트리밍이 없습니다.</p>
          </div>
        ) : (
          <div className="category-stream-grid">
            {streams.map(stream => (
              <LiveCard key={stream.id} stream={stream} />
            ))}
          </div>
        )}
      </div>
    </div>
  )
}

export default CategoryPage