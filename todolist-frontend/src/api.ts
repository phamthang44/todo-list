import type { ApiResult, Task, TaskStatus } from './types'

const BASE_URL = '/api/v1/tasks'

export class ApiError extends Error {
  fieldErrors: Record<string, string>

  constructor(message: string, fieldErrors: Record<string, string> = {}) {
    super(message)
    this.fieldErrors = fieldErrors
  }
}

async function request<T>(url: string, init?: RequestInit): Promise<ApiResult<T>> {
  let res: Response
  try {
    res = await fetch(url, {
      headers: { 'Content-Type': 'application/json' },
      ...init,
    })
  } catch {
    throw new ApiError('Cannot reach the server. Is the backend running?')
  }

  const body: ApiResult<T> = await res.json().catch(() => ({}))
  if (!res.ok) {
    const details =
      body.error?.details && typeof body.error.details === 'object' ? body.error.details : {}
    throw new ApiError(body.error?.message ?? `Request failed (${res.status})`, details)
  }
  return body
}

export interface SearchParams {
  keyword?: string
  status?: TaskStatus | ''
  page?: number
  size?: number
}

export function searchTasks(params: SearchParams): Promise<ApiResult<Task[]>> {
  const query = new URLSearchParams()
  if (params.keyword) query.set('keyword', params.keyword)
  if (params.status) query.set('status', params.status)
  query.set('page', String(params.page ?? 0))
  query.set('size', String(params.size ?? 10))
  return request<Task[]>(`${BASE_URL}?${query}`)
}

export function createTask(name: string, description: string): Promise<ApiResult<Task>> {
  return request<Task>(BASE_URL, {
    method: 'POST',
    body: JSON.stringify({ name, description }),
  })
}

export function updateTaskMeta(id: string, name: string, description: string): Promise<ApiResult<Task>> {
  return request<Task>(`${BASE_URL}/${id}`, {
    method: 'PUT',
    body: JSON.stringify({ name, description }),
  })
}

export function updateTaskStatus(id: string, status: TaskStatus): Promise<ApiResult<Task>> {
  return request<Task>(`${BASE_URL}/${id}`, {
    method: 'PATCH',
    body: JSON.stringify({ status }),
  })
}

export function deleteTask(id: string): Promise<ApiResult<void>> {
  return request<void>(`${BASE_URL}/${id}`, { method: 'DELETE' })
}
