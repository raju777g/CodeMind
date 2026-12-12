import { useState } from 'react'

function App() {

  const [health, setHealth] = useState(null)
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState('')

  const checkHealth = async () => {

    setLoading(true)
    setError('')
    setHealth(null)

    try {

      const response = await fetch('/api/health')

      if (!response.ok) {
        throw new Error('System health check failed')
      }

      const data = await response.json()

      setHealth(data)

    } catch (err) {

      setError(err.message)

    } finally {

      setLoading(false)
    }
  }

  return (
    <main className="container">

      <header className="header">
        <div className="logo">CM</div>

        <div>
          <h1>CodeMind</h1>
          <p>AI-Powered Repository Intelligence</p>
        </div>
      </header>

      <section className="dashboard">

        <h2>System Overview</h2>

        <p className="subtitle">
          Development environment status
        </p>

        <div className="status-grid">

          <StatusCard
            name="Spring Boot"
            value={health?.backend}
          />

          <StatusCard
            name="PostgreSQL"
            value={health?.database}
          />

          <StatusCard
            name="pgvector"
            value={health?.pgvector}
          />

          <StatusCard
            name="Vector Test Distance"
            value={health?.vectorTestDistance}
          />

        </div>

        {health && (
          <div className="success">
            System Status: {health.status}
            <br />
            pgvector Version: {health.pgvectorVersion}
          </div>
        )}

        {error && (
          <div className="error">
            {error}
          </div>
        )}

        <button
          onClick={checkHealth}
          disabled={loading}
        >
          {loading ? 'Checking...' : 'Check System Health'}
        </button>

      </section>

      <footer>
        CodeMind — Development Environment
      </footer>

    </main>
  )
}


function StatusCard({ name, value }) {

  return (
    <div className="status-card">

      <p>{name}</p>

      <h3 className={value != null ? 'online' : 'pending'}>
        {value ?? 'NOT CHECKED'}
      </h3>

    </div>
  )
}

export default App