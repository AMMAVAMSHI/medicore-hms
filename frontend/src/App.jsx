import { lazy, Suspense } from 'react'
import { Navigate, Route, Routes } from 'react-router-dom'
import { homeFor, useAuth } from './context/AuthContext'
import { Spinner } from './components/ui'
import LoginPage from './pages/LoginPage'
import RegisterPage from './pages/RegisterPage'

// Each portal is its own bundle, so a role only downloads its own screens.
const PatientPortal = lazy(() => import('./patient'))
const DoctorPortal = lazy(() => import('./doctor'))
const AdminPortal = lazy(() => import('./admin'))

function Guard({ role, children }) {
  const { user } = useAuth()
  if (!user) return <Navigate to="/login" replace />
  return user.role === role ? children : <Navigate to={homeFor(user)} replace />
}

export default function App() {
  const { user } = useAuth()
  return (
    <Suspense fallback={<Spinner />}>
      <Routes>
        <Route path="/login" element={user ? <Navigate to={homeFor(user)} replace /> : <LoginPage />} />
        <Route path="/register" element={user ? <Navigate to={homeFor(user)} replace /> : <RegisterPage />} />
        <Route path="/patient/*" element={<Guard role="PATIENT"><PatientPortal /></Guard>} />
        <Route path="/doctor/*" element={<Guard role="DOCTOR"><DoctorPortal /></Guard>} />
        <Route path="/admin/*" element={<Guard role="ADMIN"><AdminPortal /></Guard>} />
        <Route path="*" element={<Navigate to={user ? homeFor(user) : '/login'} replace />} />
      </Routes>
    </Suspense>
  )
}
