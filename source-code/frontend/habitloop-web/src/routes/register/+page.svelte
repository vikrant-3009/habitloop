<script lang="ts">
	import { goto } from '$app/navigation';

	let organizationName = $state('');
	let tenantSlug = $state('');
	let fullName = $state('');
	let email = $state('');
	let password = $state('');

	let loading = $state(false);
	let errorMessage = $state('');
	let successMessage = $state('');

	async function register(event: SubmitEvent) {
		event.preventDefault();

		loading = true;
		errorMessage = '';
		successMessage = '';

		try {
			const response = await fetch('/api/auth/register', {
				method: 'POST',
				headers: {
					'Content-Type': 'application/json'
				},
				body: JSON.stringify({
					organizationName,
					tenantSlug,
					fullName,
					email,
					password
				})
			});

			const result = await response.json().catch(() => null);

			if (!response.ok) {
				errorMessage = result?.message || 'Registration failed. Please check your details.';
				return;
			}

			successMessage = 'Registration successful! Redirecting to login...';

			setTimeout(() => {
				goto('/login');
			}, 1000);
		} catch (error) {
			errorMessage = 'Unable to connect to User Service. Please check whether it is running.';
		} finally {
			loading = false;
		}
	}
</script>

<svelte:head>
	<title>Create Account | HabitLoop</title>
</svelte:head>

<div class="auth-container">
	<div class="auth-card">
		<div class="brand">
			<div class="brand-icon">H</div>
			<span>HabitLoop</span>
		</div>

		<h1>Create your account</h1>
		<p class="subtitle">Start building better habits with your community.</p>

		<form onsubmit={register}>
			<div class="form-group">
				<label for="organizationName">Organization name</label>
				<input
					id="organizationName"
					bind:value={organizationName}
					placeholder="Enter organization name"
					required
				/>
			</div>

			<div class="form-group">
				<label for="tenantSlug">Organization slug</label>
				<input id="tenantSlug" bind:value={tenantSlug} placeholder="e.g. abc-company" required />
			</div>

			<div class="form-group">
				<label for="fullName">Full name</label>
				<input id="fullName" bind:value={fullName} placeholder="Enter your full name" required />
			</div>

			<div class="form-group">
				<label for="email">Email address</label>
				<input id="email" type="email" bind:value={email} placeholder="Enter your email" required />
			</div>

			<div class="form-group">
				<label for="password">Password</label>
				<input
					id="password"
					type="password"
					bind:value={password}
					placeholder="Create a password"
					minlength="8"
					required
				/>
			</div>

			{#if errorMessage}
				<p class="message error">{errorMessage}</p>
			{/if}

			{#if successMessage}
				<p class="message success">{successMessage}</p>
			{/if}

			<button type="submit" disabled={loading}>
				{loading ? 'Creating account...' : 'Create account'}
			</button>
		</form>

		<p class="footer">
			Already have an account?
			<a href="/login">Sign in</a>
		</p>
	</div>
</div>

<style>
	.auth-container {
		min-height: calc(100vh - 136px);
		display: flex;
		justify-content: center;
		align-items: center;
	}

	.auth-card {
		background: white;
		width: 100%;
		max-width: 440px;
		padding: 32px;
		border: 1px solid #e8ebf0;
		border-radius: 10px;
	}

	.brand {
		display: flex;
		align-items: center;
		justify-content: center;
		gap: 10px;
		font-size: 21px;
		font-weight: 700;
		margin-bottom: 28px;
	}

	.brand-icon {
		width: 34px;
		height: 34px;
		border-radius: 8px;
		background: #2563eb;
		color: white;
		display: grid;
		place-items: center;
	}

	h1 {
		font-size: 23px;
		text-align: center;
		margin: 0 0 8px;
	}

	.subtitle {
		text-align: center;
		color: #7b8494;
		font-size: 13px;
		margin-bottom: 26px;
	}

	.form-group {
		display: flex;
		flex-direction: column;
		gap: 7px;
		margin-bottom: 16px;
	}

	label {
		font-size: 13px;
		font-weight: 600;
	}

	input {
		padding: 11px 12px;
		border: 1px solid #dce1e8;
		border-radius: 6px;
		font-size: 13px;
		outline: none;
	}

	input:focus {
		border-color: #2563eb;
	}

	button {
		width: 100%;
		padding: 12px;
		background: #2563eb;
		color: white;
		border: none;
		border-radius: 6px;
		font-size: 14px;
		font-weight: 600;
		cursor: pointer;
		margin-top: 8px;
	}

	button:disabled {
		opacity: 0.6;
		cursor: not-allowed;
	}

	.message {
		font-size: 13px;
		padding: 10px;
		border-radius: 5px;
	}

	.error {
		color: #b42318;
		background: #fef3f2;
	}

	.success {
		color: #067647;
		background: #ecfdf3;
	}

	.footer {
		text-align: center;
		font-size: 13px;
		color: #7b8494;
		margin: 22px 0 0;
	}

	.footer a {
		color: #2563eb;
		text-decoration: none;
		font-weight: 600;
	}
</style>
