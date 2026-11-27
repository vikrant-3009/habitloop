export interface Challenge {
	challengeId: string;
	name: string;
	description?: string;
	target: number;
	unit: string;
	visibility: string;
	startDate: string;
	endDate: string;
	createdBy: string;
	status: string;
	createdAt: string;
}

export interface Participant {
	participantId: string;
	userId: string;
	joinedAt: string;
	status: string;
}
