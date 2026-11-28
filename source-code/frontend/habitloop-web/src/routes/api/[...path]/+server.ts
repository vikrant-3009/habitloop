import type { RequestHandler } from './$types';
// import { env } from '$env/dynamic/private';

const services: Record<string, string> = {
  auth: process.env.USER_SERVICE_URL ?? 'http://localhost:9081',
  users: process.env.USER_SERVICE_URL ?? 'http://localhost:9081',
  activities: process.env.ACTIVITY_SERVICE_URL ?? 'http://localhost:9082',
  challenges: process.env.CHALLENGE_SERVICE_URL ?? 'http://localhost:9083',
  integrations: process.env.INTEGRATION_SERVICE_URL ?? 'http://localhost:9084',
  analytics: process.env.ANALYTICS_SERVICE_URL ?? 'http://localhost:9085',
  recommendations: process.env.RECOMMENDATION_SERVICE_URL ?? 'http://localhost:9086'
};

// const services: Record<string, string> = {
// 	auth: env.USER_SERVICE_URL ?? 'http://localhost:9081',
// 	users: env.USER_SERVICE_URL ?? 'http://localhost:9081',
// 	activities: env.ACTIVITY_SERVICE_URL ?? 'http://localhost:9082',
// 	challenges: env.CHALLENGE_SERVICE_URL ?? 'http://localhost:9083',
// 	integrations: env.INTEGRATION_SERVICE_URL ?? 'http://localhost:9084',
// 	analytics: env.ANALYTICS_SERVICE_URL ?? 'http://localhost:9085',
// 	recommendations: env.RECOMMENDATION_SERVICE_URL ?? 'http://localhost:9086'
// };

const hopByHopHeaders = [
	'connection',
	'keep-alive',
	'proxy-authenticate',
	'proxy-authorization',
	'te',
	'trailer',
	'transfer-encoding',
	'upgrade',
	'host',
	'content-length'
];

const proxy: RequestHandler = async ({ request, params, url, fetch }) => {
	const path = params.path ?? '';
	const serviceKey = path.split('/')[0];
	const baseUrl = services[serviceKey];

	if (!baseUrl) {
		return new Response(JSON.stringify({ message: 'Unknown API service' }), {
			status: 404,
			headers: { 'Content-Type': 'application/json' }
		});
	}

	const targetUrl = `${baseUrl}/api/${path}${url.search}`;

	const headers = new Headers(request.headers);

	for (const header of hopByHopHeaders) {
		headers.delete(header);
	}

	const hasBody = !['GET', 'HEAD'].includes(request.method);

	// const response = await fetch(targetUrl, {
	// 	method: request.method,
	// 	headers,
	// 	body: hasBody ? await request.arrayBuffer() : undefined
	// });

	let response: Response;

	try {
		console.log(`[API Proxy] ${request.method} ${targetUrl}`);

		response = await fetch(targetUrl, {
			method: request.method,
			headers,
			body: hasBody ? await request.arrayBuffer() : undefined
		});
	} catch (error) {
		console.error(`[API Proxy] Failed to reach ${targetUrl}`, error);

		return new Response(
			JSON.stringify({
				message: 'Backend service unavailable',
				target: targetUrl
			}),
			{
				status: 502,
				headers: { 'Content-Type': 'application/json' }
			}
		);
	}

	const responseHeaders = new Headers(response.headers);

	for (const header of hopByHopHeaders) {
		responseHeaders.delete(header);
	}

	return new Response(response.body, {
		status: response.status,
		statusText: response.statusText,
		headers: responseHeaders
	});
};

export const GET = proxy;
export const POST = proxy;
export const PUT = proxy;
export const PATCH = proxy;
export const DELETE = proxy;
export const HEAD = proxy;
