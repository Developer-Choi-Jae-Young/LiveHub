// context/CategoryContext.js
import { createContext, useContext, useState } from 'react';
import BASE_URL from '../config';

const CategoryContext = createContext(null);

export function CategoryProvider({ children, initial }) {
  const [categories, setCategories] = useState(initial || null);

  const getCategory = async () => {
    try {
      const response = await fetch(`${BASE_URL}/etc/category`, {
        method: 'GET',
        headers: {
          'Content-Type': 'application/json',
        },
        credentials: 'include',
      });

      if (response.ok) {
        const data = await response.json();
        setCategories(data);
        localStorage.setItem('category', JSON.stringify(data));
      } else {
        console.error('카테고리 로딩 실패');
      }
    } catch (error) {
      console.error('서버 오류', error);
    }
  };

  return (
    <CategoryContext.Provider value={{ categories, setCategories, getCategory }}>
      {children}
    </CategoryContext.Provider>
  );
}

export function useCategory() {
  return useContext(CategoryContext);
}
