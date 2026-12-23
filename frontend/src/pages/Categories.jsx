import { useEffect, useState } from 'react'
import { api } from '../api.js'

export default function Categories() {
  const [categories, setCategories] = useState([])
  const [newName, setNewName] = useState('')
  const [editingId, setEditingId] = useState(null)
  const [editName, setEditName] = useState('')
  const [error, setError] = useState(null)

  async function load() {
    try {
      setCategories(await api('/api/categories'))
    } catch (err) {
      setError(err)
    }
  }

  useEffect(() => { load() }, [])

  async function handleAdd(e) {
    e.preventDefault()
    setError(null)
    try {
      await api('/api/categories', { method: 'POST', body: JSON.stringify({ name: newName }) })
      setNewName('')
      await load()
    } catch (err) {
      setError(err)
    }
  }

  function startEdit(category) {
    setEditingId(category.id)
    setEditName(category.name)
    setError(null)
  }

  async function saveEdit(id) {
    setError(null)
    try {
      await api(`/api/categories/${id}`, { method: 'PUT', body: JSON.stringify({ name: editName }) })
      setEditingId(null)
      await load()
    } catch (err) {
      setError(err)
    }
  }

  async function handleDelete(category) {
    if (!window.confirm(`Delete "${category.name}"?`)) return
    setError(null)
    try {
      await api(`/api/categories/${category.id}`, { method: 'DELETE' })
      await load()
    } catch (err) {
      setError(err)
    }
  }

  return (
    <>
      <h1>Categories</h1>

      {error && (
        <div className="error">
          {error.fieldErrors?.name || error.message}
        </div>
      )}

      <form className="card toolbar" onSubmit={handleAdd}>
        <input
          placeholder="New category name"
          value={newName}
          maxLength={100}
          onChange={e => setNewName(e.target.value)}
        />
        <button className="btn" type="submit">Add</button>
      </form>

      <div className="card">
        {categories.length === 0 ? (
          <p className="empty">No categories yet.</p>
        ) : (
          <table>
            <thead>
              <tr><th>Name</th><th style={{ width: 200 }}></th></tr>
            </thead>
            <tbody>
              {categories.map(c => (
                <tr key={c.id}>
                  <td>
                    {editingId === c.id ? (
                      <input
                        autoFocus
                        value={editName}
                        maxLength={100}
                        onChange={e => setEditName(e.target.value)}
                        onKeyDown={e => {
                          if (e.key === 'Enter') saveEdit(c.id)
                          if (e.key === 'Escape') setEditingId(null)
                        }}
                      />
                    ) : (
                      c.name
                    )}
                  </td>
                  <td>
                    <div className="actions" style={{ marginTop: 0, justifyContent: 'flex-end' }}>
                      {editingId === c.id ? (
                        <>
                          <button className="btn" onClick={() => saveEdit(c.id)}>Save</button>
                          <button className="btn secondary" onClick={() => setEditingId(null)}>Cancel</button>
                        </>
                      ) : (
                        <>
                          <button className="btn secondary" onClick={() => startEdit(c)}>Rename</button>
                          <button className="btn danger" onClick={() => handleDelete(c)}>Delete</button>
                        </>
                      )}
                    </div>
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