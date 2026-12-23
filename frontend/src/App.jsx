import { NavLink, Routes, Route } from 'react-router'
import Dashboard from './pages/Dashboard.jsx'
import ItemList from './pages/ItemList.jsx'
import ItemDetail from './pages/ItemDetail.jsx'
import ItemForm from './pages/ItemForm.jsx'
import Categories from './pages/Categories.jsx'

export default function App() {
  return (
    <>
      <nav>
        <span className="brand">Inventory Tracker</span>
        <NavLink to="/" end>Dashboard</NavLink>
        <NavLink to="/items">Items</NavLink>
        <NavLink to="/categories">Categories</NavLink>
      </nav>

      <main>
        <Routes>
          <Route path="/" element={<Dashboard />} />
          <Route path="/items" element={<ItemList />} />
          <Route path="/items/new" element={<ItemForm />} />
          <Route path="/items/:id" element={<ItemDetail />} />
          <Route path="/items/:id/edit" element={<ItemForm />} />
          <Route path="*" element={<p>Page not found.</p>} />
          <Route path="/categories" element={<Categories />} />
        </Routes>
      </main>
    </>
  )
}