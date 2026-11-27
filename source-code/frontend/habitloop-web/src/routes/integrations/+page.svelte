<script lang="ts">
	import { onMount } from 'svelte';
	import { apiFetch } from '../../lib/auth';
	import type { Integration } from '../../lib/types/integration';

	let integrations = $state<Integration[]>([]);
	let loading = $state(true);
	let submitting = $state(false);
	let disconnectingId = $state<string | null>(null);

	let externalAccountId = $state('');
	let errorMessage = $state('');
	let successMessage = $state('');

	onMount(() => {
		loadIntegrations();
	});

	const fitbitIntegration = $derived(integrations.find((item) => item.provider === 'FITBIT'));

	const isConnected = $derived(fitbitIntegration?.status === 'CONNECTED');

	async function loadIntegrations() {
		loading = true;
		errorMessage = '';

		try {
			const response = await apiFetch('/api/integrations');

			if (!response.ok) {
				throw new Error('Unable to load integrations.');
			}

			const result = await response.json();
			integrations = Array.isArray(result) ? result : [];
		} catch (error) {
			errorMessage = error instanceof Error ? error.message : 'Something went wrong.';
		} finally {
			loading = false;
		}
	}

	async function connectFitbit(event: SubmitEvent) {
		event.preventDefault();

		submitting = true;
		errorMessage = '';
		successMessage = '';

		if (!externalAccountId.trim()) {
			errorMessage = 'Please enter your Fitbit Account ID.';
			submitting = false;
			return;
		}

		try {
			const response = await apiFetch('/api/integrations/connect', {
				method: 'POST',
				headers: {
					'Content-Type': 'application/json'
				},
				body: JSON.stringify({
					provider: 'FITBIT',
					externalAccountId: externalAccountId.trim()
				})
			});

			if (!response.ok) {
				const result = await response.json().catch(() => null);
				throw new Error(result?.message ?? 'Unable to connect Fitbit.');
			}

			successMessage = 'Fitbit integration connected successfully.';
			externalAccountId = '';

			await loadIntegrations();
		} catch (error) {
			errorMessage = error instanceof Error ? error.message : 'Something went wrong.';
		} finally {
			submitting = false;
		}
	}

	async function disconnectIntegration(integrationId: string) {
		const confirmed = window.confirm('Are you sure you want to disconnect Fitbit?');

		if (!confirmed) return;

		disconnectingId = integrationId;
		errorMessage = '';
		successMessage = '';

		try {
			const response = await apiFetch(`/api/integrations/${integrationId}`, {
				method: 'DELETE'
			});

			if (!response.ok) {
				const result = await response.json().catch(() => null);
				throw new Error(result?.message ?? 'Unable to disconnect integration.');
			}

			successMessage = 'Fitbit integration disconnected successfully.';
			await loadIntegrations();
		} catch (error) {
			errorMessage = error instanceof Error ? error.message : 'Something went wrong.';
		} finally {
			disconnectingId = null;
		}
	}

	function formatDate(date: string): string {
		if (!date) return '-';
		return new Date(date).toLocaleString();
	}
</script>

<svelte:head>
	<title>Integrations | HabitLoop</title>
</svelte:head>

<div class="page-container">
	<div class="page-header">
		<div>
			<h1>Integrations</h1>
			<p>Connect external platforms to synchronize your activities.</p>
		</div>

		<button class="refresh-button" onclick={loadIntegrations} disabled={loading}> Refresh </button>
	</div>

	{#if successMessage}
		<div class="success-message">{successMessage}</div>
	{/if}

	{#if errorMessage}
		<div class="error-message">{errorMessage}</div>
	{/if}

	<section class="integrations-section">
		<h2>Available Integrations</h2>

		<article class="integration-card">
			<div class="integration-info">
				<div class="provider-icon">F</div>

				<div>
					<h3>Fitbit</h3>
					<p>Connect your Fitbit account to receive external activity events.</p>
				</div>
			</div>

			{#if loading}
				<span class="loading-label">Checking connection...</span>
			{:else if isConnected}
				<span class="status-badge connected">Connected</span>
			{:else}
				<span class="status-badge disconnected">Not Connected</span>
			{/if}

			{#if fitbitIntegration?.externalAccountId}
				<div class="account-info">
					Account ID: {fitbitIntegration.externalAccountId}
				</div>
			{/if}

			{#if !loading && !isConnected}
				<form class="connect-form" onsubmit={connectFitbit}>
					<div class="form-group">
						<label for="externalAccountId"> Fitbit Account ID </label>
						<input
							id="externalAccountId"
							bind:value={externalAccountId}
							placeholder="Enter external account ID"
							maxlength="255"
							required
						/>
					</div>

					<button type="submit" class="primary-button" disabled={submitting}>
						{submitting ? 'Connecting...' : 'Connect Fitbit'}
					</button>
				</form>
			{:else if isConnected && fitbitIntegration}
				<div class="connected-details">
					<div>
						<span class="detail-label">Connected On</span>
						<strong>{formatDate(fitbitIntegration.createdAt)}</strong>
					</div>

					<button
						class="disconnect-button"
						onclick={() => disconnectIntegration(fitbitIntegration.integrationId)}
						disabled={disconnectingId === fitbitIntegration.integrationId}
					>
						{disconnectingId === fitbitIntegration.integrationId
							? 'Disconnecting...'
							: 'Disconnect'}
					</button>
				</div>
			{/if}
		</article>
	</section>

	<section class="integration-history">
		<h2>Your Integrations</h2>

		{#if loading}
			<p class="empty-message">Loading integrations...</p>
		{:else if integrations.length === 0}
			<div class="empty-state">
				<h3>No integrations found</h3>
				<p>Connect Fitbit to start receiving external activity events.</p>
			</div>
		{:else}
			<div class="integration-list">
				{#each integrations as integration (integration.integrationId)}
					<div class="integration-row">
						<div>
							<strong>{integration.provider}</strong>
							<span>
								Updated {formatDate(integration.updatedAt)}
							</span>
						</div>

						<span
							class:active={integration.status === 'CONNECTED'}
							class:inactive={integration.status !== 'CONNECTED'}
							class="list-status"
						>
							{integration.status}
						</span>
					</div>
				{/each}
			</div>
		{/if}
	</section>

	<section class="information-card">
		<h2>How Integration Works</h2>

		<p>
			When an external provider sends an activity event, HabitLoop processes it through the
			Integration Service.
		</p>

		<div class="flow-steps">
			<div>Fitbit Webhook</div>
			<span>→</span>
			<div>Integration Service</div>
			<span>→</span>
			<div>Activity Service</div>
			<span>→</span>
			<div>Analytics Service</div>
		</div>

		<p class="information-note">
			Webhook authentication is handled securely by the backend. The webhook secret is never exposed
			to the browser.
		</p>
	</section>
</div>

<style>
	.page-container {
		max-width: 1100px;
		margin: 0 auto;
	}

	.page-header {
		display: flex;
		justify-content: space-between;
		align-items: center;
		gap: 16px;
		margin-bottom: 28px;
	}

	h1 {
		margin: 0 0 6px;
		color: #202938;
		font-size: 26px;
	}

	h2 {
		margin: 0 0 18px;
		color: #202938;
		font-size: 18px;
	}

	.page-header p {
		margin: 0;
		color: #7b8494;
		font-size: 14px;
	}

	.refresh-button {
		padding: 10px 16px;
		border: 1px solid #dce1e9;
		border-radius: 7px;
		background: white;
		color: #394456;
		font-weight: 600;
		cursor: pointer;
	}

	.integrations-section,
	.integration-history,
	.information-card {
		margin-bottom: 28px;
	}

	.integration-card,
	.integration-history,
	.information-card,
	.empty-state {
		padding: 22px;
		border: 1px solid #e7eaf0;
		border-radius: 10px;
		background: white;
	}

	.integration-card {
		display: flex;
		flex-direction: column;
		gap: 18px;
	}

	.integration-info {
		display: flex;
		align-items: center;
		gap: 14px;
	}

	.provider-icon {
		display: flex;
		align-items: center;
		justify-content: center;
		width: 46px;
		height: 46px;
		border-radius: 10px;
		background: #fff1e8;
		color: #e66b32;
		font-size: 23px;
		font-weight: 700;
	}

	.integration-info h3 {
		margin: 0 0 5px;
		color: #202938;
		font-size: 16px;
	}

	.integration-info p {
		margin: 0;
		color: #7b8494;
		font-size: 13px;
	}

	.status-badge,
	.list-status {
		width: fit-content;
		padding: 5px 10px;
		border-radius: 20px;
		font-size: 11px;
		font-weight: 600;
	}

	.connected,
	.active {
		background: #eaf8ef;
		color: #237442;
	}

	.disconnected,
	.inactive {
		background: #f1f3f6;
		color: #707987;
	}

	.connect-form {
		display: flex;
		align-items: flex-end;
		gap: 14px;
	}

	.form-group {
		display: flex;
		flex: 1;
		flex-direction: column;
		gap: 7px;
	}

	label {
		color: #394456;
		font-size: 13px;
		font-weight: 600;
	}

	input {
		box-sizing: border-box;
		width: 100%;
		padding: 11px 12px;
		border: 1px solid #dce1e9;
		border-radius: 6px;
		font-size: 14px;
	}

	input:focus {
		outline: none;
		border-color: #315bea;
	}

	.primary-button {
		padding: 11px 17px;
		border: none;
		border-radius: 7px;
		background: #315bea;
		color: white;
		font-size: 13px;
		font-weight: 600;
		cursor: pointer;
	}

	.disconnect-button {
		padding: 9px 14px;
		border: 1px solid #f0c8c8;
		border-radius: 7px;
		background: white;
		color: #b42318;
		font-size: 12px;
		font-weight: 600;
		cursor: pointer;
	}

	button:disabled {
		opacity: 0.6;
		cursor: not-allowed;
	}

	.account-info {
		color: #7b8494;
		font-size: 12px;
	}

	.connected-details {
		display: flex;
		justify-content: space-between;
		align-items: center;
		gap: 15px;
	}

	.connected-details div {
		display: flex;
		flex-direction: column;
		gap: 5px;
	}

	.detail-label {
		color: #8a93a2;
		font-size: 12px;
	}

	.connected-details strong {
		color: #394456;
		font-size: 13px;
	}

	.integration-history {
		margin-top: 28px;
	}

	.integration-row {
		display: flex;
		justify-content: space-between;
		align-items: center;
		gap: 15px;
		padding: 15px 0;
		border-bottom: 1px solid #edf0f4;
	}

	.integration-row:last-child {
		border-bottom: none;
	}

	.integration-row > div {
		display: flex;
		flex-direction: column;
		gap: 5px;
	}

	.integration-row strong {
		color: #394456;
		font-size: 14px;
	}

	.integration-row > div span {
		color: #8a93a2;
		font-size: 12px;
	}

	.empty-state {
		text-align: center;
	}

	.empty-state p,
	.empty-message,
	.loading-label {
		color: #7b8494;
		font-size: 13px;
	}

	.information-card p {
		color: #7b8494;
		font-size: 13px;
		line-height: 1.6;
	}

	.flow-steps {
		display: flex;
		align-items: center;
		justify-content: space-between;
		gap: 10px;
		margin: 22px 0;
	}

	.flow-steps div {
		padding: 12px;
		border-radius: 7px;
		background: #f4f6fb;
		color: #394456;
		font-size: 12px;
		font-weight: 600;
		text-align: center;
	}

	.flow-steps span {
		color: #315bea;
		font-weight: 700;
	}

	.information-note {
		margin-bottom: 0;
		font-size: 12px !important;
	}

	.success-message,
	.error-message {
		margin-bottom: 18px;
		padding: 12px 15px;
		border-radius: 7px;
		font-size: 13px;
	}

	.success-message {
		background: #eaf8ef;
		color: #237442;
	}

	.error-message {
		background: #fff0f0;
		color: #b42318;
	}

	@media (max-width: 650px) {
		.connect-form {
			align-items: stretch;
			flex-direction: column;
		}

		.flow-steps {
			align-items: stretch;
			flex-direction: column;
		}

		.flow-steps span {
			text-align: center;
			transform: rotate(90deg);
		}

		.connected-details {
			align-items: flex-start;
			flex-direction: column;
		}
	}
</style>
