---
aliases:
  - "User story'ler"
tags:
  - ortakraf
  - a2
ozet: "28 kullanıcı hikâyesi: kabul kriteri, puan, öncelik, sprint"
odev: A2
durum: devam
---

# User Stories

Harita: [[00-harita]] · Önceki: [[03-epikler]] · Sonraki: [[06-product-backlog]]

Story metinleri, rapor İngilizce olacağı için İngilizce yazıldı. Her story'de şunlar var: kabul kriterleri (Given / When / Then), puan (Fibonacci), öncelik (MoSCoW), planlandığı sprint ve ilgili A#1 sınıfları.

## Yapılacaklar

- [x] Her epic için 2–4 story yazıldı (toplam **28 story, 92 puan**)
- [x] Her story'ye kabul kriteri, puan, öncelik ve sınıf eklendi
- [x] INVEST kontrolü yapıldı (13 puanlık story yok; en büyük story 8 puan)
- [x] Ajan story'leri var (US-24 – US-28)
- [ ] Gizem gözden geçirip onaylayacak

> [!info] Kısaltmalar
> **P** = story point · **M / S / C** = Must / Should / Could · **Sx** = planlandığı sprint

---

## E1 – Item Catalogue (T1)

### US-01 Browse items · 3 P · Must · S1
As a **member**, I want to **browse the items of my home branch**, so that **I can see what I can borrow**.
- *Given* I am logged in, *when* I open the catalogue, *then* I see the items of my home branch with name, category and status.
- *Given* a branch has more than 20 items, *when* I scroll, *then* the items are shown page by page.
- Classes: Member, Branch, Item

### US-02 Filter by category · 2 P · Must · S1
As a **member**, I want to **filter items by category**, so that **I find what I need quickly**.
- *Given* I am on the catalogue, *when* I choose "Tools", *then* only items of the category "Tools" are listed.
- *Given* a filter is active, *when* I clear it, *then* all items are listed again.
- Classes: Item, Category

### US-03 Search by name · 2 P · Must · S1
As a **member**, I want to **search items by name**, so that **I can find a specific object**.
- *Given* the catalogue has a "Bosch Drill", *when* I search "drill", *then* the item is shown (case-insensitive).
- *Given* no item matches, *when* I search, *then* I see the message "No items found".
- Classes: Item

### US-04 View item details · 2 P · Must · S1
As a **member**, I want to **see the details of an item**, so that **I know its condition, deposit and availability before reserving**.
- *Given* I click an item, *then* I see its name, category, condition, deposit amount (₺), status and branch.
- *Given* the item is not available, *then* the "Reserve" button is disabled.
- Classes: Item, Branch, Category

## E2 – Branch & Category Management (T1)

### US-05 Manage items · 5 P · Should · S3
As a **municipality admin**, I want to **add, edit and retire items in a branch**, so that **the catalogue stays up to date**.
- *Given* I am logged in as admin, *when* I add an item with name, category, condition and deposit, *then* it appears in the branch catalogue as `AVAILABLE`.
- *Given* an item is `ON_LOAN`, *when* I try to retire it, *then* the system refuses; otherwise its status becomes `RETIRED`.
- Classes: Municipality, Branch, Item, Category

### US-06 Manage categories · 2 P · Could · S5
As a **municipality admin**, I want to **create and rename categories**, so that **items are grouped in a useful way**.
- *Given* I create the category "Camping", *then* it can be chosen when adding an item.
- *Given* a category still has items, *when* I try to delete it, *then* the system refuses.
- Classes: Category

### US-07 Manage branches · 3 P · Should · S3
As a **municipality admin**, I want to **manage branches with address, district and opening hours**, so that **members know where and when to pick up items**.
- *Given* I add a branch, *then* it belongs to my municipality and is listed for new members.
- *Given* I change opening hours, *then* members see the new hours on the item details.
- Classes: Municipality, Branch

## E3 – Registration & Login (T2)

### US-08 Register · 3 P · Must · S1
As a **visitor**, I want to **register with my full name, phone, e-mail and home branch**, so that **I can become a member**.
- *Given* valid data, *when* I submit the form, *then* a member account is created with trust score 50 and `identityVerified = false`.
- *Given* the e-mail is already used, *when* I submit, *then* I see an error.
- Classes: Member, Branch

### US-09 Member login · 3 P · Must · S1
As a **member**, I want to **log in with my e-mail and password**, so that **only I can use my account**.
- *Given* correct credentials, *when* I log in, *then* I receive a session token and see the catalogue.
- *Given* a wrong password, *when* I log in, *then* I see "Invalid e-mail or password".
- Classes: Member

### US-10 Employee login · 2 P · Must · S1
As an **employee**, I want to **log in with the employee role**, so that **I can use the branch desk screens**.
- *Given* an employee account, *when* I log in, *then* I see the desk menu (checkout, return).
- *Given* a member account, *when* it opens a desk page, *then* access is denied (403).
- Classes: Employee, Branch

## E4 – Identity & Trust Score (T2)

### US-11 Verify identity · 2 P · Should · S3
As an **employee**, I want to **mark a member's identity as verified after the e-Devlet check**, so that **only verified members can borrow**.
- *Given* an unverified member, *when* I confirm the check, *then* `identityVerified = true`.
- *Given* an unverified member, *when* checkout is attempted, *then* the system refuses.
- Classes: Employee, Member

### US-12 Trust score · 5 P · Could · S5
As a **member**, I want **my trust score to rise when I return items on time**, so that **good borrowers are rewarded**.
- *Given* an on-time return in good condition, *then* the score increases by 5 (max 100).
- *Given* a late return or a withheld deposit, *then* the score decreases by 10.
- Classes: Member, Loan

## E5 – Reservation (T3)

### US-13 Reserve an item · 5 P · Must · S2
As a **member**, I want to **reserve an available item for a date range**, so that **it waits for me at the branch**.
- *Given* the item is `AVAILABLE`, *when* I choose valid dates, *then* a Reservation with status `PENDING` is created.
- *Given* another reservation overlaps the dates, *when* I reserve, *then* I see a conflict error.
- *Given* the end date is before the start date, *then* the form is rejected.
- Classes: Member, Item, Reservation

### US-14 My reservations · 3 P · Must · S2
As a **member**, I want to **see and cancel my reservations**, so that **I can change my plans**.
- *Given* I have reservations, *when* I open "My reservations", *then* I see item, dates and status.
- *Given* a `PENDING` reservation, *when* I cancel it, *then* its status becomes `CANCELLED`.
- Classes: Member, Reservation

## E6 – Checkout & Return (T3)

### US-15 Checkout · 5 P · Must · S2
As an **employee**, I want to **hand out a reserved item and write a checkout condition report**, so that **the loan starts with a record of the item's state**.
- *Given* a `PENDING` reservation, *when* I confirm checkout, *then* an `ACTIVE` Loan is created (checkout date today, due date = reservation end), the reservation becomes `FULFILLED` and the item `ON_LOAN`.
- *Given* the checkout, *then* a ConditionReport with condition and notes is saved under my name.
- Classes: Employee, Reservation, Loan, Item, ConditionReport

### US-16 Return · 5 P · Must · S2
As an **employee**, I want to **take back an item and write a return condition report**, so that **the item becomes available again**.
- *Given* an `ACTIVE` loan, *when* I record the return, *then* the return date is set, the loan becomes `RETURNED` and the item `AVAILABLE`.
- *Given* the return, *then* a second ConditionReport is saved (a loan has at most 2).
- Classes: Employee, Loan, Item, ConditionReport

### US-17 My loans · 2 P · Must · S2
As a **member**, I want to **see my active loans and their due dates**, so that **I return items on time**.
- *Given* I have active loans, *when* I open "My loans", *then* I see item, due date and days left.
- *Given* a loan is overdue, *then* it is highlighted in red.
- Classes: Member, Loan

## E7 – Deposit & Late Fee (T3)

### US-18 Hold deposit · 3 P · Should · S3
As an **employee**, I want to **record the deposit at checkout**, so that **the item is secured**.
- *Given* a checkout, *then* a Deposit with the item's deposit amount and status `HELD` is linked to the loan.
- Classes: Loan, Deposit, Item

### US-19 Settle deposit · 3 P · Should · S3
As an **employee**, I want to **refund or withhold the deposit at return**, so that **damage is covered**.
- *Given* the item comes back in the same condition, *when* I settle, *then* the deposit becomes `REFUNDED`.
- *Given* the item is damaged, *when* I withhold, *then* the deposit becomes `WITHHELD` and a reason is required.
- Classes: Deposit, ConditionReport

### US-20 Late fee · 3 P · Should · S3
As the **system**, I want to **calculate a late fee automatically when a loan is returned late**, so that **members return items on time**.
- *Given* a return 3 days after the due date, *then* a LateFee of 3 × daily late-fee rate (set by the municipality) is created with `paid = false`.
- *Given* an on-time return, *then* no LateFee is created.
- Classes: Loan, LateFee

### US-21 Pay late fee · 2 P · Could · S5
As a **member**, I want to **see my unpaid late fees**, and as an **employee**, I want to **mark them as paid**, so that **fees are tracked**.
- *Given* an unpaid fee, *then* the member sees it on the profile page.
- *Given* the employee marks it paid, *then* `paid = true`.
- Classes: Member, Employee, LateFee

## E8 – Donation (T4)

### US-22 Offer donation · 3 P · Could · S5
As a **member**, I want to **offer one of my objects as a donation**, so that **my neighbours can use it**.
- *Given* I fill in name, category and condition, *when* I submit, *then* a Donation with today's date is created and waits for the branch.
- Classes: Member, Donation

### US-23 Accept donation · 3 P · Could · S5
As an **employee**, I want to **accept a donation and add it to the branch**, so that **the collection grows**.
- *Given* a waiting donation, *when* I accept it, *then* a new Item is created in my branch and linked to the donation.
- Classes: Employee, Donation, Item, Branch

## E9 – Personal Recommendations (T5, agentic)

### US-24 Agent recommends items · 8 P · Could · S4
As the **Assistant Agent**, I want to **recommend items to a member based on their loan history and branch**, so that **members discover useful objects**.
- *Given* a member with past loans, *when* the agent runs, *then* up to 3 Recommendations are created, each with a reason in Turkish.
- *Given* an item is not available, *then* it is not recommended.
- *Given* the AI service is unavailable, *then* the system falls back to "popular in your branch".
- Classes: AssistantAgent, Recommendation, Member, Item

### US-25 See recommendations · 3 P · Could · S4
As a **member**, I want to **see my recommendations on the home page**, so that **I can reserve them easily**.
- *Given* recommendations exist, *then* I see item and reason, with a "Reserve" link.
- *Given* I dismiss a recommendation, *then* it is no longer shown.
- Classes: Member, Recommendation

## E10 – Return Reminders (T5, agentic)

### US-26 Due-date reminder · 5 P · Should · S4
As the **Assistant Agent**, I want to **send a reminder one day before the due date**, so that **members return items on time**.
- *Given* a loan is due tomorrow, *when* the daily job runs, *then* a Reminder is sent by e-mail and saved with send date and channel.
- *Given* a reminder was already sent for that day, *then* no duplicate is sent.
- Classes: AssistantAgent, Reminder, Loan

### US-27 Overdue reminder · 3 P · Should · S4
As the **Assistant Agent**, I want to **remind members about overdue loans**, so that **items come back quickly**.
- *Given* a loan is overdue, *when* the daily job runs, *then* a polite reminder with the current late fee is sent.
- Classes: AssistantAgent, Reminder, Loan, LateFee

### US-28 Reminder channel · 2 P · Could · S5
As a **member**, I want to **choose my reminder channel (e-mail, SMS, WhatsApp)**, so that **I get reminders where I read them**.
- *Given* I choose SMS, *then* future reminders are saved with channel `SMS`.
- Classes: Member, Reminder

---

## Won't have (bu dönem yapılmayacak)

- Mobile app (React Native), web sürümünden sonra yapılacak
- Real e-Devlet integration (US-11'de görevli elle onaylıyor)
- Online payment of deposits and fees

## Kararlar

_Onay bekleniyor._
