<script lang="ts">
	import { onMount } from 'svelte';
	import type { Challenge, Participant } from '../../lib/types/challenge.ts';
	import { apiFetch, getCurrentUser } from '../../lib/auth.ts';

	type ChallengeParticipant = Participant & {
		fullName?: string;
	};

	let challenges = $state<Challenge[]>([]);
	let participants = $state<ChallengeParticipant[]>([]);
	let currentUserId = $state('');

	let loading = $state(true);
	let loadingParticipants = $state(false);
	let joiningChallengeId = $state<string | null>(null);
	let selectedChallengeId = $state<string | null>(null);

	let errorMessage = $state('');
	let successMessage = $state('');

	// Create challenge form state
	let showCreateForm = $state(false);
	let creating = $state(false);

	let challengeName = $state('');
	let description = $state('');
	let target = $state(30);
	let unit = $state('days');
	let visibility = $state('PUBLIC');
	let startDate = $state('');
	let endDate = $state('');

	onMount(() => {
		currentUserId = getCurrentUser()?.userId ?? '';
		void loadChallenges();
	});

	async function loadChallenges() {
		loading = true;
		errorMessage = '';

		try {
			const response = await apiFetch('/api/challenges');

			if (!response.ok) {
				throw new Error('Unable to load challenges.');
			}

			const result = await response.json();
			challenges = Array.isArray(result) ? result : [];
		} catch (error) {
			errorMessage = error instanceof Error ? error.message : 'Something went wrong.';
		} finally {
			loading = false;
		}
	}

	async function createChallenge() {
		errorMessage = '';
		successMessage = '';

		if (!challengeName.trim() || !unit.trim() || !startDate || !endDate) {
			errorMessage = 'Please fill in all required fields.';
			return;
		}

		if (!Number.isInteger(target) || target < 1) {
			errorMessage = 'Target must be a positive whole number.';
			return;
		}

		if (description.length > 1000) {
			errorMessage = 'Description cannot exceed 1000 characters.';
			return;
		}

		if (endDate < startDate) {
			errorMessage = 'End date cannot be before start date.';
			return;
		}

		creating = true;

		try {
			const response = await apiFetch('/api/challenges', {
				method: 'POST',
				headers: {
					'Content-Type': 'application/json'
				},
				body: JSON.stringify({
					name: challengeName.trim(),
					description: description.trim(),
					target,
					unit: unit.trim(),
					visibility,
					startDate,
					endDate
				})
			});

			if (!response.ok) {
				const result = await response.json().catch(() => null);
				throw new Error(result?.message ?? 'Unable to create challenge.');
			}

			resetCreateForm();
			showCreateForm = false;

			successMessage = 'Challenge created successfully.';

			await loadChallenges();
		} catch (error) {
			errorMessage = error instanceof Error ? error.message : 'Something went wrong.';
		} finally {
			creating = false;
		}
	}

	function resetCreateForm() {
		challengeName = '';
		description = '';
		target = 30;
		unit = 'days';
		visibility = 'PUBLIC';
		startDate = '';
		endDate = '';
	}

	function cancelCreateChallenge() {
		showCreateForm = false;
		resetCreateForm();
		errorMessage = '';
	}

	async function joinChallenge(challengeId: string) {
		joiningChallengeId = challengeId;
		errorMessage = '';
		successMessage = '';

		try {
			const response = await apiFetch(`/api/challenges/${challengeId}/join`, {
				method: 'POST'
			});

			if (!response.ok) {
				const result = await response.json().catch(() => null);

				if (response.status === 409) {
					throw new Error('You have already joined this challenge.');
				}

				throw new Error(result?.message ?? 'Unable to join challenge.');
			}

			successMessage = 'You have successfully joined the challenge.';

			if (selectedChallengeId === challengeId) {
				await loadParticipants(challengeId);
			}
		} catch (error) {
			errorMessage = error instanceof Error ? error.message : 'Something went wrong.';
		} finally {
			joiningChallengeId = null;
		}
	}

	async function loadParticipants(challengeId: string) {
		selectedChallengeId = challengeId;
		loadingParticipants = true;
		participants = [];
		errorMessage = '';

		try {
			const response = await apiFetch(`/api/challenges/${challengeId}/participants`);

			if (!response.ok) {
				throw new Error('Unable to load participants.');
			}

			const result = await response.json();
			participants = Array.isArray(result) ? result : [];
		} catch (error) {
			errorMessage = error instanceof Error ? error.message : 'Something went wrong.';
		} finally {
			loadingParticipants = false;
		}
	}

	function closeParticipants() {
		selectedChallengeId = null;
		participants = [];
	}

	function getParticipantName(participant: ChallengeParticipant): string {
		if (participant.userId === currentUserId) {
			return 'You';
		}

		return participant.fullName?.trim() || 'Participant';
	}

	function getParticipantInitial(participant: ChallengeParticipant): string {
		return getParticipantName(participant).charAt(0).toUpperCase();
	}

	function formatDate(date: string): string {
		if (!date) return '-';
		return new Date(date).toLocaleDateString();
	}
</script>

<svelte:head>
	<title>Challenges | HabitLoop</title>
</svelte:head>

<div class="page-container">
	<div class="page-header">
		<div>
			<h1>Challenges</h1>
			<p>Discover challenges and build better habits together.</p>
		</div>

		<div class="header-actions">
			<button
				class="create-button"
				onclick={() => {
					showCreateForm = !showCreateForm;
					errorMessage = '';
				}}
				disabled={creating}
			>
				{showCreateForm ? 'Close Form' : '+ Create New Challenge'}
			</button>

			<button class="refresh-button" onclick={loadChallenges} disabled={loading}> Refresh </button>
		</div>
	</div>

	{#if successMessage}
		<div class="success-message">{successMessage}</div>
	{/if}

	{#if errorMessage}
		<div class="error-message">{errorMessage}</div>
	{/if}

	{#if showCreateForm}
		<section class="create-form-section">
			<h2>Create New Challenge</h2>

			<form
				onsubmit={(event) => {
					event.preventDefault();
					void createChallenge();
				}}
			>
				<div class="form-grid">
					<div class="form-field full-width">
						<label for="challengeName">Challenge Name *</label>
						<input
							id="challengeName"
							type="text"
							bind:value={challengeName}
							maxlength="150"
							placeholder="Enter challenge name"
							required
						/>
					</div>

					<div class="form-field full-width">
						<label for="description">Description</label>
						<textarea
							id="description"
							bind:value={description}
							maxlength="1000"
							placeholder="Describe your challenge"
							rows="3"></textarea>
					</div>

					<div class="form-field">
						<label for="target">Target *</label>
						<input id="target" type="number" bind:value={target} min="1" step="1" required />
					</div>

					<div class="form-field">
						<label for="unit">Unit *</label>
						<input
							id="unit"
							type="text"
							bind:value={unit}
							maxlength="50"
							placeholder="e.g. days, steps, hours"
							required
						/>
					</div>

					<div class="form-field">
						<label for="visibility">Visibility *</label>
						<select id="visibility" bind:value={visibility}>
							<option value="PUBLIC">Public</option>
							<option value="PRIVATE">Private</option>
						</select>
					</div>

					<div class="form-field">
						<label for="startDate">Start Date *</label>
						<input id="startDate" type="date" bind:value={startDate} required />
					</div>

					<div class="form-field">
						<label for="endDate">End Date *</label>
						<input
							id="endDate"
							type="date"
							bind:value={endDate}
							min={startDate || undefined}
							required
						/>
					</div>
				</div>

				<div class="form-actions">
					<button type="submit" class="primary-button" disabled={creating}>
						{creating ? 'Creating...' : 'Create Challenge'}
					</button>

					<button
						type="button"
						class="secondary-button"
						onclick={cancelCreateChallenge}
						disabled={creating}
					>
						Cancel
					</button>
				</div>
			</form>
		</section>
	{/if}

	<section>
		<div class="section-header">
			<h2>Explore Challenges</h2>
			<span>{challenges.length} challenges</span>
		</div>

		{#if loading}
			<p class="empty-message">Loading challenges...</p>
		{:else if challenges.length === 0}
			<div class="empty-state">
				<h3>No challenges available</h3>
				<p>There are currently no public active challenges for your organization.</p>
			</div>
		{:else}
			<div class="challenge-grid">
				{#each challenges as challenge (challenge.challengeId)}
					<article class="challenge-card">
						<div class="challenge-header">
							<span class="status-badge">{challenge.status}</span>
							<span class="visibility-label">{challenge.visibility}</span>
						</div>

						<h3>{challenge.name}</h3>

						{#if challenge.description}
							<p class="challenge-description">
								{challenge.description}
							</p>
						{/if}

						<div class="challenge-target">
							<span>Challenge Target</span>
							<strong>{challenge.target} {challenge.unit}</strong>
						</div>

						<div class="challenge-dates">
							<div>
								<span>Start Date</span>
								<strong>{formatDate(challenge.startDate)}</strong>
							</div>

							<div>
								<span>End Date</span>
								<strong>{formatDate(challenge.endDate)}</strong>
							</div>
						</div>

						<div class="challenge-actions">
							<button
								class="primary-button"
								onclick={() => joinChallenge(challenge.challengeId)}
								disabled={joiningChallengeId === challenge.challengeId}
							>
								{joiningChallengeId === challenge.challengeId ? 'Joining...' : 'Join Challenge'}
							</button>

							<button
								class="secondary-button"
								onclick={() => loadParticipants(challenge.challengeId)}
							>
								View Participants
							</button>
						</div>
					</article>
				{/each}
			</div>
		{/if}
	</section>

	{#if selectedChallengeId}
		<section class="participants-section">
			<div class="participants-header">
				<h2>Challenge Participants</h2>

				<button class="close-button" onclick={closeParticipants}> Close </button>
			</div>

			{#if loadingParticipants}
				<p class="empty-message">Loading participants...</p>
			{:else if participants.length === 0}
				<p class="empty-message">No participants found.</p>
			{:else}
				<div class="participant-list">
					{#each participants as participant (participant.participantId)}
						<div class="participant-item">
							<div class="participant-avatar">
								{getParticipantInitial(participant)}
							</div>

							<div class="participant-details">
								<strong>{getParticipantName(participant)}</strong>
								<span>Joined {formatDate(participant.joinedAt)}</span>
							</div>

							<span class="participant-status">
								{participant.status}
							</span>
						</div>
					{/each}
				</div>
			{/if}
		</section>
	{/if}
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

	.header-actions {
		display: flex;
		align-items: center;
		gap: 10px;
	}

	h1 {
		margin: 0 0 6px;
		color: #202938;
		font-size: 26px;
	}

	.page-header p {
		margin: 0;
		color: #7b8494;
		font-size: 14px;
	}

	h2 {
		margin: 0;
		color: #202938;
		font-size: 18px;
	}

	.refresh-button,
	.create-button,
	.primary-button,
	.secondary-button,
	.close-button {
		padding: 10px 15px;
		border-radius: 7px;
		font-size: 13px;
		font-weight: 600;
		cursor: pointer;
	}

	.refresh-button,
	.secondary-button,
	.close-button {
		border: 1px solid #dce1e9;
		background: white;
		color: #394456;
	}

	.create-button,
	.primary-button {
		border: 1px solid #315bea;
		background: #315bea;
		color: white;
	}

	button:disabled {
		opacity: 0.6;
		cursor: not-allowed;
	}

	.create-form-section {
		margin-bottom: 28px;
		padding: 22px;
		border: 1px solid #e7eaf0;
		border-radius: 10px;
		background: white;
	}

	.create-form-section h2 {
		margin-bottom: 20px;
	}

	.form-grid {
		display: grid;
		grid-template-columns: repeat(2, minmax(0, 1fr));
		gap: 16px;
	}

	.form-field {
		display: flex;
		flex-direction: column;
		gap: 7px;
	}

	.full-width {
		grid-column: 1 / -1;
	}

	.form-field label {
		color: #394456;
		font-size: 13px;
		font-weight: 600;
	}

	.form-field input,
	.form-field textarea,
	.form-field select {
		width: 100%;
		box-sizing: border-box;
		padding: 10px 12px;
		border: 1px solid #dce1e9;
		border-radius: 7px;
		background: white;
		color: #202938;
		font-family: inherit;
		font-size: 13px;
	}

	.form-field input:focus,
	.form-field textarea:focus,
	.form-field select:focus {
		outline: none;
		border-color: #315bea;
	}

	.form-actions {
		display: flex;
		gap: 10px;
		margin-top: 20px;
	}

	.section-header,
	.participants-header {
		display: flex;
		justify-content: space-between;
		align-items: center;
		margin-bottom: 18px;
	}

	.section-header span {
		color: #7b8494;
		font-size: 13px;
	}

	.challenge-grid {
		display: grid;
		grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
		gap: 18px;
	}

	.challenge-card {
		padding: 22px;
		border: 1px solid #e7eaf0;
		border-radius: 10px;
		background: white;
	}

	.challenge-header {
		display: flex;
		justify-content: space-between;
		align-items: center;
		margin-bottom: 18px;
	}

	.status-badge {
		padding: 5px 9px;
		border-radius: 20px;
		background: #eaf8ef;
		color: #237442;
		font-size: 11px;
		font-weight: 600;
	}

	.visibility-label {
		color: #7b8494;
		font-size: 11px;
	}

	.challenge-card h3 {
		margin: 0 0 9px;
		color: #202938;
		font-size: 17px;
	}

	.challenge-description {
		min-height: 36px;
		margin: 0 0 20px;
		color: #7b8494;
		font-size: 13px;
		line-height: 1.5;
	}

	.challenge-target {
		display: flex;
		flex-direction: column;
		gap: 6px;
		padding: 15px;
		border-radius: 7px;
		background: #f6f8fc;
	}

	.challenge-target span,
	.challenge-dates span {
		color: #8a93a2;
		font-size: 12px;
	}

	.challenge-target strong {
		color: #315bea;
		font-size: 19px;
	}

	.challenge-dates {
		display: flex;
		justify-content: space-between;
		gap: 12px;
		margin: 18px 0;
	}

	.challenge-dates div {
		display: flex;
		flex-direction: column;
		gap: 5px;
	}

	.challenge-dates strong {
		color: #394456;
		font-size: 12px;
	}

	.challenge-actions {
		display: flex;
		flex-direction: column;
		gap: 9px;
	}

	.challenge-actions button {
		width: 100%;
	}

	.participants-section {
		margin-top: 30px;
		padding: 22px;
		border: 1px solid #e7eaf0;
		border-radius: 10px;
		background: white;
	}

	.participant-list {
		display: flex;
		flex-direction: column;
	}

	.participant-item {
		display: flex;
		align-items: center;
		gap: 12px;
		padding: 13px 0;
		border-bottom: 1px solid #edf0f4;
	}

	.participant-item:last-child {
		border-bottom: none;
	}

	.participant-avatar {
		display: flex;
		align-items: center;
		justify-content: center;
		flex-shrink: 0;
		width: 36px;
		height: 36px;
		border-radius: 50%;
		background: #edf2ff;
		color: #315bea;
		font-weight: 600;
	}

	.participant-details {
		display: flex;
		flex-direction: column;
		gap: 4px;
	}

	.participant-details strong {
		color: #394456;
		font-size: 13px;
	}

	.participant-details span {
		color: #8a93a2;
		font-size: 11px;
	}

	.participant-status {
		margin-left: auto;
		color: #237442;
		font-size: 11px;
	}

	.empty-state {
		padding: 40px 20px;
		text-align: center;
		border: 1px solid #e7eaf0;
		border-radius: 10px;
		background: white;
	}

	.empty-state h3 {
		color: #202938;
	}

	.empty-state p,
	.empty-message {
		color: #7b8494;
		font-size: 14px;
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

	@media (max-width: 600px) {
		.page-header {
			align-items: flex-start;
			flex-direction: column;
		}

		.header-actions {
			width: 100%;
			flex-wrap: wrap;
		}

		.form-grid {
			grid-template-columns: 1fr;
		}

		.full-width {
			grid-column: auto;
		}

		.challenge-grid {
			grid-template-columns: 1fr;
		}
	}
</style>
