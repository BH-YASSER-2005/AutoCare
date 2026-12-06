# AutoCare: defence guide

## Open and build
1. Android Studio > Open > the `AutoCare` folder. Gradle JDK: 17 or 21.
2. Let Gradle sync (internet needed the first time), install SDK 35 if asked.
3. Run, or Build > Build APK(s). APK: `app/build/outputs/apk/debug/app-debug.apk`.

## Data flow
Activity -> ViewModel -> Repository -> DAO -> Room (SQLite).
The result comes back as LiveData, so the screen refreshes by itself after any write.

## Packages (tn.isim.autocare)
| Package | Classes | Role |
|---|---|---|
| data.entity | Vehicle, Intervention | The 2 tables, 1-N, foreign key with CASCADE |
| data.model | VehicleSummary | Query result with totals (not a table) |
| data.dao | AutoCareDao | SQL queries, parameterized search and sort |
| data.database | AppDatabase | Room singleton |
| data.repository | AutoCareRepository | Writes on a background thread |
| viewmodel | VehicleList-, Vehicle-, InterventionViewModel | Survive rotation, expose LiveData |
| ui | 6 Activities, 2 Adapters, Labels | Screens |
| util | Money, CostCalculator, InputValidator, Prefs, IntentHelper | Logic and helpers |

## Accounts (step 1)
Splash -> (session saved?) Home, else Welcome -> Sign up / Login -> Home. Logout is in Settings.
- `AuthRepository`: accounts and session in SharedPreferences, so Room keeps exactly 2 entities.
- `PasswordHasher`: salted PBKDF2; the password is never stored.
- `AuthViewModel`: hashing runs off the main thread and survives rotation.
- Limits: accounts are local (no server, no password reset); all accounts on a phone see the same vehicles.
- Test: sign up; close and reopen (still logged in); log out; wrong password; same email twice.

## Maintenance (step 2)
- Database version 2 with a **migration** (`AppDatabase.MIGRATION_1_2`): existing data is kept.
- Still exactly 2 entities. `Vehicle.ownerEmail` links a vehicle to its user; `Intervention.vehicleId` links it to its vehicle, so every intervention belongs to the right user.
- The vehicle list query is parameterized by owner, so each user only sees their own vehicles.
- `Intervention` has: type, date, mileage, cost, description (`notes`), optional garage (name, phone), diagnostic `result`.
- `InterventionTypes` maps the 8 types to 5 categories (oil, repairs and parts, maintenance, diagnostic, other) used by the filter chips and the statistics.
- `CostCalculator.totalsByCategory` gives the cost per category (progress bars).
- Test: add one intervention of each type; filter by chip; check total, average and bars; add a diagnostic with a result; call and share; rotate the phone.

## Likely questions
- **Why a migration?** The schema changed; without it Room would crash or erase the data.
- **How is an intervention linked to a user?** intervention -> vehicleId -> vehicle.ownerEmail.
- **Why a ViewModel?** It survives rotation and holds no reference to the Activity.
- **Why a Repository?** The UI does not know where data comes from; threading is in one place.
- **Why not write on the main thread?** The UI would freeze; Room forbids it by default.
- **What does CASCADE do?** Deleting a vehicle deletes its interventions.
- **Why @Update and not REPLACE?** REPLACE deletes then inserts, which would trigger the cascade.
- **areItemsTheSame vs areContentsTheSame?** Same row (id) vs same displayed values.
- **Why ListAdapter?** It computes differences in the background; no notifyDataSetChanged().
- **switchMap?** Each new search/sort value replaces the observed query.
- **How is rotation handled?** Views with an id restore their text; the date and the `loaded` flag go in onSaveInstanceState.
- **Why finish() in Splash?** So Back does not return to it.
- **apply() vs commit()?** apply() writes asynchronously.
- **ACTION_DIAL vs ACTION_CALL?** DIAL needs no permission; the user confirms the call.
- **Why long millimes?** double cannot represent decimal money exactly.
- **Why does mileage change after an intervention?** raiseMileage() raises it, never lowers it, in the same transaction.

## Calculation test set
Costs 85.500, 120.000, 40.250 give total **245.750** and average **81.917** TND.

## Manual test checklist
- [ ] Add, edit, delete a vehicle; data stays after restarting the app
- [ ] Add, edit, delete an intervention; total and mileage update
- [ ] Save empty forms, year 1800, cost "." : errors, no crash
- [ ] Rotate on every screen while typing
- [ ] Call with and without a phone number; share
- [ ] Phone language French then English
- [ ] Dark theme, sort order and name survive a restart
- [ ] Search with no match shows "No result"
