// Owner: Tuan Anh · Contract: docs/api/stats.md
import type { ArtistSummary, GenreDto, SongSummary } from "@/types/catalog";
import type { UserSummary } from "@/types/user";
import type { PlayHistoryItem } from "@/types/playback";

export type StatsPeriod = "last_7_days" | "last_30_days" | "current_month" | "all_time";
export type Granularity = "day" | "week" | "month";

export interface RankedSong { song: SongSummary; streams: number; }
export interface RankedArtist { artist: ArtistSummary; streams: number; }
export interface RankedGenre { genre: GenreDto; streams: number; }

export interface ListenerSummary {
  period: StatsPeriod;
  totalStreams: number;
  totalListeningSec: number;
  topSongs: RankedSong[];
  topArtists: RankedArtist[];
  topGenres: RankedGenre[];
  listenerChartRank: number | null;
}

export interface TimeBucket { bucket: string; seconds: number; }

export interface ArtistOverview {
  period: StatsPeriod;
  totalStreams: number;
  monthlyListeners: number;
  followerCount: number;
  newFollowers7d: number;
  newFollowers30d: number;
  chartPositions: { type: "song" | "artist"; period: string; rank: number; song?: SongSummary }[];
}

export interface ArtistSongStat {
  song: SongSummary;
  streams: number;
  previousStreams: number;
  rank: number;
  previousRank: number | null;
}

export interface HourBucket { hour: number; streams: number; }
export interface FollowerItem { user: UserSummary; followedTime: string; }

export interface AdminOverview {
  totalSongs: number;
  totalUsers: number;
  totalArtists: number;
  streamsToday: number;
}

export interface DayBucket { date: string; streams: number; }

export interface ArtistFollowerStat {
  artist: ArtistSummary;
  followerCount: number;
  newFollowers7d: number;
  newFollowers30d: number;
}

export interface TopSongAdmin {
  song: SongSummary;
  streams: number;
  listeners: number;
  totalListeningSec: number;
}

export interface RecentPlay {
  playId: number;
  startedTime: string;
  secondListened: number;
  isStream: boolean;
  song: SongSummary;
  user: UserSummary;
}

export type { PlayHistoryItem };
