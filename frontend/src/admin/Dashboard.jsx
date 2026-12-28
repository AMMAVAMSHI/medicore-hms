import { useState } from 'react'
import { AlertTriangle, CheckCircle2, IndianRupee, Plane, Stethoscope, Users } from 'lucide-react'
import { useApi } from '../utils/useApi'
import { Card, Loader, PageHeader, Stat } from '../components/ui'
import { fmtDate, isoDate, money } from '../utils/format'

function Bars({ rows }) {
  const max = Math.max(1, ...rows.map((r) => r.visits))
  return (
    <ul className="bars">
      {rows.map((r) => (
        <li key={r.name}>
          <span>{r.name}{r.department && <small>{r.department}</small>}</span>
          <div><i style={{ width: `${(r.visits / max) * 100}%` }} /></div>
          <strong>{r.visits}</strong>
        </li>
      ))}
    </ul>
  )
}

function Trend({ days }) {
  const max = Math.max(1, ...days.map((d) => d.visits))
  return (
    <>
      <div className="trend" role="img" aria-label={`Daily visits, peak ${max}`}>
        {days.map((d) => (
          <i key={d.date} style={{ height: `${(d.visits / max) * 100}%` }} title={`${fmtDate(d.date)}: ${d.visits} visit(s)`} />
        ))}
      </div>
      <div className="trend-axis"><span>{fmtDate(days[0]?.date)}</span><span>{fmtDate(days.at(-1)?.date)}</span></div>
    </>
  )
}

export default function Dashboard() {
  const [range, setRange] = useState({ from: isoDate(-29), to: isoDate() })
  const query = useApi(`/admin/dashboard?from=${range.from}&to=${range.to}`)
  const pick = (key) => (e) => e.target.value && setRange({ ...range, [key]: e.target.value })

  return (
    <>
      <PageHeader title="Hospital dashboard" subtitle="A visit is a completed appointment.">
        <input type="date" aria-label="From" value={range.from} max={range.to} onChange={pick('from')} />
        <input type="date" aria-label="To" value={range.to} min={range.from} onChange={pick('to')} />
      </PageHeader>
      <Loader query={query}>
        {({ totals, byDepartment, byDoctor, daily }) => (
          <>
            <div className="stats">
              <Stat label="Visits" value={totals.completed} icon={CheckCircle2} />
              <Stat label="Revenue collected" value={money(totals.revenue)} icon={IndianRupee} />
              <Stat label="Patients" value={totals.patients} icon={Users} />
              <Stat label="Active doctors" value={totals.doctors} icon={Stethoscope} />
              <Stat label="Pending leave" value={totals.pendingLeaves} icon={Plane} />
              <Stat label="Need rescheduling" value={totals.needsReschedule} icon={AlertTriangle} />
            </div>
            <Card title="Visits per day"><Trend days={daily} /></Card>
            <div className="two-col">
              <Card title="Visits by department"><Bars rows={byDepartment} /></Card>
              <Card title="Visits by doctor"><Bars rows={byDoctor} /></Card>
            </div>
          </>
        )}
      </Loader>
    </>
  )
}
