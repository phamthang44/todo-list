export type TaskStatus = 'TODO' | 'IN_PROGRESS' | 'COMPLETED'

export interface Task {
  id: string
  name: string
  description: string
  status: TaskStatus
  createdAt: string
  updatedAt: string
}

export interface PageMeta {
  page: number
  size: number
  totalElements: number
  totalPages: number
}

export interface ErrorDetail {
  code: string
  message: string
  traceId?: string
  details?: Record<string, string>
}

export interface ApiResult<T> {
  data?: T
  message?: string
  pagination?: PageMeta
  error?: ErrorDetail
}
