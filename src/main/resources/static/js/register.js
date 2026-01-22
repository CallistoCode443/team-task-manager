document.getElementById('registerForm').addEventListener('submit', async (e) => {
    e.preventDefault();

    const formData = new FormData(e.target);
    const data = {
        username: formData.get('username'),
        email: formData.get('email'),
        password: formData.get('password')
    };

    try {
        const response = await fetch('/api/auth/register', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(data)
        });

        if (response.ok) {
            const result = await response.json();

            sessionStorage.setItem('accessToken', result.accessToken);

            window.location.href = '/dashboard';
        } else {
            const error = await response.json();
            alert('Register failed: ' + (error.message || 'Invalid credentials'));
        }
    } catch (error) {
        console.error('Error', error);
        alert('Something went wrong');
    }
});
