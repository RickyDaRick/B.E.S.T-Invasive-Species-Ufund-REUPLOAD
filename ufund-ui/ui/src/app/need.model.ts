export interface Need {
  id: number;
  name: string;
  description: string;
  progress: number;
  goal: number;
  location: string;
  startDate?: string;
  endDate?: string;
  type: number;
  hidden: boolean;
  proposal: boolean;
  votes: number;
  voters?: string[];
  proposedBy?: string | null;
  proposalStatus?: 'PENDING' | 'APPROVED' | 'REJECTED' | null;
}