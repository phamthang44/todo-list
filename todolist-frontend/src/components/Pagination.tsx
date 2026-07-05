import type { PageMeta } from '../types'

interface Props {
  meta: PageMeta
  onChange: (page: number) => void
}

export default function Pagination({ meta, onChange }: Props) {
  if (meta.totalPages <= 1) return null

  return (
    <nav className="flex items-center justify-between gap-4 pt-2">
      <button
        onClick={() => onChange(meta.page - 1)}
        disabled={meta.page === 0}
        className="rounded-lg border border-slate-300 bg-white px-4 py-2 text-sm font-medium text-slate-600
          transition hover:bg-slate-50 disabled:cursor-not-allowed disabled:opacity-40"
      >
        ← Previous
      </button>
      <p className="text-sm text-slate-500">
        Page <span className="font-medium text-slate-700">{meta.page + 1}</span> of{' '}
        <span className="font-medium text-slate-700">{meta.totalPages}</span>
        <span className="hidden sm:inline"> · {meta.totalElements} tasks</span>
      </p>
      <button
        onClick={() => onChange(meta.page + 1)}
        disabled={meta.page >= meta.totalPages - 1}
        className="rounded-lg border border-slate-300 bg-white px-4 py-2 text-sm font-medium text-slate-600
          transition hover:bg-slate-50 disabled:cursor-not-allowed disabled:opacity-40"
      >
        Next →
      </button>
    </nav>
  )
}
