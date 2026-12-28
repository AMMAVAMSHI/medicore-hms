import { useState } from 'react'
import { useApi } from '../utils/useApi'
import { Card, Empty, Loader, PageHeader, Tabs } from '../components/ui'
import { isUpcoming } from '../utils/format'
import AppointmentTable from './AppointmentTable'

export default function PastAppointments() {
  const query = useApi('/doctor/appointments')
  const [tab, setTab] = useState('Past')
  const [search, setSearch] = useState('')

  return (
    <>
      <PageHeader title="All appointments" subtitle="Search by patient name.">
        <input type="search" placeholder="Search patient…" aria-label="Search patient"
          value={search} onChange={(e) => setSearch(e.target.value)} />
        <Tabs options={['Past', 'Upcoming']} value={tab} onChange={setTab} />
      </PageHeader>
      <Card>
        <Loader query={query}>
          {(all) => {
            const list = all.filter((a) => isUpcoming(a) === (tab === 'Upcoming')
              && a.patientName.toLowerCase().includes(search.toLowerCase()))
            return list.length
              ? <AppointmentTable list={list} onChange={query.reload} />
              : <Empty text="Nothing to show." />
          }}
        </Loader>
      </Card>
    </>
  )
}
