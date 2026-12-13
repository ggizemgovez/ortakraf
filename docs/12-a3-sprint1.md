---
aliases:
  - "A3 Sprint 1"
  - "Sprint 1"
tags:
  - ortakraf
  - a3
ozet: "Sprint 1: hedef, backlog, task'ler, Trello takibi, çalışan artım, review ve retrospektif"
odev: A3
durum: devam
---

# Assignment 3: Sprint 1 (Option B, Agile)

A#3, A#2'deki planın ilk sprintinin gerçekten yapılmasıdır. Belgelerin yanında **çalışan bir yazılım** isteniyor.

Harita: [[00-harita]] · Plan: [[07-sprint-planlama]] · Task'ler: [[05-tasklar]] · Trello: [[10-trello]] · Yönerge: [[CSE305-170-62027-1437340.pdf|A#3 yönergesi]]

## Yönergenin istedikleri (Option B)

| İstenen | Kaynağı | Durum |
|---------|---------|-------|
| **Sprint goal** | A#2 Sprint 1 hedefi | hazır |
| **Sprint backlog** (story'ler + kabul kriterleri + puanlar) | A#2: US-08, 09, 10, 01, 02, 03, 04 = 17 SP | hazır |
| **Tasks** (story'lere bölünmüş, kişilere atanmış) | A#2: 31 task, 44 saat, hepsi Gizem | hazır |
| **Trello tracking** (To Do / In Progress / Done güncel, ekran görüntüleri) | Pano kuruldu | sprint boyunca yapılacak |
| **Working increment** (çalışan artım) | Kod | yapılacak |
| **Sprint review** (ne tamamlandı) | Sprint sonunda | yapılacak |
| **Retrospective** (neyi iyileştireceğim) | Sprint sonunda | yapılacak |

## Sprint 1 hedefi

> Set up the project and let members register, log in and browse the catalogue.

PSI: Bir ziyaretçi kayıt olur, giriş yapar, kataloğu kategori filtresi, arama ve eşya detaylarıyla gezer. Görevliler de giriş yapabilir.

## Geliştirme ortamı (2026-12-14 kuruldu)

| Araç | Sürüm | Not |
|------|-------|-----|
| Eclipse Temurin JDK | 21.0.13 LTS | `JAVA_HOME` ayarlı |
| Maven | – | Maven Wrapper (`mvnw`) projeyle gelir |
| Node.js / npm | 26.15.0 / 11.21.3 | React + Vite için |
| Git | 2.56.1 | |
| PostgreSQL | 17.12 | Windows servisi `postgresql-x64-17`, port 5432, UTF8, locale `tr-TR` |
| VS Code | – | Editör |

> [!info] PostgreSQL notları
> - Süper kullanıcı şifresi proje kökündeki `.env.local` dosyasında (Git'e girmez, `.gitignore`'da).
> - Türkçe Windows'ta varsayılan locale adı ("Turkish_Türkiye.1254") ASCII olmadığı için initdb hata verdi; kurulum `--locale tr-TR` ile yapıldı.
> - Planda (T-00.3) Docker Compose vardı; Docker Desktop yerine PostgreSQL doğrudan kuruldu (daha hafif, WSL2 ve yeniden başlatma gerektirmez).

## Yapılacaklar

### 0. Ortam
- [x] Eksik araçları kur: JDK 21, Node.js LTS, Git, PostgreSQL 17 (2026-12-14)
- [ ] Trello: Sprint 1 kartlarını "To Do"ya taşı (sprint başlangıcı)

### 1. Kod (Sprint 1 task'leri, bkz. [[05-tasklar]])
- [ ] T-00 Teknik kurulum: Git deposu, Spring Boot, veritabanı, React, seed data, CI
- [ ] US-08 Register
- [ ] US-09 Member login
- [ ] US-10 Employee login
- [ ] US-01 Browse items
- [ ] US-02 Filter by category
- [ ] US-03 Search by name
- [ ] US-04 View item details

Her story için: kart **In Progress** → kod + JUnit testleri → kabul kriterleri kontrolü → kart **Done**. Her gün kartlara daily scrum yorumu yazılır.

### 2. Kanıt
- [ ] Trello ekran görüntüleri: sprint başı, sprint ortası, sprint sonu
- [ ] Çalışan uygulamanın ekran görüntüleri (demo senaryosu: Ayşe kayıt olur, giriş yapar, "Tools" filtreler, "Bosch Drill"i açar)
- [ ] `mvn test` sonucu (geçen testler)
- [ ] Burndown chart: gerçek kalan saatler, ideal çizgiyle birlikte

### 3. Rapor (A#3)
- [ ] Sprint goal, sprint backlog, tasks
- [ ] Trello tracking (ekran görüntüleri)
- [ ] Working increment (ekran görüntüleri, nasıl çalıştırılır)
- [ ] Sprint review: biten / bitmeyen işler, gerçek velocity
- [ ] Retrospective: iyi gidenler, iyileştirilecekler, aksiyonlar

> [!warning] Dürüstlük kuralı
> Sprint review, burndown ve Trello yalnızca gerçekten yapılan işi gösterir. Planlanan tarih 09.12–15.12.2026 idi; geliştirme 14.12.2026'da başladı. Raporda gerçek tarih ve gerçek ilerleme yazılır.

## Kararlar

| Karar | Gerekçe |
|-------|---------|
| A#3 için Option B (Agile Sprint#1) | A#3 yönergesi A#2'deki süreç modeline bağlı; A#2 Agile |
| PostgreSQL Docker yerine doğrudan kuruldu (T-00.3 değişti) | Docker Desktop ağır, WSL2 ve yeniden başlatma ister; sprint içinde planın uyarlanması retrospektifte anlatılacak |
