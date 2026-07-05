import type { Task, TaskStatus } from '../types'

const STATUS_STYLES: Record<TaskStatus, { label: string; badge: string }> = {
  TODO: { label: 'To do', badge: 'bg-slate-100 text-slate-700' },
  IN_PROGRESS: { label: 'In progress', badge: 'bg-amber-100 text-amber-700' },
  COMPLETED: { label: 'Completed', badge: 'bg-emerald-100 text-emerald-700' },
}

interface Props {
  task: Task
  busy: boolean
  onStatusChange: (task: Task, status: TaskStatus) => void
  onEdit: (task: Task) => void
  onDelete: (task: Task) => void
}

export default function TaskCard({ task, busy, onStatusChange, onEdit, onDelete }: Props) {
  const done = task.status === 'COMPLETED'
  const status = STATUS_STYLES[task.status]

  return (
    <li
      className={`flex flex-col gap-3 rounded-xl border border-slate-200 bg-white p-4 shadow-sm transition
        sm:flex-row sm:items-center ${busy ? 'opacity-60' : 'hover:shadow-md'}`}
    >
      <button
        onClick={() => onStatusChange(task, done ? 'TODO' : 'COMPLETED')}
        disabled={busy}
        aria-label={done ? 'Mark as not completed' : 'Mark as completed'}
        title={done ? 'Mark as not completed' : 'Mark as completed'}
        className={`grid h-6 w-6 shrink-0 place-items-center rounded-full border-2 transition
          ${done ? 'border-emerald-500 bg-emerald-500 text-white' : 'border-slate-300 text-transparent hover:border-emerald-400'}`}
      >
        <svg viewBox="0 0 16 16" className="h-3.5 w-3.5" fill="none" stroke="currentColor" strokeWidth="3">
          <path d="M2.5 8.5l3.5 3.5 7-8" strokeLinecap="round" strokeLinejoin="round" />
        </svg>
      </button>

      <div className="min-w-0 flex-1">
        <p className={`truncate font-medium ${done ? 'text-slate-400 line-through' : 'text-slate-800'}`}>
          {task.name}
        </p>
        <p className="truncate text-sm text-slate-500">{task.description}</p>
      </div>

      <div className="flex items-center gap-2 sm:shrink-0">
        <div className="relative">
          <select
            value={task.status}
            onChange={(e) => onStatusChange(task, e.target.value as TaskStatus)}
            disabled={busy}
            aria-label="Change status"
            title="Change status"
            className={`cursor-pointer appearance-none rounded-full py-1 pl-3 pr-7 text-xs font-medium
              outline-none transition focus:ring-2 focus:ring-indigo-200 ${status.badge}`}
          >
            {Object.entries(STATUS_STYLES).map(([value, s]) => (
              <option key={value} value={value}>
                {s.label}
              </option>
            ))}
          </select>
          <svg
            viewBox="0 0 16 16"
            className="pointer-events-none absolute right-2 top-1/2 h-3 w-3 -translate-y-1/2 opacity-60"
            fill="none"
            stroke="currentColor"
            strokeWidth="2"
          >
            <path d="M4 6l4 4 4-4" strokeLinecap="round" strokeLinejoin="round" />
          </svg>
        </div>
        <button
          onClick={() => onEdit(task)}
          disabled={busy}
          className="rounded-lg px-2.5 py-1.5 text-sm text-slate-500 transition hover:bg-slate-100 hover:text-slate-700"
        >
          Edit
        </button>
        <button
          onClick={() => onDelete(task)}
          disabled={busy}
          className="rounded-lg px-2.5 py-1.5 text-sm text-rose-500 transition hover:bg-rose-50 hover:text-rose-600"
        >
          Delete
        </button>
      </div>
    </li>
  )
}
