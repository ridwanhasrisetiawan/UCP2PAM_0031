#!/usr/bin/env bash
# Commit bertahap untuk project TernakKU (syarat UCP 2: minimal 15 commit di branch main).
# Jalankan dari root project:  bash docs/commit-plan.sh
set -u

K="app/src/main/java/com/example/ternakku"

commit() {
  local msg="$1"; shift
  git add -- "$@" 2>/dev/null
  if git diff --cached --quiet; then
    echo "lewati: $msg"
    return
  fi
  git commit -q -m "$msg" && echo "OK  $msg"
}

commit "chore: inisialisasi project Android TernakKU" \
  .gitignore settings.gradle.kts build.gradle.kts gradle.properties gradle \
  app/build.gradle.kts app/src/main/AndroidManifest.xml app/src/main/res

commit "feat(theme): palet warna, tipografi, dan shape TernakKU" \
  "$K/ui/theme/Color.kt" "$K/ui/theme/Type.kt" "$K/ui/theme/Theme.kt"

commit "feat(util): formatter Rupiah dan parser harga" \
  "$K/util/Formatter.kt"

commit "feat(model): data class request/response API auth dan hewan" \
  "$K/data/model/Models.kt"

commit "feat(network): definisi endpoint Retrofit auth dan CRUDS hewan" \
  "$K/data/remote/ApiService.kt"

commit "feat(network): TokenHolder dan ApiClient dengan interceptor JWT" \
  "$K/data/remote/TokenHolder.kt" "$K/data/remote/ApiClient.kt"

commit "feat(network): ApiResult dan mapping pesan error backend" \
  "$K/data/remote/ApiResult.kt"

commit "feat(local): SessionManager DataStore untuk menyimpan dan memulihkan token" \
  "$K/data/local/SessionManager.kt"

commit "feat(repo): AuthRepository untuk login, register, dan logout" \
  "$K/data/repository/AuthRepository.kt"

commit "feat(repo): HewanRepository untuk operasi CRUDS katalog ternak" \
  "$K/data/repository/HewanRepository.kt"

commit "feat(viewmodel): AuthViewModel dengan state login dan register" \
  "$K/viewmodel/AuthViewModel.kt"

commit "feat(viewmodel): HewanViewModel untuk daftar, pencarian, dan hapus" \
  "$K/viewmodel/HewanViewModel.kt"

commit "feat(viewmodel): HewanFormViewModel untuk tambah dan ubah data" \
  "$K/viewmodel/HewanFormViewModel.kt"

commit "feat(ui): komponen desain reusable (gradien, kartu, badge, statistik)" \
  "$K/ui/components/AppComponents.kt" "$K/ui/components/SystemBars.kt"

commit "feat(ui): layar login bergradien dengan animasi masuk" \
  "$K/ui/view/auth/LoginScreen.kt"

commit "feat(ui): layar registrasi akun" \
  "$K/ui/view/auth/RegisterScreen.kt"

commit "feat(ui): daftar katalog ternak dengan statistik dan pencarian" \
  "$K/ui/view/hewan/HewanListScreen.kt"

commit "feat(ui): form tambah/ubah hewan dengan pratinjau harga dan status" \
  "$K/ui/view/hewan/HewanFormScreen.kt"

commit "feat(nav): Navigation Compose, splash, MainActivity, dan ServiceLocator" \
  "$K/ui/navigation/Routes.kt" "$K/ui/navigation/AppNavHost.kt" \
  "$K/MainActivity.kt" "$K/ServiceLocator.kt"

commit "docs: README dan tangkapan layar aplikasi" \
  README.md docs

echo
echo "Total commit branch main: $(git rev-list --count HEAD)"
