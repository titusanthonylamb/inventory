import { useCallback, useEffect, useState } from 'react'
import { Link, useNavigate, useParams } from 'react-router'
import { api } from '../api.js'

export default function ItemDetail() {
  const { id } = useParams()
  const navigate = useNavigate()

  const [item, setItem] = useState(null)
  const [history, setHistory] = useState([])
  const [error, setError] = useState(null)

  // Wrapped in useCallback so it can be reused after recording a movement
  const load = useCallback(async () => {
    try {
      const [itemData, historyData] = await Promise.all([
        api(`/api/items/${id}`),
        api(`/api/items/${id}/movements`),
      ])
      setItem(itemData)
      setHistory(historyData)
      setError(null)
    } catch (err) {
      setError(err)
    }
  }, [id])

  useEffect(() => { load() }, [load])

  async function handleDelete() {
    if (!window.confirm(`Delete "${item.name}"? This can't be undone.`)) return
    try {
      await api(`/api/items/${id}`, { method: 'DELETE' })
      navigate('/items')
    } catch (err) {
      setError(err)
    }
  }

  if (error && !item) return <div className="error">{error.message}</div>
  if (!item) return <p className="empty">Loading…</p>

  return (
    <>
      <div className="page-header">
        <h1>{item.name}</h1>
        <div className="actions">
          <Link to={`/items/${id}/edit`} className="btn secondary">Edit</Link>
          <button className="btn danger" onClick={handleDelete}>Delete</button>
        </div>
      </div>

      {error && <div className="error">{error.message}</div>}

      <div className="detail-grid">
        <div className="card">
          <h2>Stock</h2>
          <div className="big-qty">{item.quantityOnHand} {item.unit}</div>
          {item.lowStock
            ? <span className="badge low">Low stock</span>
            : <span className="badge ok">OK</span>}

          <dl className="info-list" style={{ marginTop: 16 }}>
            <dt>SKU</dt><dd>{item.sku}</dd>
            <dt>Category</dt><dd>{item.categoryName}</dd>
            <dt>Reorder at</dt><dd>{item.reorderThreshold} {item.unit}</dd>
          </dl>
        </div>

        <MovementForm itemId={id} unit={item.unit} onRecorded={load} />
      </div>

      <div className="card">
        <h2>History</h2>
        {history.length === 0 ? (
          <p className="empty">No stock changes yet.</p>
        ) : (
          <table>
            <thead>
              <tr><th>When</th><th>Type</th><th>Change</th><th>Note</th></tr>
            </thead>
            <tbody>
              {history.map(m => (
                <tr key={m.id}>
                  <td>{new Date(m.createdAt).toLocaleString()}</td>
                  <td>{formatType(m.type)}</td>
                  <td className={m.quantityChange > 0 ? 'change pos' : 'change neg'}>
                    {m.quantityChange > 0 ? '+' : ''}{m.quantityChange}
                  </td>
                  <td>{m.note || '—'}</td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </div>
    </>
  )
}

function MovementForm({ itemId, unit, onRecorded }) {
  const [type, setType] = useState('RECEIVED')
  const [quantity, setQuantity] = useState('')
  const [note, setNote] = useState('')
  const [error, setError] = useState(null)
  const [saving, setSaving] = useState(false)

  async function handleSubmit(e) {
    e.preventDefault()   // stop the browser from reloading the page
    setSaving(true)
    setError(null)
    try {
      await api(`/api/items/${itemId}/movements`, {
        method: 'POST',
        body: JSON.stringify({ type, quantity: Number(quantity), note: note.trim() || null }),
      })
      setQuantity('')
      setNote('')
      await onRecorded()   // tell the parent page to reload item + history
    } catch (err) {
      setError(err)
    } finally {
      setSaving(false)
    }
  }

  return (
    <form className="card" onSubmit={handleSubmit}>
      <h2>Record stock</h2>
      {error && <div className="error">{error.message}</div>}

      <div className="field">
        <label htmlFor="type">Type</label>
        <select id="type" value={type} onChange={e => setType(e.target.value)}>
          <option value="RECEIVED">Received (stock in)</option>
          <option value="USED">Used (stock out)</option>
          <option value="ADJUSTMENT">Adjustment (correction)</option>
        </select>
      </div>

      <div className="field">
        <label htmlFor="quantity">Quantity ({unit})</label>
        <input
          id="quantity"
          type="number"
          required
          value={quantity}
          onChange={e => setQuantity(e.target.value)}
        />
        {type === 'ADJUSTMENT' && (
          <span className="hint">Use a negative number to remove stock, e.g. -2 for damaged items.</span>
        )}
      </div>

      <div className="field">
        <label htmlFor="note">Note (optional)</label>
        <input id="note" value={note} maxLength={255} onChange={e => setNote(e.target.value)} />
      </div>

      <button className="btn" type="submit" disabled={saving}>
        {saving ? 'Saving…' : 'Record'}
      </button>
    </form>
  )
}

function formatType(type) {
  return { RECEIVED: 'Received', USED: 'Used', ADJUSTMENT: 'Adjustment' }[type] ?? type
}