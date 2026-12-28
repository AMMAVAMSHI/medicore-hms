import { CalendarDays, CreditCard, FileText, LayoutDashboard, Stethoscope } from 'lucide-react'
import AppShell from '../components/AppShell'
import Overview from './Overview'
import FindDoctors from './FindDoctors'
import Appointments from './Appointments'
import Prescriptions from './Prescriptions'
import Payments from './Payments'

const pages = [
  { path: '', label: 'Overview', icon: LayoutDashboard, element: <Overview /> },
  { path: 'doctors', label: 'Find doctors', icon: Stethoscope, element: <FindDoctors /> },
  { path: 'appointments', label: 'Appointments', icon: CalendarDays, element: <Appointments /> },
  { path: 'prescriptions', label: 'Prescriptions', icon: FileText, element: <Prescriptions /> },
  { path: 'payments', label: 'Payments', icon: CreditCard, element: <Payments /> },
]

export default function PatientPortal() {
  return <AppShell portal="Patient portal" pages={pages} />
}
