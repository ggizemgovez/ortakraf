---
aliases:
  - "MVP"
tags:
  - ortakraf
  - a2
ozet: "İlk kullanılabilir sürüm: 12 Must story, Sprint 2 sonu"
odev: A2
durum: devam
---

# MVP – Minimum Viable Product

MVP, ödünç döngüsünü uçtan uca çalıştıran en küçük sürümdür.

Harita: [[00-harita]] · PSI: [[08-psi]] · Sprintler: [[07-sprint-planlama]]

## Alınacak kararlar

- [x] MVP kapsamı → **12 Must story (37 puan)**
- [x] MVP'nin bitiş zamanı → **Sprint 2 sonu (22.12.2026)**
- [ ] Gizem onaylayacak

## MVP (rapora girecek metin)

**Goal:** Prove the core idea of OrtakRaf: a neighbour can borrow an object from a municipal branch instead of buying it, and give it back.

**Flow:** Register → Log in → Browse catalogue → Reserve → Check out (condition report) → Return (condition report)

**Included stories (all "Must"):** US-01, US-02, US-03, US-04, US-08, US-09, US-10, US-13, US-14, US-15, US-16, US-17

**Deployment:** The MVP has just the core features needed to deploy the product, and no more. It will first be deployed to a subset of users: a pilot at the two branches of Efeler Municipality.

**Seed data:** One municipality (Efeler), two branches, five categories and about 20 items are loaded at start-up, so admin screens (US-05, US-07) are not needed for the MVP.

**Success criteria:**
- A member can complete the whole flow without help in under 5 minutes.
- No item can be reserved twice for the same dates.
- Every loan has a checkout and a return condition report.

## MVP'ye girmeyenler

| Feature | Why not in MVP | When |
|---------|----------------|------|
| Item and branch admin screens | Seed data is enough to test the borrowing cycle | S3 |
| Deposit and late fee | Important, but the cycle works without them | S3 |
| Assistant Agent (reminders, recommendations) | Needs real loan history first | S4 |
| Donation, trust score | Nice to have | S5 |
| Real e-Devlet integration, online payment, mobile app | External services and a new platform; out of scope this term | Won't |

## Kararlar

_Onay bekleniyor._
