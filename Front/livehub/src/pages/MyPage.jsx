import { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { useCategory } from '../context/CategoryContext';
import Swal from 'sweetalert2';
import './MyPage.css';
import BASE_URL from '../config';

function MyPage() {
  const { categories } = useCategory();
  const { user, isAuthenticated, logout } = useAuth();
  const navigate = useNavigate();
  const [streamTitle, setStreamTitle] = useState('');
  const [streamDescription, setStreamDescription] = useState('');
  const [streamCategory, setStreamCategory] = useState('');
  const [isSaved, setIsSaved] = useState(false);
  const [isUploading, setIsUploading] = useState(false);

  const deleteUser = () => {
    Swal.fire({
      title: '회원탈퇴',
      input: 'password',
      inputPlaceholder: '비밀번호를 입력하세요',
      showCancelButton: true
    }).then((result) => {
      if (result.isConfirmed) {
        const inputPassword = result.value;
        fetch(`${BASE_URL}/mypage/delete`, {
          method: 'POST',
          credentials: 'include',
          headers: { 'Content-Type': 'application/json' },
          body: JSON.stringify({ userId: user.userId, password: inputPassword})
        })
        .then(res => {
          if (res.ok) {
            Swal.fire('탈퇴 완료', '탈퇴가 완료되었습니다.', 'success');
            logout();
          } else {
            Swal.fire('오류', '변경에 실패했습니다.', 'error');
          }
        });
      }
    });
  }

  const updatePassword = () => {
    Swal.fire({
      title: '비밀번호 변경',
      html: `
        <input type="password" id="current-password" class="swal2-input" placeholder="현재 비밀번호">
        <input type="password" id="new-password" class="swal2-input" placeholder="새 비밀번호">
        <input type="password" id="confirm-password" class="swal2-input" placeholder="새 비밀번호 확인">
      `,
      focusConfirm: false,
      showCancelButton: true,
      confirmButtonText: '변경',
      preConfirm: () => {
        const current = document.getElementById('current-password').value;
        const next = document.getElementById('new-password').value;
        const confirm = document.getElementById('confirm-password').value;
  
        const passwordRegex = /^(?=.*[a-z])(?=.*[A-Z])(?=.*\d)(?=.*[!@#$%^&*()_+\-=\[\]{};':"\\|,.<>\/?]).{8,}$/;
  
        if (!current || !next || !confirm) {
          Swal.showValidationMessage('모든 입력란을 작성해주세요.');
          return false;
        }
  
        if (next !== confirm) {
          Swal.showValidationMessage('새 비밀번호가 일치하지 않습니다.');
          return false;
        }
  
        if (!passwordRegex.test(next)) {
          Swal.showValidationMessage(
            '비밀번호는 8자 이상, 대소문자, 숫자, 특수문자를 모두 포함해야 합니다.'
          );
          return false;
        }
  
        return { current, next };
      }
    }).then((result) => {
      if (result.isConfirmed) {
        const { current, next } = result.value;
  
        const fetchModifyPassword = async () => {
          if (user) {
            try {
              const res = await fetch(`${BASE_URL}/mypage/modify/password`, {
                method: 'POST',
                headers: {
                  'Content-Type': 'application/json',
                },
                credentials: 'include',
                body: JSON.stringify({
                  userId: user.userId,
                  currentPassword: current,
                  newPassword: next
                }),
              });
  
              if (res.ok) {
                Swal.fire('변경 완료', '비밀번호가 변경되었습니다. 다시 로그인 해주세요.', 'success').then(() => {
                  logout(); // 비밀번호 바뀌었으면 로그아웃 처리
                });
              } else {
                Swal.fire('에러 발생', '비밀번호 변경을 못하였습니다.', 'error');
              }
            } catch (error) {
              console.error('비밀번호 변경 실패:', error);
              Swal.fire('에러', '서버 오류가 발생했습니다.', 'error');
            }
          }
        };
  
        fetchModifyPassword();
      }
    });
  };

  // 컴포넌트 마운트 시 사용자의 기존 방송 정보 불러오기
  useEffect(() => {
    const fetchUser = async () => {
      if (user) {
        try {
          const res = await fetch(`${BASE_URL}/user/get-current-member`, {
            method: 'GET',
            headers: {
              'Content-Type': 'application/json',
            },
            credentials: 'include'
          });
  
          if (res.ok) {
            const data = await res.json();
            data.avatar = `${BASE_URL}/etc/uploads/` + data.userId; 
            console.log(data);
            localStorage.setItem('user', JSON.stringify(data));
            setStreamTitle(data.streamRoomTitle || '');
            setStreamCategory(data.category || '');
            setStreamDescription(data.description || '');
          }
        } catch (error) {
          console.error('유저 정보 불러오기 실패:', error);
        }
      }
    };
  
    fetchUser();
  
    if (user) {
      setStreamTitle(user.streamRoomTitle || '');
      setStreamCategory(user.category || '');
      setStreamDescription(user.description || '');
    }
  }, [user]);

  if (!isAuthenticated || !user) {
    return null; // 로그인하지 않은 경우 아무것도 렌더링하지 않음
  }

  // 방송 정보 저장 함수
  const saveStreamInfo = () => {
    Swal.fire({
      title: '정말로 저장하시겠습니까?',
      text: '입력한 방송 정보가 저장됩니다.',
      icon: 'question',
      showCancelButton: true,
      confirmButtonText: '예',
      cancelButtonText: '아니오'
    }).then((result) => {
      if (result.isConfirmed) {
        const fetchModifyStreamInfo = async () => {
          if (user) {
            try {
              const res = await fetch(`${BASE_URL}/mypage/modify/streaminfo`, {
                method: 'POST',
                headers: {
                  'Content-Type': 'application/json',
                },
                credentials: 'include',
                body: JSON.stringify({ userId: user.userId, streamRoomTitle: streamTitle, category: streamCategory, description: streamDescription})
              });
      
              if (res.ok) {
              }
            } catch (error) {
              console.error('방송정보 저장 실패:', error);
            }
          }
        };
      
        fetchModifyStreamInfo();

        setIsSaved(true);
        setTimeout(() => setIsSaved(false), 2000);
  
        Swal.fire('저장 완료', '방송 정보가 저장되었습니다.', 'success');
      }
    });
  };

  const handleImageUpload = async (event) => {
    const file = event.target.files[0]
    if (!file) return

    // 파일 유효성 검사
    const validTypes = ["image/jpeg", "image/png", "image/gif", "image/webp"]
    if (!validTypes.includes(file.type)) {
      Swal.fire("오류", "이미지 파일만 업로드 가능합니다 (JPEG, PNG, GIF, WEBP)", "error")
      return
    }

    // 파일 크기 제한 (5MB)
    if (file.size > 5 * 1024 * 1024) {
      Swal.fire("오류", "파일 크기는 5MB 이하여야 합니다", "error")
      return
    }

    setIsUploading(true)

    try {
      const formData = new FormData()
      formData.append("file", file)

      const response = await fetch(`${BASE_URL}/etc/image/uploads`, {
        method: "POST",
        credentials: "include",
        body: formData,
      })

      if (!response.ok) {
        throw new Error("이미지 업로드에 실패했습니다")
      }

      const imageUrl = await response.text()

      // 로컬 사용자 정보 업데이트
      const updatedUser = { ...user, avatar: imageUrl }
      localStorage.setItem("user", JSON.stringify(updatedUser))

      // 화면에 바로 반영 (실제 구현에서는 AuthContext의 상태 업데이트 함수를 호출해야 함)
      Swal.fire("성공", "프로필 이미지가 업데이트되었습니다", "success")

      // 페이지 새로고침 (실제 구현에서는 상태 업데이트로 대체 가능)
      //window.location.reload()
    } catch (error) {
      console.error("이미지 업로드 오류:", error)
      Swal.fire("오류", error.message, "error")
    } finally {
      setIsUploading(false)
    }
  }

  // 파일 입력 트리거 함수
  const triggerFileInput = () => {
    document.getElementById("profile-image-upload").click()
  }
  const avatarStyles = {
    avatarContainer: {
      position: "relative",
      cursor: "pointer",
      borderRadius: "50%",
      overflow: "hidden",
      width: "120px",
      height: "120px",
    },
    avatarOverlay: {
      position: "absolute",
      top: 0,
      left: 0,
      width: "100%",
      height: "100%",
      backgroundColor: "rgba(0, 0, 0, 0.5)",
      display: "flex",
      flexDirection: "column",
      justifyContent: "center",
      alignItems: "center",
      opacity: 0,
      transition: "opacity 0.3s",
      color: "white",
    },
    avatarOverlayHover: {
      ":hover": {
        opacity: 1,
      },
    },
    avatarIcon: {
      fontSize: "24px",
      marginBottom: "5px",
    },
    avatarText: {
      fontSize: "14px",
    },
    spinner: {
      width: "30px",
      height: "30px",
      border: "3px solid rgba(255, 255, 255, 0.3)",
      borderRadius: "50%",
      borderTopColor: "white",
      animation: "spin 1s linear infinite",
    },
  }
  return (
    <div className="mypage">
      <div className="container">
        <div className="mypage-header">
          <h1>마이페이지</h1>
        </div>
        
        <div className="mypage-content">
          <div className="profile-section">
            <div className="profile-image">
              <input
                type="file"
                id="profile-image-upload"
                accept="image/*"
                onChange={handleImageUpload}
                style={{ display: "none" }}
              />
              <div style={avatarStyles.avatarContainer} onClick={triggerFileInput} className="avatar-container">
                <img
                  src={user.avatar || "/placeholder.svg"}
                  alt={user.name}
                  onError={(e) => {
                    e.target.onerror = null // 무한 루프 방지
                    e.target.src = "/placeholder.svg" // 대체 이미지
                  }}
                  className="avatar-img"
                  style={{ width: "100%", height: "100%", objectFit: "cover" }}
                />
                <div
                  style={{
                    ...avatarStyles.avatarOverlay,
                    opacity: isUploading ? 1 : 0,
                  }}
                  className="avatar-overlay"
                >
                  {isUploading ? (
                    <div style={avatarStyles.spinner}></div>
                  ) : (
                    <>
                      <i className="fas fa-camera" style={avatarStyles.avatarIcon}></i>
                      <span style={avatarStyles.avatarText}>변경</span>
                    </>
                  )}
                </div>
              </div>
            </div>
            <div className="profile-info">
              <h2>{user.name}</h2>
              <p className="username">@{user.userId}</p>
              <p className="email">{user.email}</p>
            </div>
          </div>
          
          <div className="stream-key-section">
            <h3>스트림 키</h3>
            <div className="stream-key-container">
              <input 
                type="text" 
                value={user.streamKey} 
                readOnly 
                className="stream-key-input"
              />
              <button 
                className="copy-button"
                onClick={() => {
                  navigator.clipboard.writeText(user.streamKey);
                  alert('스트림 키가 클립보드에 복사되었습니다.');
                }}
              >
                복사
              </button>
            </div>
            <p className="stream-key-warning">
              <i className="fas fa-exclamation-triangle"></i>
              스트림 키는 절대 공유하지 마세요. 이 키를 통해 귀하의 계정으로 방송할 수 있습니다.
            </p>
          </div>
          
          {/* 방송 정보 설정 섹션 (새로 추가) */}
          <div className="stream-info-section">
            <h3>방송 정보 설정</h3>
            <div className="stream-info-form">
              {/* 방송 제목 입력 */}
              <div className="form-group">
                <label htmlFor="streamTitle">방송 제목</label>
                <input 
                  type="text" 
                  id="streamTitle"
                  value={streamTitle}
                  onChange={(e) => setStreamTitle(e.target.value)}
                  placeholder="방송 제목을 입력하세요"
                  className="stream-title-input"
                  maxLength="100"
                />
                <small className="char-count">{streamTitle.length}/100</small>
              </div>

              <div className="form-group">
                <label htmlFor="streamDescription">방송 설명</label>
                <input 
                  type="text" 
                  id="streamDescription"
                  value={streamDescription}
                  onChange={(e) => setStreamDescription(e.target.value)}
                  placeholder="방송 설명을 입력하세요"
                  className="stream-title-input"
                  maxLength="100"
                />
                <small className="char-count">{streamDescription.length}/100</small>
              </div>
              
              {/* 방송 카테고리 선택 */}
              <div className="form-group">
                <label htmlFor="streamCategory">방송 카테고리</label>
                <select 
                  id="streamCategory"
                  value={streamCategory}
                  onChange={(e) => setStreamCategory(e.target.value)}
                  className="stream-category-select"
                >
                  <option value="">카테고리 선택</option>
                  {categories.map(category => (
                    <option key={category.id} value={category.id}>
                      {category.name}
                    </option>
                  ))}
                </select>
              </div>
              
              {/* 저장 버튼 */}
              <div className="form-actions">
                <button 
                  className="save-button"
                  onClick={saveStreamInfo}
                  disabled={!streamTitle || !streamCategory || !streamDescription}
                >
                  {isSaved ? "저장됨" : "저장"}
                </button>
              </div>
            </div>
          </div>
          
          <div className="settings-section">
            <h3>계정 설정</h3>
            <div className="settings-options">
              <button className="settings-button" onClick={updatePassword}>비밀번호 변경</button>
              <button className="settings-button danger" onClick={deleteUser}>계정 삭제</button>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
}

export default MyPage;