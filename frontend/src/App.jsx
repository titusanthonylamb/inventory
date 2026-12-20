import { NavLink, Routes, Route } from 'react-router'
import Dashboard from './pages/Dashboard.jsx'
import ItemList from './pages/ItemList.jsx'

export default function App() {
  return (
    <>
      <nav>
        <span className="brand">Inventory Tracker</span>
        <NavLink to="/" end>Dashboard</NavLink>
        <NavLink to="/items">Items</NavLink>
      </nav>

      <main>
        <Routes>
          <Route path="/" element={<Dashboard />} />
          <Route path="/items" element={<ItemList />} />
          <Route path="*" element={<p>Page not found.</p>} />
        </Routes>
      </main>
    </>
  )
}