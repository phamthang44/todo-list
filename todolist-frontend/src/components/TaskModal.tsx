import { useState, type FormEvent } from 'react'
import { ApiError } from '../api'
import type { Task } from '../types'

interface Props {
  task: Task | null // null = create mode
  onSubmit: (name: string, description: string) => Promise<void>
  onClose: () => void
}

export default function TaskModal({ task, onSubmit, onClose }: Props) {
  const [name, setName] = useState(task?.name ?? '')
  const [description, setDescription] = useState(task?.description ?? '')
  const [fieldErrors, setFieldErrors] = useState<Record<string, string>>({})
  const [saving, setSaving] = useState(false)

  async function handleSubmit(e: FormEvent) {
    e.preventDefault()
    setSaving(true)
    setFieldErrors({})
    try {
      await onSubmit(name.trim(), description.trim())
    } catch (err) {
      if (err instanceof ApiError) {
        setFieldErrors(Object.keys(err.fieldErrors).length ? err.fieldErrors : { name: err.message })
      }
    } finally {
      setSaving(false)
    }
  }

  return (
    <div
      className="fixed inset-0 z-10 grid place-items-center bg-slate-900/40 p-4"
      onClick={onClose}
    >
      <div
        className="w-full max-w-md rounded-2xl bg-white p-6 shadow-xl"
        onClick={(e) => e.stopPropagation()}
      >
        <h2 className="text-lg font-semibold text-slate-800">
          {task ? 'Edit task' : 'New task'}
        </h2>

        <form onSubmit={handleSubmit} className="mt-4 space-y-4">
          <div>
            <label htmlFor="task-name" className="mb-1 block text-sm font-medium text-slate-600">
              Name
            </label>
            <input
              id="task-name"
              value={name}
              onChange={(e) => setName(e.target.value)}
              autoFocus
              maxLength={255}
              placeholder="What needs to be done?"
              className="w-full rounded-lg border border-slate-300 px-3 py-2 text-slate-800 outline-none
                transition focus:border-indigo-500 focus:ring-2 focus:ring-indigo-100"
            />
            {fieldErrors.name && <p className="mt-1 text-sm text-rose-600">{fieldErrors.name}</p>}
          </div>

          <div>
            <label htmlFor="task-desc" className="mb-1 block text-sm font-medium text-slate-600">
              Description
            </label>
            <textarea
              id="task-desc"
              value={description}
              onChange={(e) => setDescription(e.target.value)}
              rows={3}
              maxLength={255}
              placeholder="Add a few details…"
              className="w-full resize-none rounded-lg border border-slate-300 px-3 py-2 text-slate-800
                outline-none transition focus:border-indigo-500 focus:ring-2 focus:ring-indigo-100"
            />
            {fieldErrors.description && (
              <p className="mt-1 text-sm text-rose-600">{fieldErrors.description}</p>
            )}
          </div>

          <div className="flex justify-end gap-2 pt-2">
            <button
              type="button"
              onClick={onClose}
              className="rounded-lg px-4 py-2 text-sm font-medium text-slate-600 transition hover:bg-slate-100"
            >
              Cancel
            </button>
            <button
              type="submit"
              disabled={saving}
              className="rounded-lg bg-indigo-600 px-4 py-2 text-sm font-medium text-white transition
                hover:bg-indigo-700 disabled:opacity-50"
            >
              {saving ? 'Saving…' : task ? 'Save changes' : 'Add task'}
            </button>
          </div>
        </form>
      </div>
    </div>
  )
}
