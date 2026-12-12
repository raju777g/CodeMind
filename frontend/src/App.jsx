import { useEffect, useState } from 'react'

import {
    registerUser,
    loginUser,
    getCurrentUser
} from './services/authApi'

import HealthDashboard from './HealthDashboard'

import './Auth.css'


function App() {

    const [session, setSession] = useState(null)
    const [notice, setNotice] = useState('')


    // Automatically clear the expired session
    useEffect(() => {

        if (!session) return

        const remainingTime =
            Date.parse(session.expiresAt) - Date.now()

        const timer = setTimeout(() => {

            setSession(null)

            setNotice(
                'Your session has expired. Please sign in again.'
            )

        }, Math.max(0, remainingTime))

        return () => clearTimeout(timer)

    }, [session])


    const handleLogin = (data) => {

        setNotice('')
        setSession(data)
    }


    const handleLogout = () => {

        setSession(null)
        setNotice('You have been signed out.')
    }


    if (!session) {

        return (
            <AuthPage
                onLogin={handleLogin}
                notice={notice}
            />
        )
    }


    return (
        <div className="cm-workspace">

            <nav className="cm-navbar">

                <div className="cm-brand">
                    <div className="cm-logo">CM</div>
                    <strong>CodeMind</strong>
                </div>

                <div className="cm-nav-actions">

                    <span className="cm-role">
                        {session.profile.role}
                    </span>

                    <button
                        className="cm-logout"
                        onClick={handleLogout}
                    >
                        Sign out
                    </button>

                </div>

            </nav>

            <section className="cm-welcome">

                <span className="cm-eyebrow">
                    YOUR WORKSPACE
                </span>

                <h1>
                    Welcome, {session.profile.fullName}
                </h1>

                <p>
                    {session.profile.email}
                </p>

                <span className="cm-connected">
                    ● Authenticated successfully
                </span>

            </section>

            <HealthDashboard />

        </div>
    )
}


function AuthPage({ onLogin, notice }) {

    const [mode, setMode] = useState('login')

    const [fullName, setFullName] = useState('')
    const [email, setEmail] = useState('')
    const [password, setPassword] = useState('')

    const [loading, setLoading] = useState(false)

    const [error, setError] = useState('')
    const [success, setSuccess] = useState(notice || '')

    const [showPassword, setShowPassword] = useState(false)

    const isRegister = mode === 'register'


    const switchMode = (nextMode) => {

        setMode(nextMode)
        setPassword('')
        setShowPassword(false)
        setError('')
        setSuccess('')
    }


    const handleSubmit = async (event) => {

        event.preventDefault()

        setLoading(true)
        setError('')
        setSuccess('')

        try {

            if (isRegister) {

                await registerUser({
                    fullName: fullName.trim(),
                    email: email.trim(),
                    password
                })

                switchMode('login')

                setFullName('')

                setSuccess(
                    'Account created successfully. Please sign in.'
                )

            } else {

                const loginResponse = await loginUser({
                    email: email.trim(),
                    password
                })

                const expiresAt = Date.parse(loginResponse.expiresAt)

                if (
                    !loginResponse.accessToken ||
                    !Number.isFinite(expiresAt) ||
                    expiresAt <= Date.now()
                ) {

                    throw new Error(
                        'The server returned an invalid session.'
                    )
                }

                const profile = await getCurrentUser(
                    loginResponse.accessToken
                )

                onLogin({
                    accessToken: loginResponse.accessToken,
                    expiresAt: loginResponse.expiresAt,
                    profile
                })
            }

        } catch (err) {

            setError(
                err.message || 'Authentication failed.'
            )

        } finally {

            setPassword('')
            setLoading(false)
        }
    }


    return (
        <main className="cm-auth">

            <section className="cm-auth-banner">

                <div className="cm-brand">
                    <div className="cm-logo">CM</div>
                    <strong>CodeMind</strong>
                </div>

                <div className="cm-banner-content">

                    <span className="cm-eyebrow">
                        REPOSITORY INTELLIGENCE
                    </span>

                    <h1>
                        Your codebase.
                        <br />
                        <span>Understood.</span>
                    </h1>

                    <p>
                        Explore repositories, understand complex
                        architecture and discover insights using AI.
                    </p>

                    <ul className="cm-features">
                        <li>✓ GitHub repository intelligence</li>
                        <li>✓ Context-aware AI assistant</li>
                        <li>✓ Dependency and architecture analysis</li>
                    </ul>

                </div>

                <small>
                    CodeMind — Developer Intelligence Platform
                </small>

            </section>


            <section className="cm-auth-panel">

                <div className="cm-auth-form">

                    <span className="cm-eyebrow">
                        GET STARTED
                    </span>

                    <h2>
                        {isRegister
                            ? 'Create your account'
                            : 'Welcome back'}
                    </h2>

                    <p className="cm-description">
                        {isRegister
                            ? 'Start exploring your codebase.'
                            : 'Sign in to your CodeMind workspace.'}
                    </p>


                    <div className="cm-tabs">

                        <button
                            type="button"
                            className={!isRegister ? 'active' : ''}
                            onClick={() => switchMode('login')}
                            disabled={loading}
                        >
                            Sign in
                        </button>

                        <button
                            type="button"
                            className={isRegister ? 'active' : ''}
                            onClick={() => switchMode('register')}
                            disabled={loading}
                        >
                            Register
                        </button>

                    </div>


                    <form onSubmit={handleSubmit}>

                        {isRegister && (
                            <div className="cm-field">

                                <label htmlFor="fullName">
                                    Full name
                                </label>

                                <input
                                    id="fullName"
                                    value={fullName}
                                    onChange={e => setFullName(e.target.value)}
                                    placeholder="Enter your name"
                                    autoComplete="name"
                                    maxLength={100}
                                    required
                                />

                            </div>
                        )}


                        <div className="cm-field">

                            <label htmlFor="email">
                                Email address
                            </label>

                            <input
                                id="email"
                                type="email"
                                value={email}
                                onChange={e => setEmail(e.target.value)}
                                placeholder="you@example.com"
                                autoComplete="email"
                                maxLength={254}
                                required
                            />

                        </div>


                        <div className="cm-field">

                            <label htmlFor="password">
                                Password
                            </label>

                            <div className="cm-password">

                                <input
                                    id="password"
                                    type={showPassword ? 'text' : 'password'}
                                    value={password}
                                    onChange={e => setPassword(e.target.value)}
                                    placeholder="Enter your password"
                                    autoComplete={
                                        isRegister
                                            ? 'new-password'
                                            : 'current-password'
                                    }
                                    minLength={isRegister ? 15 : undefined}
                                    maxLength={128}
                                    required
                                />

                                <button
                                    type="button"
                                    className="cm-password-toggle"
                                    onClick={() => setShowPassword(!showPassword)}
                                >
                                    {showPassword ? 'Hide' : 'Show'}
                                </button>

                            </div>

                            {isRegister && (
                                <small className="cm-hint">
                                    Use at least 15 characters.
                                </small>
                            )}

                        </div>


                        {error && (
                            <div className="cm-error" role="alert">
                                {error}
                            </div>
                        )}

                        {success && (
                            <div className="cm-success" role="status">
                                {success}
                            </div>
                        )}


                        <button
                            type="submit"
                            className="cm-submit"
                            disabled={loading}
                        >
                            {loading
                                ? 'Please wait...'
                                : isRegister
                                    ? 'Create account'
                                    : 'Sign in →'}
                        </button>

                    </form>


                    <p className="cm-footer-text">
                        Protected by JWT-based authentication
                    </p>

                </div>

            </section>

        </main>
    )
}

export default App