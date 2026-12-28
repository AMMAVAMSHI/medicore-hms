import { createContext, useCallback, useContext, useState } from 'react'

const ToastContext = createContext(null)

export function ToastProvider({ children }) {
  const [toast, setToast] = useState(null)

  const show = useCallback((message, type) => {
    const id = Date.now()
    setToast({ id, message, type })
    setTimeout(() => setToast((t) => (t?.id === id ? null : t)), 4500)
  }, [])

  /** Run an API action and report the outcome. Returns true on success. */
  const run = useCallback(async (action, success) => {
    try {
      await action()
      if (success) show(success, 'ok')
      return true
    } catch (e) {
      show(e.message, 'error')
      return false
    }
  }, [show])

  return (
    <ToastContext.Provider value={run}>
      {children}
      {/* popover puts the message above open dialogs */}
      {toast && (
        <div className={`toast ${toast.type}`} role="status" popover="manual" ref={(el) => el?.showPopover?.()} key={toast.id}>
          {toast.message}
        </div>
      )}
    </ToastContext.Provider>
  )
}

export const useAction = () => useContext(ToastContext)
