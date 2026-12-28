import { createContext, useContext, useState } from 'react'
import { api, session } from '../services/api'

const AuthContext = createContext(null)

export const homeFor = (user) => `/${user.role.toLowerCase()}`

export function AuthProvider({ children }) {
  const [current, setCurrent] = useState(session.read)

  const start = (value) => {
    session.write(value)
    setCurrent(value)
  }

  const value = {
    user: current?.user ?? null,
    login: async (email, password) => start({ user: await api.post('/auth/login', { email, password }) }),
    register: async (form) => start({ user: await api.post('/auth/register', form) }),
    logout: async () => {
      await api.post('/auth/logout').catch(() => {})
      start(null)
    },
  }
  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>
}

export const useAuth = () => useContext(AuthContext)
