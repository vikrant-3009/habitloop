
export interface Integration {
	integrationId: string;
	provider: string;
	status: string;
	externalAccountId: string | null;
	createdAt: string;
	updatedAt: string;
}
