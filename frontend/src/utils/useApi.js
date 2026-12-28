import { useCallback, useEffect, useState } from 'react'
import { api } from '../services/api'

/** GET a resource and expose { data, error, loading, reload }. Pass null to skip. */
export function useApi(path) {
  const [state, setState] = useState({ path: null, data: null, error: null })
  const [version, setVersion] = useState(0)

  useEffect(() => {
    if (!path) return
    let stale = false
    api.get(path)
      .then((data) => !stale && setState({ path, data, error: null }))
      .catch((e) => !stale && setState({ path, data: null, error: e.message }))
    return () => { stale = true }
  }, [path, version])

  const reload = useCallback(() => setVersion((v) => v + 1), [])
  // Never show one path's data while another is loading.
  const current = state.path === path
  return {
    data: current ? state.data : null,
    error: current ? state.error : null,
    loading: Boolean(path) && !current,
    reload,
  }
}
