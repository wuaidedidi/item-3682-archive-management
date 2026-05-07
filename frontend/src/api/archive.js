import request from '@/utils/request'

export const getArchives = (params) => request.get('/archives', { params })

export const getArchiveById = (id) => request.get(`/archives/${id}`)

export const createArchive = (formData) =>
  request.post('/archives', formData)

export const updateArchive = (id, formData) =>
  request.put(`/archives/${id}`, formData)

export const deleteArchive = (id) => request.delete(`/archives/${id}`)

export const updateArchiveStatus = (id, status) =>
  request.put(`/archives/${id}/status`, null, { params: { status } })

export const downloadArchive = (id) =>
  request.get(`/archives/download/${id}`, { responseType: 'blob' })
