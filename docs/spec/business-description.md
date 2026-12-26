# Business description — Muzique (Group 5)

> Latest version, kept in step with the EERD ([`docs/ERD.drawio`](../ERD.drawio)) and the schema ([`database/init.sql`](../../database/init.sql)).
> It replaces section 2 of the [Project Proposal](../Project%20Proposal%20-%20Group%205.pdf). Rule numbers refer to [`business-rules.md`](business-rules.md).
> What changed since the proposal is listed at the end.

Muzique is a music streaming web app with three roles. **Listeners** search and play songs, keep playlists and liked songs, and follow artists. **Artists** are listeners who also publish short songs (15 to 30 seconds) and follow how they perform. The **admin** moderates the catalogue and watches platform-wide figures. Every night the system turns the day's listening into top 10 charts.

## 1. Registration

Minh and Mai each register with a username, an email and a password. Username and email must be unique across all accounts, and the password is never stored, only its hash (Rules 2, 3). The system records when each account was created. Every new account is a **listener** account.

Mai wants to release her own music, so she creates an **artist profile** from the same account by choosing a stage name. She does not need a second account: the profile belongs to her account and her account has exactly one profile (Rule 4). From now on Mai is both a listener and an artist.

Admin accounts are created by the platform, not through registration. An account is either a listener or an admin, never both, and an admin can never have an artist profile (Rule 1).

## 2. Publishing songs and albums

Mai opens her artist workspace and uploads her single "Late Bus". She gives it a title, uploads the MP3 file (the system stores where the file is kept and its length in seconds, which must be 15 to 30), and picks two genres, "Pop" and "Indie". A song needs at least one genre and may have several (Rule 5).

She credits Tùng, another artist, on the song. Mai, who uploads it, is the **main** artist; Tùng is **featured**. Every song has exactly one main artist and may have any number of featured artists (Rules 8, 9).

"Late Bus" is not part of any album, so it is a single (Rule 6). Later Mai creates an album "City Lights" and uploads two more songs into it. An album belongs to exactly one artist, the one who created it, and a song is in at most one album (Rules 6, 7). Mai can edit the details of her songs and albums at any time.

The system records the publish time of every song (Rule 10). As soon as a song is uploaded it appears in the catalogue, in search results and under "Newest releases".

## 3. Searching and browsing

Minh types "late bus" into the search bar. The system lists matching songs, artists and albums. He can also browse without searching: by genre, by artist, by newest releases, or straight from the charts. Opening an album shows its track list; opening an artist shows the artist's profile, songs and albums. Items removed by the admin never appear (section 9).

## 4. Playing a song

Minh plays "Late Bus". He can pause and resume it, or skip to the next song in the queue. Pausing does not end the play.

Every time playback **stops**, because the song finished, Minh skipped, chose another song or closed the app, the system records one **play**: who listened, which song, when playback started and how many seconds he heard (Rule 12). The seconds heard are between 0 and 30 and never more than the song's length.

A play of at least 15 seconds is a **stream**. Shorter plays stay in Minh's listening history but do not count as streams in charts or statistics (Rule 13). Whether a play is a stream is not stored; it is worked out from the seconds heard.

Minh plays "Late Bus" again that evening. That is a new play, recorded separately (Rule 14). Two plays by the same listener of the same song always differ in their start time, so **listener, song and start time together identify a play**; the system needs no separate play number. Plays by Mai of her own songs count as streams like anyone else's (Rule 27).

## 5. Liking songs and building playlists

Minh clicks "Like" on "Late Bus". The song goes into his **Liked Songs** with the time he liked it. Liked Songs is kept separate from playlists (Rule 17). Clicking again unlikes the song and removes it from Liked Songs.

Minh creates a playlist "Rainy days". A playlist has a name, is **private** unless its creator makes it public, records when it was created, and belongs to exactly one user (Rule 15). He adds songs; the system records when each song was added and its position in the playlist. A song can appear at most once in a playlist (Rule 16). He removes a few songs and drags the rest into a new order. Later he makes the playlist **public**, so other users can open it. He can rename or delete his playlists whenever he likes.

## 6. Following an artist

Minh opens Mai's artist page and clicks "Follow". The system records when he followed her, and her follower count goes up by 1 at once. A week later he clicks "Unfollow": the follow is removed and the count drops by 1 (Rule 18). If he follows her again, a new follow time is recorded.

## 7. Updating the charts

Every day at 00:00 the system, not the admin, builds the charts (Rule 21): top 10 **songs**, top 10 **artists** and top 10 **listeners**, each for three periods: the **last 7 days**, the **current month** and **all time**. That is nine charts a day. Each chart records its type, its period and when it was generated.

Only streams count. A stream of a song with several credited artists counts for every one of them (Rule 22). For each position the chart keeps:

- the rank (1 to 10);
- total streams and total listening time in the period;
- for songs and artists, the number of distinct listeners;
- the time the entry reached its stream count;
- its rank in the previous chart of the same type and period, empty for a new entry.

Ties are broken as follows: songs and artists with more distinct listeners rank higher, then the one that reached its count earlier; listeners that reached their count earlier rank higher (Rule 23). Comparing each rank with the previous rank shows whether the entry went **up**, **down**, stayed **unchanged** or is a **new entry** (Rule 24). That movement is not stored; it is computed from the two ranks.

## 8. Viewing statistics

The next morning Minh opens his statistics page. He sees his listening history (newest first, filterable by date), his top songs, artists and genres for the period he picks, his listening time by day, week or month, and his place on the listener chart if he made the top 10.

Mai opens her artist analytics. She sees her total streams for all time or a chosen period; her songs ranked by streams and how each moved compared with the previous period; her **monthly listeners**, meaning the distinct listeners who streamed at least one of her songs in the last 30 days (Rule 25); her follower count and the new followers of the last 7 and 30 days, with the list of everyone who follows her; her streams by hour of day; and where she sits on the charts right now.

Listeners and artists see only their own figures (Rules 19, 26). The admin sees platform-wide figures (section 9).

## 9. Managing the catalogue

The admin's dashboard shows the number of songs, users and artists, streams today and streams per day, all the charts, and the follower figures of every artist with each artist's follower list (Rules 20, 26).

When a song, an album or an artist profile has inappropriate content, the admin **removes** it. The system records **which admin** removed it (Rule 28). A removed item is hidden from listeners: it no longer appears in search, browsing, albums, playlists, Liked Songs or new charts. It is not deleted, so play history and earlier charts stay correct. If a removal was a mistake, the admin restores the item and it becomes visible again.

The admin also fixes wrong song, album and artist details, and maintains the genre list. Genre names are unique, and a genre cannot be deleted while any song still uses it (Rule 11).

---

## How the story maps to the EERD and the schema

| Story | EERD | Table(s) |
|---|---|---|
| Accounts; listener or admin (1) | Entity **User**, disjoint total specialization into **Listener** / **Admin** by `role` | `app_user` |
| Artist profile on a listener account (1) | **Artist**, subclass of Listener; key inherited from User | `artist` (`artist_id` = `user_id`) |
| Genres (2) | **Genre**; M:N **BelongsTo** with Song | `genre`, `song_genre` |
| Songs, publish time (2) | **Song** | `song` |
| Main and featured credits (2) | M:N **Performs** (Artist–Song), attribute `credit_role` | `song_artist` |
| Albums; songs in an album (2) | **Album**; 1:N **Owns** (Artist–Album), 1:N **Contains** (Album–Song) | `album`, `song.album_id` |
| Plays and streams (4) | M:N **Plays** (Listener–Song), attributes `started_time`, `second_listened`, derived `is_stream` | `play`, key (`user_id`, `song_id`, `started_time`) |
| Liked Songs (5) | M:N **Likes** (Listener–Song), attribute `liked_time` | `liked_song` |
| Playlists and their songs (5) | **Playlist**; 1:N **Creates** (Listener–Playlist); M:N **Includes** (Playlist–Song), attributes `added_time`, `position` | `playlist`, `playlist_song` |
| Following (6) | M:N **Follows** (Listener–Artist), attribute `followed_time` | `follow` |
| Charts and positions (7) | **Chart**; M:N **RanksSong**, **RanksArtist**, **RanksListener**, derived `rank_change` | `chart`, `chart_song`, `chart_artist`, `chart_listener` |
| Removals by the admin (9) | 1:N **RemovesSong**, **RemovesAlbum**, **RemovesArtist** (Admin–item), no attributes | `removed_by` in `song`, `album`, `artist` (NULL = visible) |

Derived values are never stored: a play is a stream when `second_listened >= 15`; `rank_change` comes from `chart_rank` and `previous_rank`; an item is removed when `removed_by` is not NULL.

## Changes since the proposal

1. **A play is a relationship, not an entity.** The proposal had a Play entity with its own `play_id` and two 1:N relationships, Plays and PlayedIn. A play is now the M:N relationship **Plays** between Listener and Song. Its key is listener, song and start time, because one listener cannot start the same song twice at the same moment. Nobody looks a play up by number, so `play_id` was dropped ([ADR 0006](../adr/0006-play-relationship-and-removed-by-only.md)).
2. **A removal records only the admin.** The proposal recorded which admin removed an item and when. Only the admin is kept now: the Removes relationships have no attributes, and in the schema each becomes the foreign key `removed_by` on the removed item. The derived `is_removed` attribute is gone; "removed" means `removed_by` is not NULL.
