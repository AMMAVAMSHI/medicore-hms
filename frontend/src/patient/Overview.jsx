import { Link } from 'react-router-dom'
import { CalendarDays, CreditCard, FileText } from 'lucide-react'
import { useAuth } from '../context/AuthContext'
import { useApi } from '../utils/useApi'
import { Avatar, Card, Empty, Loader, PageHeader, Stat } from '../components/ui'
import { fmtDate, fmtTime, isUpcoming, money } from '../utils/format'

export default function Overview() {
  const { user } = useAuth()
  const appointments = useApi('/patient/appointments')
  const prescriptions = useApi('/patient/prescriptions')
  const payments = useApi('/patient/payments')

  const upcoming = (appointments.data ?? []).filter(isUpcoming).reverse()
  const due = (payments.data ?? []).filter((p) => p.status === 'PENDING').reduce((sum, p) => sum + p.amount, 0)

  return (
    <>
      <PageHeader title={`Hello, ${user.name.split(' ')[0]}`} subtitle="Here is what is coming up for you.">
        <Link className="btn primary" to="/patient/doctors">Book appointment</Link>
      </PageHeader>
      <div className="stats">
        <Stat label="Upcoming visits" value={upcoming.length} icon={CalendarDays} />
        <Stat label="Prescriptions" value={prescriptions.data?.length ?? '—'} icon={FileText} />
        <Stat label="Amount due" value={money(due)} icon={CreditCard} />
      </div>
      <Card title="Next appointments">
        <Loader query={appointments}>
          {() => upcoming.length === 0 ? <Empty text="Nothing booked yet." /> : (
            <ul className="list">
              {upcoming.slice(0, 4).map((a) => (
                <li key={a.id}>
                  <Avatar name={a.doctorName} />
                  <div><strong>{a.doctorName}</strong><span>{a.department} · {a.treatment}</span></div>
                  <time>{fmtDate(a.date)}<br />{fmtTime(a.time)}</time>
                </li>
              ))}
            </ul>
          )}
        </Loader>
      </Card>
    </>
  )
}
