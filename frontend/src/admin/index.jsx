import { BarChart3, CalendarDays, Plane, Stethoscope } from 'lucide-react'
import AppShell from '../components/AppShell'
import Dashboard from './Dashboard'
import Doctors from './Doctors'
import LeaveApprovals from './LeaveApprovals'
import Appointments from './Appointments'

const pages = [
  { path: '', label: 'Dashboard', icon: BarChart3, element: <Dashboard /> },
  { path: 'doctors', label: 'Doctors', icon: Stethoscope, element: <Doctors /> },
  { path: 'leave', label: 'Leave approvals', icon: Plane, element: <LeaveApprovals /> },
  { path: 'appointments', label: 'Appointments', icon: CalendarDays, element: <Appointments /> },
]

export default function AdminPortal() {
  return <AppShell portal="Super admin" pages={pages} />
}
