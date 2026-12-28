import { CalendarDays, Clock, History, Plane } from 'lucide-react'
import AppShell from '../components/AppShell'
import Today from './Today'
import PastAppointments from './PastAppointments'
import Schedule from './Schedule'
import Leave from './Leave'

const pages = [
  { path: '', label: 'Daily schedule', icon: CalendarDays, element: <Today /> },
  { path: 'history', label: 'All appointments', icon: History, element: <PastAppointments /> },
  { path: 'hours', label: 'Working hours', icon: Clock, element: <Schedule /> },
  { path: 'leave', label: 'Leave', icon: Plane, element: <Leave /> },
]

export default function DoctorPortal() {
  return <AppShell portal="Doctor portal" pages={pages} />
}
