import request from '@/utils/request'

export const getBorrows = (params) => request.get('/borrows', { params })

export const getMyBorrows = (params) => request.get('/borrows/my', { params })

export const createBorrow = (data) => request.post('/borrows', data)

export const approveBorrow = (id, data) => request.put(`/borrows/${id}/approve`, data)

export const returnBorrow = (id) => request.put(`/borrows/${id}/return`)
