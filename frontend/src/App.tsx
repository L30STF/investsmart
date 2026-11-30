import { useEffect, useState } from 'react'
import { getSystemStatus } from './services/systemService'
import type { SystemStatus } from './types/system'

function App() {
  const [status, setStatus] = useState<SystemStatus | null>(null)
  const [error, setError] = useState<string | null>(null)

  useEffect(() => {
    getSystemStatus()
      .then(setStatus)
      .catch((err: unknown) => {
        setError(err instanceof Error ? err.message : 'Unknown error')
      })
  }, [])

  return (
    <main>
      <h1>InvestSmart</h1>
      {error && <p>Backend unreachable: {error}</p>}
      {!error && !status && <p>Connecting to the API...</p>}
      {status && (
        <p>
          {status.application} is {status.status} (server time:{' '}
          {status.serverTime})
        </p>
      )}
    </main>
  )
}

export default App