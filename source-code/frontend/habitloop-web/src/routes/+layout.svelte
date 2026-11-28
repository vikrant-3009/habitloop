<script lang="ts">
	import { onMount } from 'svelte';
	import type { Snippet } from 'svelte';
	import { page } from '$app/state';
	import { clearAuth, getCurrentUser, isAuthenticated, type AuthUser } from '../lib/auth';
	import { afterNavigate, goto } from '$app/navigation';

	let { children }: { children: Snippet } = $props();

	let currentUser = $state<AuthUser | null>(null);

	const navigation = [
		{ label: 'Dashboard', href: '/', icon: '▦' },
		{ label: 'My Habits', href: '/habits', icon: '✓' },
		{ label: 'Challenges', href: '/challenges', icon: '♧' },
		{ label: 'Integrations', href: '/integrations', icon: '⌘' },
		{ label: 'Recommendations', href: '/recommendations', icon: '✧' }
	];

	const publicRoutes = ['/login', '/register'];

	onMount(async () => {
		// Self-contained custom elements bundle; each module registers its own tag.
		// The lazy loader can't be used here because Vite doesn't bundle its runtime-resolved *.entry.js chunks.
		await Promise.all([
			// @ts-ignore - this component entry point is not declared by the package.
			import('habitloop-ui/components/hl-button'),
			// @ts-ignore - this component entry point is not declared by the package.
			import('habitloop-ui/components/hl-card')
		]);
	});

	afterNavigate(() => {
		const currentPath = page.url.pathname;
		const isPublicRoute = publicRoutes.includes(currentPath);
		const authenticated = isAuthenticated();

		currentUser = getCurrentUser();

		if (!authenticated && !isPublicRoute) {
			goto('/login');
		} else if (authenticated && isPublicRoute) {
			goto('/');
		}
	});

	async function logout() {
		clearAuth();
		currentUser = null;
		await goto('/login');
	}
</script>

<svelte:head>
	<title>HabitLoop</title>
	<meta
		name="description"
		content="Track habits, join challenges and build better routines with HabitLoop."
	/>
</svelte:head>

<div class="app-layout">
	<aside class="sidebar">
		<div class="brand">
			<div class="brand-icon">H</div>
			<span>HabitLoop</span>
		</div>

		<div class="workspace-label">WORKSPACE</div>

		<nav>
			{#each navigation as item}
				<a href={item.href} class:active={page.url.pathname === item.href} class="nav-link">
					<span class="nav-icon">{item.icon}</span>
					<span>{item.label}</span>
				</a>
			{/each}
		</nav>

		<div class="sidebar-footer">
			<div class="user-avatar">{currentUser?.fullName?.charAt(0).toUpperCase() ?? 'U'}</div>
			<div class="user-details">
				<strong>{currentUser?.fullName ?? 'Guest User'}</strong>
				<span>{currentUser?.role ?? 'Not signed in'}</span>
			</div>
			{#if currentUser}
				<button class="logout-button" onclick={logout} aria-label="Logout" title="Logout">
					↪
				</button>
			{/if}
		</div>
	</aside>

	<div class="main-area">
		<header class="topbar">
			<div>
				<span class="topbar-title">My Workspace</span>
			</div>
			<div class="topbar-profile">
				<span class="profile-avatar">U</span>
				<span>My Account</span>
			</div>
		</header>

		<main class="page-content">
			{@render children()}
		</main>
	</div>
</div>

<style>
	:global(*) {
		box-sizing: border-box;
	}

	:global(body) {
		margin: 0;
		font-family: Arial, Helvetica, sans-serif;
		background: #f7f8fa;
		color: #202938;
	}

	.app-layout {
		display: flex;
		min-height: 100vh;
	}

	.sidebar {
		width: 245px;
		min-width: 245px;
		background: #ffffff;
		border-right: 1px solid #e8ebf0;
		display: flex;
		flex-direction: column;
		padding: 24px 16px;
	}

	.brand {
		display: flex;
		align-items: center;
		gap: 11px;
		font-size: 21px;
		font-weight: 700;
		color: #202938;
		padding: 0 8px;
		margin-bottom: 42px;
	}

	.brand-icon {
		width: 34px;
		height: 34px;
		border-radius: 9px;
		background: #2563eb;
		color: white;
		display: grid;
		place-items: center;
		font-weight: 700;
	}

	.workspace-label {
		color: #929baa;
		font-size: 11px;
		font-weight: 700;
		letter-spacing: 1px;
		padding: 0 10px;
		margin-bottom: 12px;
	}

	nav {
		display: flex;
		flex-direction: column;
		gap: 6px;
	}

	.nav-link {
		display: flex;
		align-items: center;
		gap: 13px;
		padding: 12px 11px;
		border-radius: 7px;
		text-decoration: none;
		color: #596579;
		font-size: 14px;
		transition: background 0.15s ease;
	}

	.nav-link:hover {
		background: #f3f6fb;
	}

	.nav-link.active {
		background: #eaf1ff;
		color: #2563eb;
		font-weight: 600;
	}

	.nav-icon {
		width: 20px;
		text-align: center;
		font-size: 17px;
	}

	.sidebar-footer {
		display: flex;
		align-items: center;
		gap: 11px;
		border-top: 1px solid #e8ebf0;
		padding: 18px 7px 0;
		margin-top: auto;
	}

	.user-avatar,
	.profile-avatar {
		width: 34px;
		height: 34px;
		border-radius: 50%;
		display: grid;
		place-items: center;
		background: #e8efff;
		color: #2563eb;
		font-weight: 700;
	}

	.user-details {
		display: flex;
		flex-direction: column;
		gap: 4px;
		font-size: 12px;
	}

	.user-details span {
		color: #929baa;
	}

	.main-area {
		flex: 1;
		min-width: 0;
	}

	.topbar {
		height: 72px;
		background: white;
		border-bottom: 1px solid #e8ebf0;
		display: flex;
		align-items: center;
		justify-content: space-between;
		padding: 0 32px;
	}

	.topbar-title {
		font-size: 14px;
		font-weight: 600;
	}

	.topbar-profile {
		display: flex;
		align-items: center;
		gap: 10px;
		font-size: 13px;
		color: #596579;
	}

	.profile-avatar {
		width: 30px;
		height: 30px;
	}

	.page-content {
		padding: 32px;
	}

	.logout-button {
		margin-left: auto;
		border: none;
		background: transparent;
		color: #7b8494;
		font-size: 20px;
		cursor: pointer;
		padding: 5px;
	}

	.logout-button:hover {
		color: #dc2626;
	}

	@media (max-width: 700px) {
		.sidebar {
			width: 68px;
			min-width: 68px;
			padding: 20px 8px;
		}

		.brand {
			justify-content: center;
			padding: 0;
			margin-bottom: 35px;
		}

		.brand span,
		.workspace-label,
		.nav-link span:not(.nav-icon),
		.sidebar-footer .user-details,
		.topbar-profile span:last-child {
			display: none;
		}

		.nav-link {
			justify-content: center;
			padding: 12px 5px;
		}

		.sidebar-footer {
			justify-content: center;
			padding-left: 0;
			padding-right: 0;
		}

		.topbar {
			padding: 0 16px;
		}

		.page-content {
			padding: 20px 16px;
		}
	}
</style>
