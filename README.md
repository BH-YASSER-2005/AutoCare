# AutoCare

**AutoCare** is a native Android app (Java 17, XML) to manage the maintenance of your vehicles: add your cars, record every service, and keep track of mileage and expenses. The app is available in **French (default) and English** and follows the phone language.

> by bhz_yasser

Mini-project, L3 GLSI, ISIM Médenine (2026-27).

## Features

- **Accounts**: sign up, log in, persistent session and log out. Passwords are stored as salted PBKDF2 hashes, never in clear text.
- **Vehicles**: add, edit and delete several vehicles, with search and sorting (name, total cost, mileage).
- **Maintenance records**: oil change, brakes, tyres, battery, service, repair, diagnostic and other. Each record has a date, mileage, cost, description and an optional garage.
- **Diagnostics**: a result (Normal, To monitor, Critical) shown as a colored badge in the history.
- **History and statistics**: filter by category, total cost, average cost, latest service and spending per category.
- **Smart mileage**: the vehicle odometer follows its interventions, and mileage must stay consistent with the dates.
- **Garage and sharing**: call the garage and share a maintenance summary.
- **Data isolation**: each user only sees and edits their own vehicles and interventions.
- **Interface**: dark premium theme, optional dark mode, portrait and landscape layouts.

## Tech

| Area | Choice |
|---|---|
| Language | Java 17, XML, ViewBinding |
| Architecture | Activity, ViewModel, Repository, DAO, Room (MVVM) |
| Database | Room with exactly 2 related entities: `Vehicle` (1) to `Intervention` (N), with a migration between versions |
| UI | Material Components, RecyclerView with ListAdapter and DiffUtil, LiveData |
| Settings | SharedPreferences (theme, sort order, user name) |
| Intents | Explicit (with extras) and implicit (call, share) with failure handling |
| Min SDK | 24 |

## Project structure

```
tn.isim.autocare
├── data
│   ├── entity       Vehicle, Intervention
│   ├── dao          AutoCareDao
│   ├── database     AppDatabase
│   ├── model        VehicleSummary, SaveResult
│   └── repository   AutoCareRepository, AuthRepository
├── viewmodel        VehicleListViewModel, VehicleViewModel, InterventionViewModel, AuthViewModel
├── ui               Splash, Welcome, Login, SignUp, Main, VehicleDetail, VehicleForm,
│                    InterventionForm, Settings, adapters
└── util             Money, CostCalculator, MileageRules, InterventionTypes, Prefs, IntentHelper...
```

## Run it

1. Open the `AutoCare` folder in Android Studio (JDK 17 or 21).
2. Wait for the Gradle sync.
3. Run on an emulator or a phone, or use **Build > Build APK(s)**.

## Author

**bhz_yasser**
