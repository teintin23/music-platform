#!/usr/bin/env bash
# =============================================================================
# Sprint 0 — dựng skeleton monorepo Music Streaming Platform.  [SHARED]
#
#   ./setup.sh               # tạo cây thư mục + commit + push lên origin/main
#   ./setup.sh --no-push     # tạo + commit, không push
#   ./setup.sh --no-commit   # chỉ tạo thư mục (an toàn để chạy lại bất cứ lúc nào)
#
# Windows: chạy trong Git Bash. Script idempotent: chạy lại không ghi đè file có sẵn.
# =============================================================================
set -euo pipefail

DO_COMMIT=1
DO_PUSH=1
for arg in "$@"; do
  case "$arg" in
    --no-push)   DO_PUSH=0 ;;
    --no-commit) DO_COMMIT=0; DO_PUSH=0 ;;
    -h|--help)   sed -n '2,10p' "$0"; exit 0 ;;
    *) echo "Unknown option: $arg" >&2; exit 2 ;;
  esac
done

ROOT="$(git rev-parse --show-toplevel 2>/dev/null)" || { echo "✗ Chạy script bên trong git repo." >&2; exit 1; }
cd "$ROOT"

# ---------------------------------------------------------------------------
# 1. Cây thư mục. Thư mục nào rỗng sẽ được thêm .gitkeep để git theo dõi.
#    Owner của từng thư mục: xem AGENTS.md §3.
# ---------------------------------------------------------------------------
BE="backend/src/main/java/com/musicplatform"
BE_TEST="backend/src/test/java/com/musicplatform"
FE="frontend/src"

DIRS=(
  # --- docs ---
  docs/api
  docs/adr
  docs/sprints
  docs/spec
  docs/conventions
  tools/seed

  # --- database ---
  database/seed

  # --- docker ---
  docker/pgadmin

  # --- backend: SHARED ---
  "$BE/common/config"
  "$BE/common/exception"
  "$BE/common/dto"
  "$BE/common/util"
  backend/src/main/resources
  backend/src/test/resources

  # --- backend: Hoàng Anh ---
  "$BE/security"
  "$BE/auth/controller"   "$BE/auth/service"   "$BE/auth/dto"
  "$BE/user/api"          "$BE/user/controller" "$BE/user/service" "$BE/user/repository" "$BE/user/entity" "$BE/user/dto"
  "$BE/library/controller" "$BE/library/service" "$BE/library/repository" "$BE/library/entity" "$BE/library/dto"
  "$BE/admin/controller"  "$BE/admin/service"  "$BE/admin/dto"

  # --- backend: Linh ---
  "$BE/catalog/api"       "$BE/catalog/controller" "$BE/catalog/service" "$BE/catalog/repository" "$BE/catalog/entity" "$BE/catalog/dto"
  "$BE/storage/config"    "$BE/storage/service"
  "$BE/search/controller" "$BE/search/service" "$BE/search/dto"

  # --- backend: Tuấn Anh ---
  "$BE/playback/api"      "$BE/playback/controller" "$BE/playback/service" "$BE/playback/repository" "$BE/playback/entity" "$BE/playback/dto"
  "$BE/chart/controller"  "$BE/chart/service"  "$BE/chart/repository" "$BE/chart/entity" "$BE/chart/dto" "$BE/chart/scheduler"
  "$BE/stats/controller"  "$BE/stats/service"  "$BE/stats/repository" "$BE/stats/dto"

  # --- backend tests (mỗi người chỉ viết test trong module của mình) ---
  "$BE_TEST/auth" "$BE_TEST/user" "$BE_TEST/library" "$BE_TEST/admin"
  "$BE_TEST/catalog" "$BE_TEST/storage" "$BE_TEST/search"
  "$BE_TEST/playback" "$BE_TEST/chart" "$BE_TEST/stats"

  # --- frontend: app router ---
  "$FE/app/(auth)/login"                      # Hoàng Anh
  "$FE/app/(auth)/register"                   # Hoàng Anh
  "$FE/app/(main)/account"                    # Hoàng Anh
  "$FE/app/(main)/library/liked"              # Hoàng Anh
  "$FE/app/(main)/library/following"          # Hoàng Anh
  "$FE/app/(main)/playlists/[playlistId]"     # Hoàng Anh
  "$FE/app/admin/catalog"                     # Hoàng Anh
  "$FE/app/admin/genres"                      # Hoàng Anh
  "$FE/app/(main)/search"                     # Linh
  "$FE/app/(main)/genres/[genreId]"           # Linh
  "$FE/app/(main)/artists/[artistId]"         # Linh
  "$FE/app/(main)/albums/[albumId]"           # Linh
  "$FE/app/studio/songs"                      # Linh
  "$FE/app/studio/albums"                     # Linh
  "$FE/app/(main)/charts"                     # Tuấn Anh
  "$FE/app/(main)/stats"                      # Tuấn Anh
  "$FE/app/studio/analytics"                  # Tuấn Anh
  "$FE/app/admin/dashboard"                   # Hoàng Anh (UI) — API stats: Tuấn Anh

  # --- frontend: components ---
  "$FE/components/ui"  "$FE/components/layout"                                  # SHARED
  "$FE/components/auth" "$FE/components/library" "$FE/components/admin"          # Hoàng Anh
  "$FE/components/catalog" "$FE/components/search" "$FE/components/studio"       # Linh
  "$FE/components/player" "$FE/components/charts" "$FE/components/stats"         # Tuấn Anh

  # --- frontend: services / types / hooks / lib / providers (owner theo tên file) ---
  "$FE/services"
  "$FE/types"
  "$FE/hooks"
  "$FE/lib"
  "$FE/providers"
  frontend/public
)

created=0
for d in "${DIRS[@]}"; do
  if [ ! -d "$d" ]; then
    mkdir -p "$d"
    created=$((created + 1))
  fi
  # .gitkeep chỉ khi thư mục rỗng (không ghi đè, không thêm vào thư mục đã có file)
  if [ -z "$(ls -A "$d")" ]; then
    : > "$d/.gitkeep"
  fi
done
echo "✓ Cây thư mục: $created thư mục mới, ${#DIRS[@]} thư mục được kiểm tra."

# ---------------------------------------------------------------------------
# 2. Kiểm tra các file nền tảng (Sprint 0) đã có mặt.
# ---------------------------------------------------------------------------
REQUIRED=(
  AGENTS.md CLAUDE.md README.md
  .gitignore .gitattributes .editorconfig .env.example
  docker-compose.yml docker/pgadmin/servers.json
  database/init.sql database/seed.sql
  .github/CODEOWNERS .github/pull_request_template.md
  backend/pom.xml backend/mvnw backend/src/main/resources/application.yml
  frontend/package.json frontend/AGENTS.md
)
missing=0
for f in "${REQUIRED[@]}"; do
  [ -f "$f" ] || { echo "✗ Thiếu file: $f" >&2; missing=1; }
done
[ "$missing" -eq 0 ] || { echo "Hãy pull bản mới nhất của nhánh main rồi chạy lại." >&2; exit 1; }
echo "✓ File cấu hình nền tảng đầy đủ."

[ "$DO_COMMIT" -eq 1 ] || { echo "→ --no-commit: dừng ở đây."; exit 0; }

# ---------------------------------------------------------------------------
# 3. Commit lên main (chỉ các đường dẫn của scaffold, không đụng file khác).
# ---------------------------------------------------------------------------
branch="$(git rev-parse --abbrev-ref HEAD)"
if [ "$branch" != "main" ]; then
  echo "✗ Đang ở nhánh '$branch'. Sprint 0 scaffold phải commit trên main: git switch main" >&2
  exit 1
fi

SCAFFOLD_PATHS=(
  AGENTS.md CLAUDE.md README.md setup.sh
  .gitignore .gitattributes .editorconfig .env.example
  docker-compose.yml docker database docs .github backend frontend tools
)

git add --all -- "${SCAFFOLD_PATHS[@]}"
# mvnw / setup.sh phải có quyền thực thi trên macOS/Linux (Windows không lưu exec bit)
git update-index --chmod=+x setup.sh backend/mvnw

if git diff --cached --quiet -- "${SCAFFOLD_PATHS[@]}"; then
  echo "✓ Không có thay đổi mới để commit."
else
  git commit -m "chore(sprint-0): scaffold monorepo (backend, frontend, database, docker, AGENTS.md)" \
    -- "${SCAFFOLD_PATHS[@]}"
  echo "✓ Đã commit."
fi

[ "$DO_PUSH" -eq 1 ] || { echo "→ --no-push: chưa push. Push sau bằng: git push origin main"; exit 0; }

git pull --rebase --autostash origin main
git push origin main
echo "✓ Đã push lên origin/main. Các thành viên chạy: git pull origin main"
