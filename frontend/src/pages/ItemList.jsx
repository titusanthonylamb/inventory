import { useEffect, useState } from 'react'
import { Link } from 'react-router'
import { api } from '../api.js'

export default function ItemList() {
  const [items, setItems] = useState([])
  const [categories, setCategories] = useState([])
  const [categoryId, setCategoryId] = useState('')
  const [search, setSearch] = useState('')
  const [error, setError] = useState(null)

  useEffect(() => {
    api('/api/categories').then(setCategories).catch(setError)
  }, [])

  // Re-runs whenever categoryId changes
  useEffect(() => {
    const url = categoryId ? `/api/items?categoryId=${categoryId}` : '/api/items'
    api(url).then(setItems).catch(setError)
  }, [categoryId])

  const query = search.trim().toLowerCase()
  const visible = items.filter(item =>
    item.name.toLowerCase().includes(query) || item.sku.toLowerCase().includes(query)
  )

  return (
    <>
      <div className="page-header">
        <h1>Items</h1>
        <Link to="/items/new" className="btn">+ Add item</Link>
      </div>

      {error && <div className="error">{error.message}</div>}

      <div className="card">
        <div className="toolbar">
          <input
            type="search"
            placeholder="Search name or SKU…"
            value={search}
            onChange={e => setSearch(e.target.value)}
          />
          <select value={categoryId} onChange={e => setCategoryId(e.target.value)}>
            <option value="">All categories</option>
            {categories.map(c => (
              <option key={c.id} value={c.id}>{c.name}</option>
            ))}
          </select>
        </div>

        {visible.length === 0 ? (
          <p className="empty">No items match.</p>
        ) : (
          <table>
            <thead>
              <tr><th>Item</th><th>SKU</th><th>Category</th><th>On hand</th><th>Status</th></tr>
            </thead>
            <tbody>
              {visible.map(item => (
                <tr key={item.id}>
                  <td><Link to={`/items/${item.id}`}>{item.name}</Link></td>
                  <td>{item.sku}</td>
                  <td>{item.categoryName}</td>
                  <td>{item.quantityOnHand} {item.unit}</td>
                  <td>
                    {item.lowStock
                      ? <span className="badge low">Low stock</span>
                      : <span className="badge ok">OK</span>}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </div>
    </>
  )
}