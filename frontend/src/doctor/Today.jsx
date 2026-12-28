import { useState } from 'react'
import { CalendarCheck, CheckCircle2, Users } from 'lucide-react'
import { useApi } from '../utils/useApi'
import { Card, Empty, Loader, PageHeader, Stat } from '../components/ui'
import { isoDate } from '../utils/format'
import AppointmentTable from './AppointmentTable'

export default function Today() {
  const [date, setDate] = useState(isoDate())
  const query = useApi(`/doctor/appointments?date=${date}`)
  const active = (query.data ?? []).filter((a) => a.status !== 'CANCELLED')

  return (
    <>
      <PageHeader title="Daily schedule" subtitle="Your patients for the selected day.">
        <input type="date" value={date} aria-label="Date" onChange={(e) => e.target.value && setDate(e.target.value)} />
      </PageHeader>
      <div className="stats">
        <Stat label="Appointments" value={active.length} icon={CalendarCheck} />
        <Stat label="Seen" value={active.filter((a) => a.status === 'COMPLETED').length} icon={CheckCircle2} />
        <Stat label="Waiting" value={active.filter((a) => a.status === 'BOOKED').length} icon={Users} />
      </div>
      <Card>
        <Loader query={query}>
          {() => active.length
            ? <AppointmentTable list={active} onChange={query.reload} />
            : <Empty text="No appointments on this day." />}
        </Loader>
      </Card>
    </>
  )
}
