<script lang="ts">
	import { onMount } from 'svelte';
	import type { DashboardData } from '../lib/types/dashboard.ts';
	import type { Habit } from '../lib/types/habit.ts';
	import { apiFetch } from '../lib/auth.ts';

	let dashboard = $state<DashboardData | null>(null);
	let habits = $state<Habit[]>([]);
	let loading = $state(true);
	let errorMessage = $state('');

	onMount(() => {
		loadDashboard();
	});

	async function loadDashboard() {
		loading = true;
		errorMessage = '';

		try {
			const [dashboardResponse, habitsResponse] = await Promise.all([
				apiFetch('/api/analytics/dashboard'),
				apiFetch('/api/activities/habits')
			]);

			if (!dashboardResponse.ok) {
				throw new Error('Unable to load dashboard statistics.');
			}

			if (!habitsResponse.ok) {
				throw new Error('Unable to load your habits.');
			}

			const dashboardResult = await dashboardResponse.json();
			const habitsResult = await habitsResponse.json();

			dashboard = dashboardResult;
			habits = Array.isArray(habitsResult) ? habitsResult : [];
		} catch (error) {
			errorMessage =
				error instanceof Error
					? error.message
					: 'Something went wrong while loading the dashboard.';

			dashboard = null;
			habits = [];
		} finally {
			loading = false;
		}
	}
</script>

<svelte:head>
	<title>Dashboard | HabitLoop</title>
</svelte:head>

<div class="dashboard">
	<div class="page-header">
		<div>
			<h1>Dashboard</h1>
			<p>Here's an overview of your activity and progress.</p>
		</div>

		<button class="refresh-button" onclick={loadDashboard} disabled={loading}>
			{loading ? 'Refreshing...' : 'Refresh'}
		</button>
	</div>

	{#if loading}
		<div class="state-message" aria-live="polite">Loading your dashboard...</div>
	{:else if errorMessage}
		<div class="error-state" role="alert">
			<h3>Unable to load dashboard</h3>
			<p>{errorMessage}</p>

			<button class="primary-button" onclick={loadDashboard}> Try Again </button>
		</div>
	{:else if dashboard}
		<section class="stats-grid">
			<article class="stat-card">
				<span class="stat-label">Active Habits</span>
				<strong class="stat-value">{habits.length}</strong>
				<span class="stat-description">Your tracked habits</span>
			</article>

			<article class="stat-card">
				<span class="stat-label">Activities Completed</span>
				<strong class="stat-value">
					{dashboard.totalActivityCount ?? 0}
				</strong>
				<span class="stat-description">Recorded activity entries</span>
			</article>

			<article class="stat-card">
				<span class="stat-label">Current Streak</span>
				<strong class="stat-value">
					{dashboard.currentStreak ?? 0}
					<small>days</small>
				</strong>
				<span class="stat-description">Consecutive active days</span>
			</article>

			<article class="stat-card">
				<span class="stat-label">Total Activity Value</span>
				<strong class="stat-value">
					{dashboard.totalActivityValue ?? 0}
				</strong>
				<span class="stat-description">Combined recorded values</span>
			</article>
		</section>

		<section class="content-section">
			<div class="section-header">
				<h2>My Habits</h2>
				<a href="/habits">View all</a>
			</div>

			{#if habits.length === 0}
				<div class="empty-state">
					<h3>No habits created yet</h3>
					<p>Create your first habit and start tracking your progress.</p>
					<a class="primary-button" href="/habits"> Create a Habit </a>
				</div>
			{:else}
				<div class="habits-list">
					{#each habits.slice(0, 4) as habit (habit.habitId)}
						<article class="habit-item">
							<div class="habit-details">
								<h3>{habit.name}</h3>
								<span>{habit.frequency}</span>
							</div>

							<div class="habit-target">
								Target: {habit.target}
								{habit.unit}
							</div>
						</article>
					{/each}
				</div>
			{/if}
		</section>
	{:else}
		<div class="empty-state">
			<h3>Dashboard data unavailable</h3>
			<p>Please refresh the dashboard to try again.</p>

			<button class="primary-button" onclick={loadDashboard}> Try Again </button>
		</div>
	{/if}
</div>

<style>
	.dashboard {
		max-width: 1100px;
		margin: 0 auto;
	}

	.page-header {
		display: flex;
		justify-content: space-between;
		align-items: center;
		margin-bottom: 28px;
		gap: 16px;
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

	.refresh-button {
		border: 1px solid #dce1e9;
		border-radius: 7px;
		background: white;
		color: #394456;
		padding: 10px 16px;
		font-weight: 600;
		cursor: pointer;
	}

	.refresh-button:disabled {
		opacity: 0.6;
		cursor: not-allowed;
	}

	.stats-grid {
		display: grid;
		grid-template-columns: repeat(4, minmax(0, 1fr));
		gap: 16px;
	}

	.stat-card {
		display: flex;
		flex-direction: column;
		gap: 10px;
		padding: 22px;
		background: white;
		border: 1px solid #e7eaf0;
		border-radius: 10px;
	}

	.stat-label {
		color: #7b8494;
		font-size: 13px;
	}

	.stat-value {
		color: #202938;
		font-size: 30px;
	}

	.stat-value small {
		font-size: 14px;
		font-weight: 500;
	}

	.stat-description {
		color: #9aa2af;
		font-size: 12px;
	}

	.content-section {
		margin-top: 32px;
	}

	.section-header {
		display: flex;
		justify-content: space-between;
		align-items: center;
		margin-bottom: 16px;
	}

	h2 {
		margin: 0;
		color: #202938;
		font-size: 18px;
	}

	.section-header a {
		color: #315bea;
		font-size: 13px;
		text-decoration: none;
		font-weight: 600;
	}

	.habits-list {
		display: flex;
		flex-direction: column;
		gap: 12px;
	}

	.habit-item {
		display: flex;
		justify-content: space-between;
		align-items: center;
		gap: 16px;
		padding: 18px 20px;
		background: white;
		border: 1px solid #e7eaf0;
		border-radius: 9px;
	}

	.habit-item h3 {
		margin: 0 0 6px;
		color: #202938;
		font-size: 15px;
	}

	.habit-item span,
	.habit-target {
		color: #7b8494;
		font-size: 12px;
	}

	.empty-state,
	.error-state {
		padding: 35px 20px;
		text-align: center;
		background: white;
		border: 1px solid #e7eaf0;
		border-radius: 10px;
	}

	.empty-state h3,
	.error-state h3 {
		color: #202938;
	}

	.empty-state p,
	.error-state p,
	.state-message {
		color: #7b8494;
		font-size: 14px;
	}

	.primary-button {
		display: inline-block;
		margin-top: 10px;
		padding: 10px 16px;
		border: none;
		border-radius: 7px;
		background: #315bea;
		color: white;
		text-decoration: none;
		font-size: 13px;
		font-weight: 600;
		cursor: pointer;
	}

	.primary-button:hover {
		background: #2449c9;
	}

	@media (max-width: 850px) {
		.stats-grid {
			grid-template-columns: repeat(2, minmax(0, 1fr));
		}
	}

	@media (max-width: 550px) {
		.stats-grid {
			grid-template-columns: 1fr;
		}

		.habit-item {
			align-items: flex-start;
			flex-direction: column;
		}

		.page-header {
			align-items: flex-start;
		}
	}
</style>
