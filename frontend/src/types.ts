export type Role = 'STUDENT' | 'TA' | 'TEACHER' | 'ADMIN';

export interface Author { id: number; displayName: string; role: string; verified: boolean }
export interface Page<T> { items: T[]; total: number; page: number; size: number }

export interface Me {
  id: number; username: string; displayName: string; email: string; role: Role;
  verified: boolean; college?: string; className?: string;
  courses: { id: number; code: string; name: string; term: string; teacherName: string }[];
}

export interface QuestionSummary {
  id: number; title: string; excerpt: string; tags: string[]; courseId?: number;
  author: Author; score: number; answerCount: number; viewCount?: number; accepted: boolean; createdAt: string;
}

export interface Comment { id: number; author: Author; parentId?: number; body: string; createdAt: string }

export interface Answer {
  id: number; body: string; bodyHtml: string; author: Author; score: number; accepted: boolean;
  endorsedBy?: Author; myVote: number; canEdit: boolean; createdAt: string; comments: Comment[];
}

export interface QuestionDetail {
  id: number; title: string; body: string; bodyHtml: string; tags: string[];
  course?: { id: number; code: string; name: string };
  author: Author; score: number; answerCount: number; viewCount: number; acceptedAnswerId?: number;
  myVote: number; createdAt: string;
  permissions: { canEdit: boolean; canDelete: boolean; canAccept: boolean; canManage: boolean };
  comments: Comment[]; answers: Answer[];
}

/** 搜索结果（对应后端 SearchResultView）：与 QuestionSummary 的差别是没有 viewCount，多了 bountyOpen。 */
export interface SearchResult {
  id: number; title: string; excerpt: string; tags: string[]; courseId?: number;
  author: Author; score: number; answerCount: number; accepted: boolean; bountyOpen: boolean; createdAt: string;
}

/** 相关问题（对应后端 RelatedQuestionView），similarity 为标签 Jaccard 相似度 0~1。 */
export interface RelatedQuestion {
  id: number; title: string; answerCount: number; accepted: boolean; similarity: number;
}
export interface LeaderboardEntry { rank: number; userId: number; displayName: string; verified: boolean; score: number }
export interface Notification { id: number; type: string; title: string; link: string; read: boolean; createdAt: string }
export interface ReputationProfile {
  userId: number; displayName: string; reputation: number; availablePoints?: number; frozenPoints?: number;
  badges: { code: string; name: string; description: string; awardedAt: string }[];
}

export interface AdminUser {
  id: number; maskedUsername: string; displayName: string; role: Role; verified: boolean;
  college?: string; className?: string; createdAt: string;
}

export interface Course {
  id: number; code: string; name: string; term: string; teacherId: number; teacherName: string; myRole?: string;
}

export interface CourseMember { userId: number; displayName: string; role: 'STUDENT' | 'TA' | 'TEACHER' }

export interface LedgerEntry {
  id: number; reason: string; reasonLabel: string; delta: number; refType: string; refId: number; createdAt: string;
}

/** 悬赏（对应后端 BountyView），status 取值 OPEN / AWARDED / EXPIRED。 */
export interface BountyView {
  id: number; questionId: number; sponsorId: number; sponsorName: string; points: number;
  status: 'OPEN' | 'AWARDED' | 'EXPIRED'; createdAt: string; expiresAt: string;
  winnerId?: number; answerId?: number;
}
