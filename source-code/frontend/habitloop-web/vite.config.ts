import adapter from '@sveltejs/adapter-node';
import { sveltekit } from '@sveltejs/kit/vite';
import { defineConfig } from 'vite';

export default defineConfig({
	plugins: [
		sveltekit({
			compilerOptions: {
				// Force runes mode for the project, except for libraries. Can be removed in svelte 6.
				runes: ({ filename }) =>
					filename.split(/[/\\]/).includes('node_modules') ? undefined : true
			},

			// adapter-auto only supports some environments, see https://svelte.dev/docs/kit/adapter-auto for a list.
			// If your environment is not supported, or you settled on a specific environment, switch out the adapter.
			// See https://svelte.dev/docs/kit/adapters for more information about adapters.
			adapter: adapter()
		})
	],
	
	// Allow Vite to access the sibling Stencil project.
  server: {
    fs: {
      allow: ['..']
    },
		proxy: {
      '/api/auth': {
        target: 'http://localhost:9081',
        changeOrigin: true
      },
      '/api/users': {
        target: 'http://localhost:9081',
        changeOrigin: true
      },
      '/api/activities': {
        target: 'http://localhost:9082',
        changeOrigin: true
      },
      '/api/challenges': {
        target: 'http://localhost:9083',
        changeOrigin: true
      },
      '/api/integrations': {
        target: 'http://localhost:9084',
        changeOrigin: true
      },
      '/api/analytics': {
        target: 'http://localhost:9085',
        changeOrigin: true
      },
      '/api/recommendations': {
        target: 'http://localhost:9086',
        changeOrigin: true
      }
    }
  }
});
