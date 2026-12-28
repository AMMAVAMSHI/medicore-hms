import { useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { useApi } from '../utils/useApi'
import { Avatar, Loader, PageHeader, Tabs } from '../components/ui'
import { money } from '../utils/format'
import BookingModal from './BookingModal'

export default function FindDoctors() {
  const [tab, setTab] = useState('Doctors')
  const [department, setDepartment] = useState('')
  const [search, setSearch] = useState('')
  const [booking, setBooking] = useState(null) // { doctor?, treatment? }
  const navigate = useNavigate()

  const departments = useApi('/departments')
  const doctors = useApi('/doctors')
  const treatments = useApi('/treatments')

  const matches = (departmentId, text) =>
    (!department || departmentId === Number(department)) && text.toLowerCase().includes(search.toLowerCase())

  return (
    <>
      <PageHeader title="Find care" subtitle="Browse doctors and treatments, then pick a time." />
      <div className="toolbar">
        <Tabs options={['Doctors', 'Treatments']} value={tab} onChange={setTab} />
        <input type="search" placeholder={`Search ${tab.toLowerCase()}…`} aria-label="Search"
          value={search} onChange={(e) => setSearch(e.target.value)} />
        <select value={department} onChange={(e) => setDepartment(e.target.value)} aria-label="Department">
          <option value="">All departments</option>
          {departments.data?.map((d) => <option key={d.id} value={d.id}>{d.name}</option>)}
        </select>
      </div>

      {tab === 'Doctors' ? (
        <Loader query={doctors} empty="No doctors available.">
          {(list) => (
            <div className="grid">
              {list.filter((d) => matches(d.departmentId, `${d.name} ${d.specialization}`)).map((d) => (
                <article className="card tile" key={d.id}>
                  <div className="row">
                    <Avatar name={d.name} />
                    <div><h3>{d.name}</h3><p className="muted">{d.specialization}</p></div>
                  </div>
                  <p>{d.bio}</p>
                  <div className="meta"><span className="chip">{d.department}</span><span className="chip">{d.experienceYears} yrs</span></div>
                  <div className="tile-foot">
                    <strong>{money(d.fee)}</strong>
                    <button type="button" className="btn primary" onClick={() => setBooking({ doctor: d })}>Book</button>
                  </div>
                </article>
              ))}
            </div>
          )}
        </Loader>
      ) : (
        <Loader query={treatments} empty="No treatments listed.">
          {(list) => (
            <div className="grid">
              {list.filter((t) => matches(t.departmentId, `${t.name} ${t.description}`)).map((t) => (
                <article className="card tile" key={t.id}>
                  <h3>{t.name}</h3>
                  <p>{t.description}</p>
                  <div className="meta"><span className="chip">{t.department}</span></div>
                  <div className="tile-foot">
                    <strong>{money(t.price)}</strong>
                    <button type="button" className="btn primary" onClick={() => setBooking({ treatment: t })}>Book</button>
                  </div>
                </article>
              ))}
            </div>
          )}
        </Loader>
      )}

      {booking && (
        <BookingModal {...booking} doctors={doctors.data ?? []} treatments={treatments.data ?? []}
          onClose={() => setBooking(null)} onBooked={() => navigate('/patient/appointments')} />
      )}
    </>
  )
}
