import { useEffect, useState } from 'react'
import { Link, useNavigate, useParams } from 'react-router'
import { api } from '../api.js'

const EMPTY = { name: '', sku: '', unit: '', reorderThreshold: 0, categoryId: '' }

export default function ItemForm() {
  const { id } = useParams()          // undefined on /items/new
  const isEdit = Boolean(id)
  const navigate = useNavigate()

  const [form, setForm] = useState(EMPTY)
  const [categories, setCategories] = useState([])
  const [error, setError] = useState(null)
  const [fieldErrors, setFieldErrors] = useState({})
  const [saving, setSaving] = useState(false)

  useEffect(() => {
    api('/api/categories').then(setCategories).catch(setError)

    if (isEdit) {
      api(`/api/items/${id}`)
        .then(item => setForm({
          name: item.name,
          sku: item.sku,
          unit: item.unit,
          reorderThreshold: item.reorderThreshold,
          categoryId: String(item.categoryId),
        }))
        .catch(setError)
    }
  }, [id, isEdit])

  // One change handler for every input, using the input's name attribute
  function handleChange(e) {
    const { name, value } = e.target
    setForm(prev => ({ ...prev, [name]: value }))
    setFieldErrors(prev => ({ ...prev, [name]: undefined }))
  }

  async function handleSubmit(e) {
    e.preventDefault()
    setSaving(true)
    setError(null)
    setFieldErrors({})

    const body = JSON.stringify({
      ...form,
      reorderThreshold: Number(form.reorderThreshold),
      categoryId: form.categoryId ? Number(form.categoryId) : null,
    })

    try {
      const saved = isEdit
        ? await api(`/api/items/${id}`, { method: 'PUT', body })
        : await api('/api/items', { method: 'POST', body })
      navigate(`/items/${saved.id}`)
    } catch (err) {
      setError(err)
      setFieldErrors(err.fieldErrors || {})
    } finally {
      setSaving(false)
    }
  }

  return (
    <>
      <h1>{isEdit ? 'Edit item' : 'Add item'}</h1>

      <form className="card" onSubmit={handleSubmit} noValidate>
        {error && <div className="error">{error.message}</div>}

        <Field label="Name" name="name" value={form.name} onChange={handleChange} error={fieldErrors.name} />

        <div className="form-row">
          <Field label="SKU" name="sku" value={form.sku} onChange={handleChange} error={fieldErrors.sku}
                 hint="Saved in uppercase, e.g. CLN-002" />
          <Field label="Unit" name="unit" value={form.unit} onChange={handleChange} error={fieldErrors.unit}
                 hint="boxes, rolls, lbs, each…" />
        </div>

        <div className="form-row">
          <Field label="Reorder at" name="reorderThreshold" type="number" min="0"
                 value={form.reorderThreshold} onChange={handleChange} error={fieldErrors.reorderThreshold} />

          <div className="field">
            <label htmlFor="categoryId">Category</label>
            <select id="categoryId" name="categoryId" value={form.categoryId} onChange={handleChange}
                    className={fieldErrors.categoryId ? 'invalid' : ''}>
              <option value="">Choose a category…</option>
              {categories.map(c => <option key={c.id} value={c.id}>{c.name}</option>)}
            </select>
            {fieldErrors.categoryId && <span className="field-error">{fieldErrors.categoryId}</span>}
          </div>
        </div>

        <div className="actions">
          <button className="btn" type="submit" disabled={saving}>
            {saving ? 'Saving…' : isEdit ? 'Save changes' : 'Create item'}
          </button>
          <Link to={isEdit ? `/items/${id}` : '/items'} className="btn secondary">Cancel</Link>
        </div>
      </form>
    </>
  )
}

function Field({ label, name, error, hint, ...inputProps }) {
  return (
    <div className="field">
      <label htmlFor={name}>{label}</label>
      <input id={name} name={name} className={error ? 'invalid' : ''} {...inputProps} />
      {error ? <span className="field-error">{error}</span> : hint && <span className="hint">{hint}</span>}
    </div>
  )
}