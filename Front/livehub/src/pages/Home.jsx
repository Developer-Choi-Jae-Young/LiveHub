import { useState, useEffect } from 'react';
import Slider from 'react-slick';
import LiveCard from '../components/LiveCard';
import './Home.css';
import "slick-carousel/slick/slick.css";
import "slick-carousel/slick/slick-theme.css";
import { useCategory } from '../context/CategoryContext';
import BASE_URL from '../config';


// 배너 데이터 (실제로는 API에서 가져와야 함)
const bannerData = [
  {
    id: 1,
    title: '신규 회원 가입 이벤트',
    description: '지금 가입하면 프리미엄 1개월 무료!',
    imageUrl: 'https://picsum.photos/seed/banner1/1200/400',
    link: '/notice/1'
  },
  {
    id: 2,
    title: '인기 스트리머 특집',
    description: '이번 주 가장 인기있는 스트리머를 만나보세요',
    imageUrl: 'https://picsum.photos/seed/banner2/1200/400',
    link: '/notice/1'
  },
  {
    id: 3,
    title: '게임 토너먼트 생중계',
    description: '연말 최고의 게임 대회를 놓치지 마세요',
    imageUrl: 'https://picsum.photos/seed/banner3/1200/400',
    link: '/notice/1'
  },
  {
    id: 4,
    title: '모바일 앱 출시',
    description: '언제 어디서나 좋아하는 방송을 시청하세요',
    imageUrl: 'https://picsum.photos/seed/banner4/1200/400',
    link: '/notice/1'
  }
];

// 배너 컴포넌트
const Banner = ({ banner }) => {
  return (
    <div className="banner-item">
      <a href={banner.link} className="banner-link">
        <img src={banner.imageUrl || "/placeholder.svg"} alt={banner.title} className="banner-image" />
        <div className="banner-content">
          <h2>{banner.title}</h2>
          <p>{banner.description}</p>
        </div>
      </a>
    </div>
  );
};

function Home() {
  const [categoryStreams, setCategoryStreams] = useState({});
  const { categories } = useCategory();
  const category = ["인기", ...categories.map(c => c.name)];

  useEffect(() => {
    const fetchHomeLiveList = async () => {
      const streamsByCategory = {}; // fetch 결과 저장용
  
      try {
        const results = await Promise.all(
          category.map(async (data) => {
            const searchCategory = data === "인기" ? "" : data;
  
            const params = new URLSearchParams({
              page: 0,
              size: 10,
              search: "", // search 값 필요 시 반영
              category: searchCategory
            });
            const response = await fetch(`${BASE_URL}/streaminfo/list?${params}`, {
              method: "GET",
              headers: {
                "Content-Type": "application/json",
              },
              credentials: "include",
            });
  
            if (response.ok) {
              const resData = await response.json();
              return { category: data, streams: resData };
            } else {
              console.error(`${data} 카테고리의 방송 로딩 실패`);
              return { category: data, streams: [] };
            }
          })
        );
  
        // 결과를 객체 형태로 정리
        results.forEach(({ category, streams }) => {
          streamsByCategory[category] = streams;
        });
  
        setCategoryStreams(streamsByCategory);
      } catch (error) {
        console.error("카테고리별 방송을 불러오는 중 오류 발생:", error);
      }
    };
  
    fetchHomeLiveList();
  }, []);
  

  // 배너 슬라이더 설정
  const bannerSettings = {
    dots: false,
    arrows: false,
    infinite: true,
    speed: 1000,
    slidesToShow: 1,
    slidesToScroll: 1,
    autoplay: true,
    autoplaySpeed: 3000, // 1초마다 자동 슬라이드
    pauseOnHover: false,
    fade: true
  };

  // 스트림 슬라이더 설정
  const sliderSettings = {
    dots: false,
    infinite: false,
    speed: 500,
    slidesToShow: 4,
    slidesToScroll: 1,
    responsive: [
      {
        breakpoint: 1200,
        settings: {
          slidesToShow: 3,
        }
      },
      {
        breakpoint: 992,
        settings: {
          slidesToShow: 2,
        }
      },
      {
        breakpoint: 576,
        settings: {
          slidesToShow: 1,
        }
      }
    ]
  };

  return (
    <div className="home-page">
      {/* 배너 슬라이더 */}
      <div className="banner-slider-container">
        <Slider {...bannerSettings}>
          {bannerData.map(banner => (
            <Banner key={banner.id} banner={banner} />
          ))}
        </Slider>
      </div>

      <div className="container">
        {category.map(category => {
          const streams = categoryStreams[category];
          
          return (
            <section key={category} className="stream-section">
              <div className="section-header">
                <h2>{category} TOP 10</h2>
              </div>
              
              <div className="stream-slider">
                {streams && streams.length > 0 ? (
                  <Slider {...sliderSettings}>
                    {streams.map(stream => (
                      <div key={stream.id} className="slider-item">
                        <LiveCard stream={stream} />
                      </div>
                    ))}
                  </Slider>
                ) : (
                  <div className="no-streams">방송을 찾을 수 없습니다</div>
                )}
              </div>
            </section>
          );
        })}
      </div>
    </div>
  );
}

export default Home;