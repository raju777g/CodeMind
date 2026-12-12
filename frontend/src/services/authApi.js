async function request(url, options = {}) {

    const response = await fetch(url, {
        ...options,
        cache: 'no-store'
    })

    if (!response.ok) {

        let message

        switch (response.status) {

            case 400:
                message = 'Please check your input.'
                break

            case 401:
                message = 'Invalid credentials or expired session.'
                break

            case 403:
                message = 'Access denied.'
                break

            case 409:
                message = 'Email is already registered.'
                break

            default:
                message = 'Something went wrong. Please try again.'
        }

        const error = new Error(message)

        error.status = response.status

        throw error
    }

    return response.json()
}


export function registerUser(data) {

    return request('/api/auth/register', {

        method: 'POST',

        headers: {
            'Content-Type': 'application/json'
        },

        body: JSON.stringify(data)
    })
}


export function loginUser(data) {

    return request('/api/auth/login', {

        method: 'POST',

        headers: {
            'Content-Type': 'application/json'
        },

        body: JSON.stringify(data)
    })
}


export function getCurrentUser(token) {

    return request('/api/users/me', {

        method: 'GET',

        headers: {
            Authorization: `Bearer ${token}`
        }
    })
}