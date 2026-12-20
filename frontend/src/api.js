// Calls the backend and returns parsed JSON, or throws an Error with the server's message.
export async function api(path, options = {}) {
  const response = await fetch(path, {
    ...options,
    headers: { 'Content-Type': 'application/json', ...(options.headers || {}) },
  })

  if (response.status === 204) return null

  const body = await response.json().catch(() => null)

  if (!response.ok) {
    const error = new Error(body?.detail || `Request failed (${response.status})`)
    error.status = response.status
    error.fieldErrors = body?.errors || {}
    throw error
  }
  return body
}