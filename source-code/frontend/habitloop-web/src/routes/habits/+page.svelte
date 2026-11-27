<script lang="ts">
	import { onMount } from 'svelte';
	import { apiFetch } from '../../lib/auth';
	import type { Habit } from '../../lib/types/habit.ts';

	type HabitFrequency = 'DAILY' | 'WEEKLY';

	let habits = $state<Habit[]>([]);
	let loading = $state(true);
	let submitting = $state(false);
	let loggingActivity = $state(false);

	let errorMessage = $state('');
	let successMessage = $state('');
	let showForm = $state(false);

	let selectedHabitId = $state<string | null>(null);
	let actualValue = $state(1);
	let activityDate = $state('');

	let form = $state({
		name: '',
		description: '',
		frequency: 'DAILY' as HabitFrequency,
		target: 1,
		unit: 'times'
	});

	onMount(() => {
		loadHabits();
	});

	// Returns the local date in YYYY-MM-DD format.
	// This is the format required by HTML date inputs.
	function getTodayDate(): string {
		const today = new Date();
		const year = today.getFullYear();
		const month = String(today.getMonth() + 1).padStart(2, '0');
		const day = String(today.getDate()).padStart(2, '0');

		return `${year}-${month}-${day}`;
	}

	async function loadHabits() {
		loading = true;
		errorMessage = '';

		try {
			const response = await apiFetch('/api/activities/habits');

			if (!response.ok) {
				throw new Error('Unable to load habits.');
			}

			const result = await response.json();
			habits = Array.isArray(result) ? result : [];
		} catch (error) {
			habits = [];
			errorMessage = error instanceof Error ? error.message : 'Something went wrong.';
		} finally {
			loading = false;
		}
	}

	async function createHabit(event: SubmitEvent) {
		event.preventDefault();

		if (!form.name.trim() || !form.unit.trim()) {
			errorMessage = 'Please enter a habit name and unit.';
			return;
		}

		if (!Number.isFinite(form.target) || form.target < 1) {
			errorMessage = 'Target must be at least 1.';
			return;
		}

		submitting = true;
		errorMessage = '';
		successMessage = '';

		try {
			const response = await apiFetch('/api/activities/habits', {
				method: 'POST',
				headers: {
					'Content-Type': 'application/json'
				},
				body: JSON.stringify({
					...form,
					name: form.name.trim(),
					description: form.description.trim(),
					unit: form.unit.trim()
				})
			});

			if (!response.ok) {
				const result = await response.json().catch(() => null);
				throw new Error(result?.message ?? 'Unable to create habit.');
			}

			successMessage = 'Habit created successfully.';

			form = {
				name: '',
				description: '',
				frequency: 'DAILY',
				target: 1,
				unit: 'times'
			};

			showForm = false;

			await loadHabits();
		} catch (error) {
			errorMessage = error instanceof Error ? error.message : 'Something went wrong.';
		} finally {
			submitting = false;
		}
	}

	function openLogForm(habitId: string) {
		selectedHabitId = habitId;
		actualValue = 1;
		activityDate = getTodayDate();
		errorMessage = '';
		successMessage = '';
	}

	function closeLogForm() {
		selectedHabitId = null;
		actualValue = 1;
		activityDate = '';
	}

	async function logActivity(event: SubmitEvent) {
		event.preventDefault();

		if (!selectedHabitId) {
			return;
		}

		if (!Number.isFinite(actualValue) || actualValue <= 0) {
			errorMessage = 'Completed value must be greater than zero.';
			return;
		}

		if (!activityDate) {
			errorMessage = 'Please select an activity date.';
			return;
		}

		loggingActivity = true;
		errorMessage = '';
		successMessage = '';

		try {
			const response = await apiFetch(`/api/activities/habits/${selectedHabitId}/logs`, {
				method: 'POST',
				headers: {
					'Content-Type': 'application/json'
				},
				body: JSON.stringify({
					actualValue,
					activityDate
				})
			});

			if (!response.ok) {
				const result = await response.json().catch(() => null);
				throw new Error(result?.message ?? 'Unable to log activity.');
			}

			successMessage = 'Activity logged successfully.';
			closeLogForm();

			await loadHabits();
		} catch (error) {
			errorMessage = error instanceof Error ? error.message : 'Something went wrong.';
		} finally {
			loggingActivity = false;
		}
	}
</script>

<svelte:head>
	<title>My Habits | HabitLoop</title>
</svelte:head>

<div class="page-container">
	<div class="page-header">
		<div>
			<h1>My Habits</h1>
			<p>Create and manage your daily and weekly habits.</p>
		</div>

		<button
			class="primary-button"
			onclick={() => {
				showForm = !showForm;
				errorMessage = '';
				successMessage = '';
			}}
		>
			{showForm ? 'Cancel' : '+ Create Habit'}
		</button>
	</div>

	{#if successMessage}
		<div class="success-message" role="status" aria-live="polite">
			{successMessage}
		</div>
	{/if}

	{#if errorMessage}
		<div class="error-message" role="alert">
			{errorMessage}
		</div>
	{/if}

	{#if showForm}
		<section class="form-card">
			<h2>Create a New Habit</h2>

			<form onsubmit={createHabit}>
				<div class="form-group">
					<label for="name">Habit Name</label>
					<input
						id="name"
						bind:value={form.name}
						placeholder="e.g. Morning Exercise"
						required
						maxlength="100"
					/>
				</div>

				<div class="form-group">
					<label for="description">Description</label>
					<textarea
						id="description"
						bind:value={form.description}
						placeholder="Describe your habit"
						rows="3"></textarea>
				</div>

				<div class="form-row">
					<div class="form-group">
						<label for="frequency">Frequency</label>
						<select id="frequency" bind:value={form.frequency}>
							<option value="DAILY">Daily</option>
							<option value="WEEKLY">Weekly</option>
						</select>
					</div>

					<div class="form-group">
						<label for="target">Target</label>
						<input id="target" type="number" min="1" step="1" bind:value={form.target} required />
					</div>

					<div class="form-group">
						<label for="unit">Unit</label>
						<input
							id="unit"
							bind:value={form.unit}
							placeholder="e.g. minutes, times"
							maxlength="50"
							required
						/>
					</div>
				</div>

				<div class="form-actions">
					<button
						type="button"
						class="secondary-button"
						onclick={() => {
							showForm = false;
							errorMessage = '';
						}}
					>
						Cancel
					</button>

					<button type="submit" class="primary-button" disabled={submitting}>
						{submitting ? 'Creating...' : 'Create Habit'}
					</button>
				</div>
			</form>
		</section>
	{/if}

	<section class="habits-section">
		<div class="section-header">
			<h2>Your Habits</h2>
			<span>{habits.length} habits</span>
		</div>

		{#if loading}
			<p class="empty-message" aria-live="polite">Loading your habits...</p>
		{:else if habits.length === 0}
			<div class="empty-state">
				<h3>No habits yet</h3>
				<p>Create your first habit to start tracking your progress.</p>

				<button
					class="primary-button"
					onclick={() => {
						showForm = true;
						errorMessage = '';
					}}
				>
					Create Your First Habit
				</button>
			</div>
		{:else}
			<div class="habits-grid">
				{#each habits as habit (habit.habitId)}
					<article class="habit-card">
						<div class="habit-card-header">
							<h3>{habit.name}</h3>

							<span class="frequency-badge">
								{habit.frequency}
							</span>
						</div>

						{#if habit.description}
							<p class="habit-description">{habit.description}</p>
						{/if}

						<div class="habit-details">
							<div>
								<span class="detail-label">Target</span>
								<strong>{habit.target} {habit.unit}</strong>
							</div>

							<div>
								<span class="detail-label">Frequency</span>
								<strong>{habit.frequency}</strong>
							</div>
						</div>

						<button class="log-button" onclick={() => openLogForm(habit.habitId)}>
							+ Log Activity
						</button>
					</article>
				{/each}
			</div>
		{/if}
	</section>

	{#if selectedHabitId}
		<div class="modal-backdrop">
			<div class="log-modal" role="dialog" aria-modal="true" aria-labelledby="log-modal-title">
				<h2 id="log-modal-title">Log Activity</h2>

				<form onsubmit={logActivity}>
					<div class="form-group">
						<label for="actualValue">Completed Value</label>
						<input
							id="actualValue"
							type="number"
							min="0.01"
							step="any"
							bind:value={actualValue}
							required
						/>
					</div>

					<div class="form-group">
						<label for="activityDate">Activity Date</label>
						<input
							id="activityDate"
							type="date"
							bind:value={activityDate}
							max={getTodayDate()}
							required
						/>
					</div>

					<div class="form-actions">
						<button
							type="button"
							class="secondary-button"
							onclick={closeLogForm}
							disabled={loggingActivity}
						>
							Cancel
						</button>

						<button type="submit" class="primary-button" disabled={loggingActivity}>
							{loggingActivity ? 'Saving...' : 'Save Activity'}
						</button>
					</div>
				</form>
			</div>
		</div>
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

	h1 {
		margin: 0 0 6px;
		font-size: 26px;
		color: #202938;
	}

	.page-header p {
		margin: 0;
		color: #7b8494;
		font-size: 14px;
	}

	h2 {
		margin: 0 0 20px;
		font-size: 18px;
		color: #202938;
	}

	.primary-button,
	.secondary-button {
		border: none;
		border-radius: 7px;
		padding: 11px 17px;
		font-size: 14px;
		font-weight: 600;
		cursor: pointer;
	}

	.primary-button {
		background: #315bea;
		color: white;
	}

	.primary-button:hover {
		background: #244bd0;
	}

	.primary-button:disabled,
	.secondary-button:disabled {
		opacity: 0.6;
		cursor: not-allowed;
	}

	.secondary-button {
		background: #eef1f5;
		color: #394456;
	}

	.form-card,
	.habit-card,
	.empty-state {
		background: white;
		border: 1px solid #e7eaf0;
		border-radius: 10px;
		padding: 22px;
	}

	.form-card {
		margin-bottom: 28px;
	}

	.form-group {
		display: flex;
		flex-direction: column;
		gap: 7px;
		margin-bottom: 18px;
		flex: 1;
	}

	label {
		font-size: 13px;
		font-weight: 600;
		color: #394456;
	}

	input,
	select,
	textarea {
		width: 100%;
		box-sizing: border-box;
		border: 1px solid #dce1e9;
		border-radius: 6px;
		padding: 11px 12px;
		font: inherit;
		font-size: 14px;
		color: #202938;
		background: white;
	}

	input:focus,
	select:focus,
	textarea:focus {
		outline: none;
		border-color: #315bea;
	}

	.form-row {
		display: flex;
		gap: 16px;
	}

	.form-actions {
		display: flex;
		justify-content: flex-end;
		gap: 10px;
	}

	.habits-section {
		margin-top: 28px;
	}

	.section-header {
		display: flex;
		justify-content: space-between;
		align-items: center;
		margin-bottom: 16px;
	}

	.section-header h2 {
		margin: 0;
	}

	.section-header span {
		color: #7b8494;
		font-size: 13px;
	}

	.habits-grid {
		display: grid;
		grid-template-columns: repeat(auto-fill, minmax(260px, 1fr));
		gap: 16px;
	}

	.habit-card-header {
		display: flex;
		justify-content: space-between;
		align-items: flex-start;
		gap: 10px;
	}

	.habit-card h3 {
		margin: 0;
		font-size: 16px;
		color: #202938;
	}

	.frequency-badge {
		padding: 5px 9px;
		border-radius: 20px;
		background: #edf2ff;
		color: #315bea;
		font-size: 11px;
		font-weight: 600;
	}

	.habit-description {
		margin: 14px 0;
		color: #7b8494;
		font-size: 13px;
		line-height: 1.5;
	}

	.habit-details {
		display: flex;
		gap: 30px;
		margin-top: 20px;
		padding-top: 15px;
		border-top: 1px solid #edf0f4;
	}

	.habit-details div {
		display: flex;
		flex-direction: column;
		gap: 5px;
	}

	.detail-label {
		color: #8a93a2;
		font-size: 12px;
	}

	.habit-details strong {
		color: #394456;
		font-size: 13px;
	}

	.empty-state {
		text-align: center;
		padding: 45px 20px;
	}

	.empty-state h3 {
		margin: 0 0 8px;
		color: #202938;
	}

	.empty-state p,
	.empty-message {
		color: #7b8494;
		font-size: 14px;
	}

	.empty-state button {
		margin-top: 12px;
	}

	.success-message,
	.error-message {
		padding: 12px 15px;
		border-radius: 7px;
		margin-bottom: 18px;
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

	.log-button {
		width: 100%;
		margin-top: 18px;
		padding: 10px;
		border: 1px solid #315bea;
		border-radius: 6px;
		background: white;
		color: #315bea;
		font-size: 13px;
		font-weight: 600;
		cursor: pointer;
	}

	.log-button:hover {
		background: #edf2ff;
	}

	.modal-backdrop {
		position: fixed;
		inset: 0;
		z-index: 1000;
		display: flex;
		align-items: center;
		justify-content: center;
		padding: 20px;
		background: rgba(20, 30, 50, 0.4);
	}

	.log-modal {
		width: 100%;
		max-width: 420px;
		padding: 24px;
		border-radius: 10px;
		background: white;
		box-shadow: 0 10px 35px rgba(0, 0, 0, 0.15);
	}

	.log-modal h2 {
		margin-bottom: 22px;
	}

	@media (max-width: 650px) {
		.page-header {
			align-items: flex-start;
		}

		.form-row {
			flex-direction: column;
			gap: 0;
		}

		.page-header .primary-button {
			white-space: nowrap;
		}
	}
</style>
