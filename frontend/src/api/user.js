import request from '@/utils/request'

export const getUserInfo = () => request.get('/users/info')

export const updateProfile = (data) => request.put('/users/profile', data)

export const updatePassword = (data) => request.put('/users/password', data)

export const getUsers = (params) => request.get('/users', { params })

export const updateUser = (id, data) => request.put(`/users/${id}`, data)

export const deleteUser = (id) => request.delete(`/users/${id}`)

export const resetPassword = (id) => request.put(`/users/${id}/reset-password`)
