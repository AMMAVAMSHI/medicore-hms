const toDate = (iso) => new Date(`${iso}T00:00:00`)

export const fmtDate = (iso) =>
  iso ? toDate(iso).toLocaleDateString('en-IN', { day: 'numeric', month: 'short', year: 'numeric' }) : '—'

export const fmtTime = (t) => {
  if (!t) return ''
  const [h, m] = t.split(':').map(Number)
  return `${h % 12 || 12}:${String(m).padStart(2, '0')} ${h < 12 ? 'AM' : 'PM'}`
}

export const money = (n) =>
  new Intl.NumberFormat('en-IN', { style: 'currency', currency: 'INR', maximumFractionDigits: 0 }).format(n ?? 0)

/** YYYY-MM-DD for today plus an offset, in the hospital's time zone. */
export const isoDate = (offsetDays = 0) =>
  new Intl.DateTimeFormat('en-CA', { timeZone: 'Asia/Kolkata' })
    .format(new Date(Date.now() + offsetDays * 86400000))

export const initials = (name = '') =>
  name.replace(/^Dr\.\s*/, '').split(' ').map((w) => w[0]).slice(0, 2).join('').toUpperCase()

export const isUpcoming = (a) => a.status === 'BOOKED' && a.date >= isoDate()
