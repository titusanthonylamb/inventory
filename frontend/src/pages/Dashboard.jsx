import { useEffect, useState } from 'react'
import { Link } from 'react-router'
import { api } from '../api.js'

export default function Dashboard() {
  const [data, setData] = useState(null)
  const [error, setError] = useState(null)

  useEffect(() => {
    Promise.all([api('/api/items'), api('/api/items/low-stock'), api('/api/categories')])
      .then(([items, lowStock, categories]) => setData({ items, lowStock, categories }))
      .catch(setError)
  }, [])

  if (error) return <div className="error">{error.message}</div>
  if (!data) return <p className="empty">Loading…</p>

  const { items, lowStock, categories } = data

  return (
    <>
      <h1>Dashboard</h1>

      <div className="stats">
        <Stat label="Items" value={items.length} />
        <Stat label="Low stock" value={lowStock.length} alert />
        <Stat label="Categories" value={categories.length} />
      </div>

      <div className="card">
        <h2>Needs reordering</h2>
        {lowStock.length === 0 ? (
          <p className="empty">Everything is stocked. Nothing to reorder.</p>
        ) : (
          <table>
            <thead>
              <tr><th>Item</th><th>SKU</th><th>On hand</th><th>Reorder at</th></tr>
            </thead>
            <tbody>
              {lowStock.map(item => (
                <tr key={item.id}>
                  <td><Link to={`/items/${item.id}`}>{item.name}</Link></td>
                  <td>{item.sku}</td>
                  <td>{item.quantityOnHand} {item.unit}</td>
                  <td>{item.reorderThreshold}</td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </div>
    </>
  )
}

function Stat({ label, value, alert = false }) {
  return (
    <div className={alert ? 'stat alert' : 'stat'}>
      <div className="label">{label}</div>
      <div className="value">{value}</div>
    </div>
  )
}