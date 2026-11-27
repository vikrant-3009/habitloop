
export interface Habit {
	habitId: string;
	name: string;
	description?: string;
	frequency: 'DAILY' | 'WEEKLY';
	target: number;
	unit: string;
	status?: string;
}
