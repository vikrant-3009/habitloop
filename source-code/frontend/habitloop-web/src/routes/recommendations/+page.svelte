<script lang="ts">
	import { onMount } from 'svelte';
	import { apiFetch } from '../../lib/auth';
	import type { Recommendation } from '../../lib/types/recommendation';

	let recommendations = $state<Recommendation[]>([]);
	let loading = $state(true);
	let generating = $state(false);
	let dismissingId = $state<string | null>(null);
	let errorMessage = $state('');
	let successMessage = $state('');

	onMount(() => {
		void loadRecommendations();
	});

	async function loadRecommendations() {
		loading = true;
		errorMessage = '';

		try {
			const response = await apiFetch('/api/recommendations');

			if (!response.ok) {
				throw new Error('Unable to load recommendations.');
			}

			const data = await response.json();

			recommendations = Array.isArray(data) ? data : (data.recommendations ?? []);
		} catch (error) {
			errorMessage =
				error instanceof Error
					? error.message
					: 'Something went wrong while loading recommendations.';
		} finally {
			loading = false;
		}
	}

	async function generateRecommendations() {
		generating = true;
		errorMessage = '';
		successMessage = '';

		try {
			const response = await apiFetch('/api/recommendations/generate', {
				method: 'POST'
			});

			if (!response.ok) {
				const error = await response.json().catch(() => null);
				throw new Error(error?.message ?? 'Unable to generate recommendations.');
			}

			successMessage = 'Recommendations generated successfully.';
			await loadRecommendations();
		} catch (error) {
			errorMessage =
				error instanceof Error
					? error.message
					: 'Something went wrong while generating recommendations.';
		} finally {
			generating = false;
		}
	}

	async function dismissRecommendation(recommendationId: string) {
		dismissingId = recommendationId;
		errorMessage = '';
		successMessage = '';

		try {
			const response = await apiFetch(`/api/recommendations/${recommendationId}/dismiss`, {
				method: 'PATCH'
			});

			if (!response.ok) {
				const error = await response.json().catch(() => null);
				throw new Error(error?.message ?? 'Unable to dismiss recommendation.');
			}

			recommendations = recommendations.filter(
				(item) => item.recommendationId !== recommendationId
			);

			successMessage = 'Recommendation dismissed.';
		} catch (error) {
			errorMessage =
				error instanceof Error
					? error.message
					: 'Something went wrong while dismissing the recommendation.';
		} finally {
			dismissingId = null;
		}
	}

	function formatType(type: string): string {
		return type
			.replaceAll('_', ' ')
			.toLowerCase()
			.replace(/\b\w/g, (character) => character.toUpperCase());
	}

	function formatDate(value: string): string {
		if (!value) return '';
		return new Date(value).toLocaleDateString();
	}
</script>

<svelte:head>
	<title>Recommendations | HabitLoop</title>
</svelte:head>

<div class="page-header">
	<div>
		<h1>Recommendations</h1>
		<p>Suggestions to help you build consistent habits.</p>
	</div>

	<hl-button
		label={generating ? 'Generating...' : 'Generate Recommendations'}
		disabled={generating || loading}
		onbuttonClick={generateRecommendations}
	></hl-button>
</div>

{#if errorMessage}
	<div class="message error">{errorMessage}</div>
{/if}

{#if successMessage}
	<div class="message success">{successMessage}</div>
{/if}

{#if loading}
	<p class="status-message">Loading recommendations...</p>
{:else if recommendations.length === 0}
	<div class="empty-state">
		<h3>No active recommendations</h3>
		<p>
			Generate recommendations based on your recent activity to get suggestions for improving your
			habits.
		</p>
	</div>
{:else}
	<div class="recommendations-list">
		{#each recommendations as recommendation (recommendation.recommendationId)}
			<hl-card>
				<div class="recommendation-card">
					<div class="recommendation-content">
						<span class="recommendation-type">
							{formatType(recommendation.type)}
						</span>

						<p>{recommendation.message}</p>

						<span class="created-date">
							Created on {formatDate(recommendation.createdAt)}
						</span>
					</div>

					<hl-button
						variant="secondary"
						label={dismissingId === recommendation.recommendationId ? 'Dismissing...' : 'Dismiss'}
						disabled={dismissingId !== null}
						onbuttonClick={() => dismissRecommendation(recommendation.recommendationId)}
					></hl-button>
				</div>
			</hl-card>
		{/each}
	</div>
{/if}

<style>
	.page-header {
		display: flex;
		justify-content: space-between;
		align-items: center;
		gap: 16px;
		margin-bottom: 28px;
	}

	h1 {
		margin: 0;
		color: #1f2937;
		font-size: 26px;
	}

	.page-header p {
		margin: 7px 0 0;
		color: #6b7280;
		font-size: 14px;
	}

	.recommendations-list {
		display: grid;
		gap: 16px;
	}

	.recommendation-card {
		display: flex;
		justify-content: space-between;
		align-items: center;
		gap: 20px;
	}

	.recommendation-content {
		flex: 1;
	}

	.recommendation-type {
		display: inline-block;
		padding: 5px 10px;
		border-radius: 12px;
		background: #eff6ff;
		color: #2563eb;
		font-size: 12px;
		font-weight: 600;
	}

	.recommendation-content p {
		margin: 12px 0;
		color: #374151;
		font-size: 14px;
		line-height: 1.6;
	}

	.created-date {
		color: #9ca3af;
		font-size: 12px;
	}

	.empty-state {
		padding: 40px 24px;
		border: 1px dashed #d1d5db;
		border-radius: 10px;
		text-align: center;
		background: #fff;
	}

	.empty-state h3 {
		margin: 0 0 10px;
		color: #374151;
	}

	.empty-state p,
	.status-message {
		color: #6b7280;
		font-size: 14px;
	}

	.message {
		margin-bottom: 18px;
		padding: 12px 16px;
		border-radius: 6px;
		font-size: 14px;
	}

	.error {
		background: #fef2f2;
		color: #b91c1c;
	}

	.success {
		background: #f0fdf4;
		color: #15803d;
	}

	@media (max-width: 640px) {
		.page-header,
		.recommendation-card {
			align-items: flex-start;
			flex-direction: column;
		}
	}
</style>
