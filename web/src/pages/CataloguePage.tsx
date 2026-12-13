import { useEffect, useState } from 'react'
import { Link } from 'react-router'
import { api, type Category, type Item, type Page } from '../api'
import { useAuth } from '../auth'
import { StatusBadge } from '../components/StatusBadge'

const countText = (n: number) => (n === 1 ? '1 item' : `${n} items`)

/**
 * US-01 browse the home branch (T-01.4), US-02 category filter (T-02.3),
 * US-03 search while typing (T-03.3).
 */
export function CataloguePage() {
  const { session } = useAuth()
  const [categories, setCategories] = useState<Category[]>([])
  const [categoryId, setCategoryId] = useState<number | undefined>()
  const [search, setSearch] = useState('')
  const [query, setQuery] = useState('')
  const [page, setPage] = useState(0)
  const [result, setResult] = useState<Page<Item> | null>(null)
  const [error, setError] = useState<string | null>(null)

  useEffect(() => {
    api.categories().then(setCategories).catch(() => setCategories([]))
  }, [])

  // Search while typing: wait 300 ms after the last key press before asking the server.
  useEffect(() => {
    const timer = setTimeout(() => {
      setQuery(search.trim())
      setPage(0)
    }, 300)
    return () => clearTimeout(timer)
  }, [search])

  useEffect(() => {
    let cancelled = false
    api.items({ categoryId, q: query || undefined, page })
      .then((r) => { if (!cancelled) { setResult(r); setError(null) } })
      .catch(() => { if (!cancelled) setError('The catalogue cannot be loaded') })
    return () => { cancelled = true }
  }, [categoryId, query, page])

  const chooseCategory = (value: string) => {
    setCategoryId(value ? Number(value) : undefined)
    setPage(0)
  }

  return (
    <section>
      <div className="page-head">
        <div>
          <h1>Catalogue</h1>
          <p className="muted">Items at your home branch: <strong>{session?.branchName}</strong></p>
        </div>
      </div>

      <div className="toolbar">
        <input className="search" type="search" placeholder="Search by name, e.g. drill" value={search}
          onChange={(e) => setSearch(e.target.value)} aria-label="Search items" />
        <select value={categoryId ?? ''} onChange={(e) => chooseCategory(e.target.value)} aria-label="Category">
          <option value="">All categories</option>
          {categories.map((c) => <option key={c.id} value={c.id}>{c.name}</option>)}
        </select>
        {categoryId && <button className="link" onClick={() => chooseCategory('')}>Clear filter</button>}
      </div>

      {error && <p className="notice error">{error}</p>}

      {result && result.content.length === 0 && <p className="notice">No items found</p>}

      <ul className="grid">
        {result?.content.map((item) => (
          <li key={item.id}>
            <Link to={`/items/${item.id}`} className="item-card">
              <span className="category">{item.category.name}</span>
              <span className="item-name">{item.name}</span>
              <StatusBadge status={item.status} />
            </Link>
          </li>
        ))}
      </ul>

      {result && result.totalPages > 1 && (
        <nav className="pager" aria-label="Pages">
          <button disabled={page === 0} onClick={() => setPage(page - 1)}>‹ Previous</button>
          <span>Page {page + 1} of {result.totalPages} · {countText(result.totalElements)}</span>
          <button disabled={page + 1 >= result.totalPages} onClick={() => setPage(page + 1)}>Next ›</button>
        </nav>
      )}
      {result && result.totalPages <= 1 && result.totalElements > 0 && (
        <p className="muted center">{countText(result.totalElements)}</p>
      )}
    </section>
  )
}
