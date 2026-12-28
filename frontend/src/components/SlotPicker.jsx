import { useApi } from '../utils/useApi'
import { fmtTime, isoDate } from '../utils/format'
import { Field, Loader } from './ui'

/** Date input plus the doctor's free slots for that date. */
export default function SlotPicker({ doctorId, date, time, onChange }) {
  const slots = useApi(date ? `/doctors/${doctorId}/slots?date=${date}` : null)
  return (
    <>
      <Field label="Date">
        <input type="date" value={date} min={isoDate()} max={isoDate(90)} required
          onChange={(e) => onChange({ date: e.target.value, time: '' })} />
      </Field>
      <Loader query={slots}>
        {(list) => list.length === 0
          ? <p className="muted">No free slots on this day. Try another date.</p>
          : (
            <div className="slots">
              {list.map((s) => (
                <button type="button" key={s} className={s === time ? 'active' : ''}
                  onClick={() => onChange({ date, time: s })}>{fmtTime(s)}</button>
              ))}
            </div>
          )}
      </Loader>
    </>
  )
}
