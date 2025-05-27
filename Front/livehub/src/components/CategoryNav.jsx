import { Link } from 'react-router-dom'
import './CategoryNav.css'
import {useCategory} from '../context/CategoryContext'

function CategoryNav() {
  const { categories } = useCategory();
  
  return (
    <div className="category-nav">
      <div className="container">
        <ul className="category-list">
          {categories.map(category => (
            <li key={category.id}>
              <Link to={`/category/${category.id}`}>{category.name}</Link>
            </li>
          ))}
        </ul>
      </div>
    </div>
  )
}

export default CategoryNav