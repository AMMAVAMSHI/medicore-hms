import { useState } from 'react'
import { api } from '../services/api'
import { useApi } from '../utils/useApi'
import { useAction } from '../context/ToastContext'
import { Card, Loader, PageHeader } from '../components/ui'

const DAYS = ['MONDAY', 'TUESDAY', 'WEDNESDAY', 'THURSDAY', 'FRIDAY', 'SATURDAY', 'SUNDAY']

export default function Schedule() {
  const query = useApi('/doctor/hours')
  return (
    <>
      <PageHeader title="Working hours" subtitle="Patients can book 30-minute slots inside these hours." />
      <Card>
        <Loader query={query}>{(hours) => <HoursForm hours={hours} />}</Loader>
      </Card>
    </>
  )
}

function HoursForm({ hours }) {
  const run = useAction()
  const [week, setWeek] = useState(() => DAYS.map((day) => {
    const found = hours.find((h) => h.day === day)
    return { day, on: Boolean(found), start: found?.start.slice(0, 5) ?? '09:00', end: found?.end.slice(0, 5) ?? '17:00' }
  }))
  const edit = (day, patch) => setWeek(week.map((w) => (w.day === day ? { ...w, ...patch } : w)))

  const save = (e) => {
    e.preventDefault()
    const body = week.filter((w) => w.on).map(({ day, start, end }) => ({ day, start, end }))
    run(() => api.put('/doctor/hours', body), 'Working hours saved')
  }

  return (
    <form className="stack" onSubmit={save}>
      {week.map((w) => (
        <div className="hours-row" key={w.day}>
          <label className="check">
            <input type="checkbox" checked={w.on} onChange={(e) => edit(w.day, { on: e.target.checked })} />
            {w.day[0] + w.day.slice(1).toLowerCase()}
          </label>
          {w.on ? (
            <>
              <input type="time" step={1800} required value={w.start} aria-label={`${w.day} start`}
                onChange={(e) => edit(w.day, { start: e.target.value })} />
              <span>to</span>
              <input type="time" step={1800} required value={w.end} aria-label={`${w.day} end`}
                onChange={(e) => edit(w.day, { end: e.target.value })} />
            </>
          ) : <span className="muted">Not working</span>}
        </div>
      ))}
      <button className="btn primary start">Save hours</button>
    </form>
  )
}
