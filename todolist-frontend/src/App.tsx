import { useCallback, useEffect, useState } from 'react'
import * as api from './api'
import TaskCard from './components/TaskCard'
import TaskModal from './components/TaskModal'
import Pagination from './components/Pagination'
import type { PageMeta, Task, TaskStatus } from './types'

const FILTERS: { value: TaskStatus | ''; label: string }[] = [
  { value: '', label: 'All' },
  { value: 'TODO', label: 'To do' },
  { value: 'IN_PROGRESS', label: 'In progress' },
  { value: 'COMPLETED', label: 'Completed' },
]

type ModalState = { mode: 'create' } | { mode: 'edit'; task: Task } | null

export default function App() {
  const [tasks, setTasks] = useState<Task[]>([])
  const [meta, setMeta] = useState<PageMeta | null>(null)
  const [page, setPage] = useState(0)
  const [status, setStatus] = useState<TaskStatus | ''>('')
  const [search, setSearch] = useState('')
  const [keyword, setKeyword] = useState('')
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<string | null>(null)
  const [busyId, setBusyId] = useState<string | null>(null)
  const [modal, setModal] = useState<ModalState>(null)

  // debounce typing → keyword used for the actual query
  useEffect(() => {
    const t = setTimeout(() => {
      setKeyword(search)
      setPage(0)
    }, 350)
    return () => clearTimeout(t)
  }, [search])

  const load = useCallback(async () => {
    setLoading(true)
    setError(null)
    try {
      const result = await api.searchTasks({ keyword, status, page })
      setTasks(result.data ?? [])
      setMeta(result.pagination ?? null)
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Something went wrong')
    } finally {
      setLoading(false)
    }
  }, [keyword, status, page])

  useEffect(() => {
    void load()
  }, [load])

  async function withReload(action: () => Promise<unknown>) {
    setError(null)
    try {
      await action()
      await load()
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Something went wrong')
    }
  }

  async function handleStatusChange(task: Task, newStatus: TaskStatus) {
    if (newStatus === task.status) return
    setBusyId(task.id)
    await withReload(() => api.updateTaskStatus(task.id, newStatus))
    setBusyId(null)
  }

  async function handleDelete(task: Task) {
    if (!confirm(`Delete "${task.name}"?`)) return
    setBusyId(task.id)
    await withReload(() => api.deleteTask(task.id))
    setBusyId(null)
  }

  // submit inside the modal: let ApiError propagate so the form shows field errors
  async function handleModalSubmit(name: string, description: string) {
    if (modal?.mode === 'edit') {
      await api.updateTaskMeta(modal.task.id, name, description)
    } else {
      await api.createTask(name, description)
    }
    setModal(null)
    await load()
  }

  return (
    <div className="min-h-screen bg-slate-50 text-slate-800">
      <div className="mx-auto max-w-3xl px-4 py-8 sm:py-12">
        <header className="flex flex-wrap items-center justify-between gap-3">
          <div>
            <h1 className="text-2xl font-bold sm:text-3xl">My Tasks</h1>
            {meta && (
              <p className="text-sm text-slate-500">
                {meta.totalElements} task{meta.totalElements === 1 ? '' : 's'}
              </p>
            )}
          </div>
          <button
            onClick={() => setModal({ mode: 'create' })}
            className="rounded-lg bg-indigo-600 px-4 py-2 text-sm font-medium text-white shadow-sm
              transition hover:bg-indigo-700"
          >
            + New task
          </button>
        </header>

        <div className="mt-6 flex flex-col gap-3 sm:flex-row sm:items-center">
          <input
            value={search}
            onChange={(e) => setSearch(e.target.value)}
            type="search"
            placeholder="Search tasks…"
            className="w-full rounded-lg border border-slate-300 bg-white px-3 py-2 outline-none
              transition focus:border-indigo-500 focus:ring-2 focus:ring-indigo-100 sm:max-w-xs"
          />
          <div className="flex flex-wrap gap-1 rounded-lg bg-slate-200/60 p-1">
            {FILTERS.map((f) => (
              <button
                key={f.value}
                onClick={() => {
                  setStatus(f.value)
                  setPage(0)
                }}
                className={`rounded-md px-3 py-1.5 text-sm font-medium transition ${
                  status === f.value
                    ? 'bg-white text-slate-800 shadow-sm'
                    : 'text-slate-500 hover:text-slate-700'
                }`}
              >
                {f.label}
              </button>
            ))}
          </div>
        </div>

        {error && (
          <div className="mt-4 flex items-center justify-between rounded-lg border border-rose-200 bg-rose-50 px-4 py-3 text-sm text-rose-700">
            <span>{error}</span>
            <button onClick={() => void load()} className="font-medium underline">
              Retry
            </button>
          </div>
        )}

        <main className="mt-6">
          {loading ? (
            <ul className="space-y-3">
              {Array.from({ length: 4 }, (_, i) => (
                <li key={i} className="h-20 animate-pulse rounded-xl bg-slate-200/70" />
              ))}
            </ul>
          ) : tasks.length === 0 ? (
            <div className="rounded-xl border border-dashed border-slate-300 py-16 text-center">
              <p className="text-lg font-medium text-slate-600">No tasks found</p>
              <p className="mt-1 text-sm text-slate-500">
                {keyword || status
                  ? 'Try a different search or filter.'
                  : 'Create your first task to get started.'}
              </p>
            </div>
          ) : (
            <ul className="space-y-3">
              {tasks.map((task) => (
                <TaskCard
                  key={task.id}
                  task={task}
                  busy={busyId === task.id}
                  onStatusChange={handleStatusChange}
                  onEdit={(t) => setModal({ mode: 'edit', task: t })}
                  onDelete={handleDelete}
                />
              ))}
            </ul>
          )}

          {meta && !loading && <div className="mt-6"><Pagination meta={meta} onChange={setPage} /></div>}
        </main>
      </div>

      {modal && (
        <TaskModal
          task={modal.mode === 'edit' ? modal.task : null}
          onSubmit={handleModalSubmit}
          onClose={() => setModal(null)}
        />
      )}
    </div>
  )
}
