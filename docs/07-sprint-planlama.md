---
aliases:
  - "Sprint planlama"
tags:
  - ortakraf
  - a2
ozet: "5 haftalık sprint: hedefler, tarihler, puanlar, Definition of Done"
odev: A2
durum: devam
---

# Sprint Planning

Harita: [[00-harita]] · Backlog: [[06-product-backlog]] · Hazırlık: [[01-hazirlik-ve-roller]]

## Alınacak kararlar

- [x] Sprint sayısı → **5 sprint** (92 puan / yaklaşık 20 puan)
- [x] Sprint tarihleri → aşağıdaki tablo
- [x] Definition of Done → aşağıda
- [ ] Gizem onaylayacak

## Plan (rapora girecek tablo)

| Sprint | Dates | Sprint goal | Stories | Points |
|--------|-------|-------------|---------|--------|
| S1 | 09.12 – 15.12.2026 | Set up the project and let members register, log in and browse the catalogue. | US-08, 09, 10, 01, 02, 03, 04 | 17 |
| S2 | 16.12 – 22.12.2026 | Complete the borrowing cycle: reserve, check out and return an item. **(MVP)** | US-13, 14, 15, 16, 17 | 20 |
| S3 | 23.12 – 29.12.2026 | Let admins manage the collection and handle deposits and late fees. | US-05, 07, 11, 18, 19, 20 | 19 |
| S4 | 30.12.2026 – 05.01.2027 | Add the Assistant Agent: return reminders and personal recommendations. | US-26, 27, 24, 25 | 19 |
| S5 | 06.01 – 12.01.2027 | Add donations, trust score and remaining improvements. | US-12, 22, 23, 06, 21, 28 | 17 |
| | | | **Toplam** | **92** |

> [!note] Neden Sprint 1 yalnızca 17 puan?
> Sprint 1, proje iskeletinin kurulmasını da içeriyor: Spring Boot, React, PostgreSQL, Git ve Trello. Bu işler story puanına dahil değil, bu yüzden velocity'nin altında planlandı.

## Sprint ritüelleri (tek kişilik uyarlama)

- **Sprint planning:** sprintin ilk günü. Önce sprinte sığacak backlog öğeleri seçilir ve sprint hedefi belirlenir, sonra öğeler task'lere bölünür. Sonuç sprint backlog'dur.
- **Daily scrum:** en fazla 15 dakika. Üç soru cevaplanır: "Dün ne yaptım?", "Bugün ne yapacağım?", "Engel var mı?". Cevaplar Trello kartına yorum olarak yazılır.
- **Sprint review:** son gün. Biten ve bitmeyen işler gözden geçirilir, demo yapılır, sırada ne olacağına karar verilir.
- **Sprint retrospective:** son gün. Sprint değerlendirilir ve süreç iyileştirme adımları belirlenir.
- **Backlog refinement:** sprint boyunca. Product Owner story'leri, öncelikleri ve tahminleri günceller.
- **Sprint burndown chart:** kalan task saatleri her gün işlenir. Sprint 1 için ideal çizgi 44 saatten başlayıp günde yaklaşık 6,3 saat düşer.

> [!info] Scrum fazları (ders: Pregame / Game / Postgame)
> - **Pregame:** A#2 planlaması, yani proje tanımı, gereksinimlerin önceliklendirilmesi, yüksek seviye mimari
> - **Game:** 5 sprint
> - **Postgame:** sistem testi, dokümantasyon, final sürüm

## Definition of Done

Bir story, aşağıdakilerin hepsi sağlanınca "Done" sayılır:
1. Kod yazıldı ve `main` dalına birleştirildi
2. Kabul kriterlerinin hepsi sağlanıyor
3. Servis katmanı için JUnit testleri yazıldı ve geçiyor (`mvn test`)
4. Web arayüzünden elle denendi
5. Trello kartı **Done** listesinde

## Kararlar

| Karar | Gerekçe |
|-------|---------|
| 5 sprint | 92 puan, sprint başına yaklaşık 20 puan |
| Sprint 1: 09.12–15.12.2026, sprintler Çarşamba başlar | Sprint 1'in sonu, ilk çalışan artımın teslimiyle (15.12.2026) aynı gün |
| Önce Must, ajan Sprint 4'te | MVP, ödünç döngüsü olmadan anlamsız; ajan bu döngünün verisini (loan geçmişi) kullanıyor |
