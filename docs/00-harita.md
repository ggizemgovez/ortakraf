---
aliases:
  - "Dokümantasyon haritası"
  - "Harita"
tags:
  - ortakraf
  - harita
---

# OrtakRaf Dokümantasyon Haritası

CSE305 Software Engineering dönem projesi: **OrtakRaf – A Library of Things for Turkish Neighbourhoods**. Bütün dokümanlar bu nottan açılır.

> [!important] Değişmeyecek kararlar
> - Platform: **Web**. İleride mobil uygulama eklenebilir, bu yüzden önce REST API yazılır.
> - Süreç modeli: **Agile**
> - Ajanlı yapı: **Evet**. AssistantAgent öneri yapar ve iade hatırlatması gönderir.
> - Ekip: **Bireysel**. Bütün roller ve task'ler Gizem'e atanır.
> - Her doküman A#1'deki domain modelin **15 sınıfıyla** tutarlı olmalıdır.

## Proje aşamaları

Takvim ödev tarihlerine göre değil, projenin kendi mantığına göre ilerler.

| Aşama | İçerik | Ödev karşılığı | Durum |
|-------|--------|----------------|-------|
| Analiz | Problem tanımı ve domain model | A#1 | ✅ tamam |
| Planlama | Temalar, epic'ler, story'ler, backlog, sprint planı, PSI, MVP, Trello | A#2 | ✅ tamam |
| Sprint 1 | Proje iskeleti, kayıt / giriş, katalog → [[12-a3-sprint1]] | A#3 (Option B) | ⏳ devam |
| Sprint 2–5 | MVP, yönetim, depozito, ajan, bağış | – | ⏳ bekliyor |

Kaynaklar: [[231805075-22e61d6fc806499e41ba9158bdbd4b71d7926e01.pdf|A#1 raporu]] · [[CSE305-170-62027-1437340.pdf|A#3 yönergesi]] · [[98-ders-kaynaklari|Ders slaytları]] · [[OrtakRaf_A2_Agile_Planning_v1.0.pdf|A#2 raporu]]

## Dokümanlar

![[dokumanlar.base#Dokümanlar]]

Bu tablo [[dokumanlar.base]] dosyasından gelir. Her dokümanın `durum` alanını kendisi okur, elle güncellemen gerekmez.
- **Pano** görünümünde kartlar `bekliyor`, `devam` ve `tamam` sütunlarında durur. Bir kartı başka sütuna sürüklersen o dokümanın `durum` alanı değişir.
- **Bekleyenler** görünümü yalnızca bitmemiş dokümanları gösterir.

## Çalışma sırası (A#2)

1. [[01-hazirlik-ve-roller]]
2. [[02-temalar]]
3. [[03-epikler]]
4. [[04-user-storyler]]
5. [[06-product-backlog]]
6. [[07-sprint-planlama]]
7. [[08-psi]]
8. [[09-mvp]]
9. [[05-tasklar]]
10. [[10-trello]]
11. [[11-a2-rapor]]

## Çalışma kuralları

- Her dokümanda bir "Alınacak kararlar" listesi var. Bir karar alınınca kutusu işaretlenir ve karar, gerekçesiyle birlikte aynı dokümanın "Kararlar" bölümüne yazılır.
- Alınan her karar için [[99-karar-gunlugu]] dosyasına tarihli bir satır eklenir.
- `durum` alanı üç değerden birini alır: `bekliyor` (başlanmadı), `devam` (üzerinde çalışılıyor), `tamam` (bitti).
