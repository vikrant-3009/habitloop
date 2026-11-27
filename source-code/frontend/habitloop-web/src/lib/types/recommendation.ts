
export interface Recommendation {
	recommendationId: string;
	habitId: string | null;
	type: string;
	message: string;
	status: string;
	createdAt: string;
}
