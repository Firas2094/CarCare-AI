
# 🚗 CarCare-AI

[![Android CI](https://github.com/Firas2094/CarCare-AI/actions/workflows/android-ci.yml/badge.svg)](https://github.com/Firas2094/CarCare-AI/actions/workflows/android-ci.yml)

### Modern Android Vehicle Maintenance Application

CarCare-AI is a native Android application designed to help users manage their vehicles, track maintenance operations, monitor maintenance expenses, anticipate upcoming service requirements, and export professional maintenance reports.

Built with Kotlin, Jetpack Compose, Room, and a modular Clean Architecture approach, this project demonstrates modern Android development practices, separation of concerns, reactive programming, and maintainable application design.

The project is actively evolving, with AI-powered features planned for future releases.

## ✨ Features

### 🚘 Vehicle Management

- Add and manage multiple vehicles.
- Edit and delete vehicle information.
- Track mileage and vehicle specifications.
- Support different fuel types.
- Manage vehicle license plate information.

### 🔧 Maintenance Tracking

- Record vehicle maintenance operations.
- Track maintenance dates, mileage, and costs.
- Store garage information and maintenance notes.
- Edit and delete maintenance records.
- View maintenance history for each vehicle.

### 🔍 Advanced Maintenance History Filtering and Sorting

- Search maintenance records by garage name and notes, with case-insensitive matching.
- Filter by maintenance type, date range, and minimum or maximum cost.
- Combine multiple filters simultaneously.
- Sort by date, cost, or mileage in ascending or descending order.
- Keep records without a cost at the end of cost-based sorting.
- Display a dynamic result counter and active filter count.
- Reset filters and restore the default sorting order.
- Display an empty state when no records match the selected criteria.
- Preserve maintenance schedule calculations independently of history filters.
- Update filtered results reactively without database schema changes.

### 📅 Maintenance Scheduling

- Calculate upcoming maintenance deadlines.
- Track remaining kilometers and days.
- Identify maintenance status: OK, SOON, OVERDUE, or UNKNOWN.
- Support mileage-based and date-based maintenance intervals.
- Configure custom maintenance intervals for each vehicle.
- Automatically calculate maintenance requirements based on vehicle mileage and maintenance history.

### 📊 Maintenance Statistics Dashboard

- View maintenance statistics for each vehicle.
- Track total maintenance expenses and average maintenance costs.
- Analyze monthly maintenance spending.
- Visualize expenses grouped by maintenance type.
- Automatically update statistics when maintenance records change using Kotlin Flow.
- Exclude maintenance records without a cost from financial calculations.
- Calculate statistics through a dedicated domain use case.

### 📄 Maintenance PDF Reports and Secure Sharing

- Export a complete or filtered maintenance history for each vehicle.
- Generate professional A4 PDF reports using native Android APIs.
- Include vehicle information and financial summaries.
- Display detailed maintenance history with dates, mileage, garage information, costs, and notes.
- Include upcoming and overdue maintenance schedules.
- Preserve the selected maintenance sorting order.
- Calculate financial statistics based on the exported maintenance records.
- Calculate maintenance deadlines from the complete vehicle history, independently of active filters.
- Display color-coded maintenance statuses.
- Support multiline notes in a dedicated table column.
- Automatically paginate long maintenance reports.
- Repeat relevant headers on continuation pages.
- Display numbered page footers and report generation dates.
- Generate personalized PDF filenames, such as `maintenance_report_volkswagen_polo.pdf`.
- Use isolated temporary cache directories to avoid overwriting previous exports.
- Perform PDF generation asynchronously using Kotlin Coroutines.
- Open generated PDF documents using compatible external applications.
- Securely share PDF documents using AndroidX FileProvider and Android Intents.
- Handle loading, success, and error states through a dedicated ViewModel state.
- Provide reusable Jetpack Compose export and result dialogs.
- Centralize PDF colors, formatting utilities, and string resources.
- Reuse shared financial calculation and rounding logic.
- Generate reports offline without external PDF libraries or broad storage permissions.

### 🔔 Maintenance Reminders Center

- Centralized maintenance reminders for all registered vehicles.
- Display overdue and upcoming maintenance reminders.
- Dynamic reminder count badge on the vehicle list screen.
- Display separate counters for overdue and upcoming maintenance.
- Group reminders by maintenance status.
- Prioritize overdue maintenance reminders.
- Display remaining or overdue kilometers and days.
- Automatically recalculate reminders when vehicle mileage, maintenance history, or custom intervals change.
- Navigate directly to the corresponding vehicle maintenance screen.
- Handle empty reminder states.
- Reactive reminder management using Kotlin Flow and a dedicated domain use case.

### 📲 Background Notifications

- Background reminder scheduling using WorkManager.
- Android notification integration.
- Notification permission handling for Android 13+.
- Prevent duplicate maintenance notifications.
- Navigate directly to vehicle maintenance information from notifications.

### 💾 Offline-First Experience

- Local persistence using Room Database.
- Vehicle and maintenance information available offline.
- Offline maintenance statistics and PDF report generation.
- Reactive data management with Kotlin Flow.
- Database migrations preserving existing user data.

## 🛠️ Tech Stack

| Category | Technologies |
|---|---|
| Language | Kotlin |
| UI | Jetpack Compose, Material Design 3 |
| Architecture | Clean Architecture, MVVM |
| Asynchronous Programming | Kotlin Coroutines, Flow, StateFlow |
| Local Database | Room |
| Background Processing | WorkManager |
| Navigation | Jetpack Navigation Compose |
| Dependency Management | Gradle Kotlin DSL, Version Catalog |
| Dependency Injection | Manual DI using AppContainer |
| State Management | ViewModel |
| PDF Generation | Android PdfDocument, Canvas, Paint, StaticLayout |
| Secure File Sharing | AndroidX FileProvider, Android Intents |
| Unit Testing | JUnit |
| CI/CD | GitHub Actions |
| Version Control | Git, GitHub |

## 🏗️ Architecture

CarCare-AI follows a modular Clean Architecture approach,
separating presentation, business logic, data management,
and domain models.

```mermaid
flowchart TD
    A["App Module<br/>Jetpack Compose, ViewModels, Navigation, PDF Export"]
    B["Domain Module<br/>Use Cases, Repository Interfaces"]
    C["Data Module<br/>Room, DAO, Repository Implementations"]
    D["Model Module<br/>Vehicle, Maintenance, MaintenanceSchedule, MaintenanceReminder, MaintenanceFilter, MaintenanceSortOrder, MaintenanceReport, MaintenanceExportScope"]

    A --> B
    A --> D
    A --> C
    B --> D
    C --> B
    C --> D

    style A fill:#1565C0,color:#fff
    style B fill:#2E7D32,color:#fff
    style C fill:#EF6C00,color:#fff
    style D fill:#6A1B9A,color:#fff
```

### Architecture Responsibilities

- **App:** UI components, navigation, ViewModels, notifications, background tasks, native PDF generation, secure file sharing, and dependency configuration.
- **Domain:** Business logic, repository contracts, maintenance calculations, statistics, reminder use cases, maintenance history filtering and sorting, report construction, and shared financial calculations.
- **Data:** Room database, DAO implementations, entity mapping, database migrations, and repositories.
- **Model:** Core business models shared across application layers.

This modular structure promotes maintainability,
testability, scalability, and separation of concerns.

### Reactive Data Flow

CarCare-AI uses Kotlin Flow to observe changes in local data
and automatically update the user interface.

```mermaid
flowchart LR
    A["Room Database"]
    B["Repository"]
    C["Domain Use Case"]
    D["ViewModel"]
    E["Jetpack Compose UI"]

    A --> B
    B --> C
    C --> D
    D --> E

    style A fill:#EF6C00,color:#fff
    style B fill:#6A1B9A,color:#fff
    style C fill:#2E7D32,color:#fff
    style D fill:#1565C0,color:#fff
    style E fill:#00838F,color:#fff
```

This reactive approach ensures that maintenance schedules,
financial statistics, filtered maintenance history, and maintenance
reminders are updated when their underlying data changes.

### Maintenance Reminders Architecture

The maintenance reminders center uses a dedicated domain
use case to observe maintenance requirements across all
registered vehicles.

```mermaid
flowchart TD
    A["Vehicle Repository"]
    B["Maintenance Repository"]
    C["GetMaintenanceIntervalsUseCase"]
    D["CalculateMaintenanceScheduleUseCase"]
    E["GetMaintenanceRemindersUseCase"]
    F["RemindersViewModel"]
    G["RemindersScreen"]
    H["Vehicle Screen Reminder Badge"]

    A --> E
    B --> E
    C --> E
    D --> E
    E --> F
    F --> G
    F --> H

    style A fill:#EF6C00,color:#fff
    style B fill:#EF6C00,color:#fff
    style C fill:#2E7D32,color:#fff
    style D fill:#2E7D32,color:#fff
    style E fill:#2E7D32,color:#fff
    style F fill:#1565C0,color:#fff
    style G fill:#00838F,color:#fff
    style H fill:#00838F,color:#fff
```

The reminder center reuses existing maintenance calculation
rules without introducing additional database tables or
duplicating business logic.

### Maintenance History Filtering Architecture

The maintenance history combines the original maintenance list,
filter state, and sorting preferences using Kotlin Flow.

A dedicated domain use case applies filtering and sorting
without modifying the original list.

```mermaid
flowchart TD
    A["Maintenance Repository"] --> B["Original Maintenance List"]
    B --> C["CalculateMaintenanceScheduleUseCase"]
    C --> D["Maintenance Schedules"]
    B --> E["Combine Flows"]
    F["MaintenanceFilter StateFlow"] --> E
    G["MaintenanceSortOrder StateFlow"] --> E
    E --> H["FilterMaintenancesUseCase"]
    H --> I["Filtered Maintenance StateFlow"]
    I --> J["Maintenance History UI"]
    D --> K["Maintenance Schedule UI"]
    J -->|User interactions| F
    J -->|Sorting selection| G

    style A fill:#EF6C00,color:#fff
    style C fill:#2E7D32,color:#fff
    style H fill:#2E7D32,color:#fff
    style E fill:#1565C0,color:#fff
    style J fill:#00838F,color:#fff
    style K fill:#00838F,color:#fff
```

Filtering uses inclusive date and cost boundaries.

Records without a cost are excluded when a cost filter is active,
while zero-cost records remain valid.

The original maintenance list remains available for schedule calculations.

Reusable Jetpack Compose components handle search, date selection,
cost inputs, maintenance type selection, and sorting preferences.

### Maintenance PDF Export Architecture

The PDF export feature separates business data preparation,
document generation, temporary file management, and secure sharing.

`BuildMaintenanceReportUseCase` prepares the report using
the selected vehicle, maintenance records, and calculated schedules.

Financial statistics are calculated from the selected maintenance records,
while maintenance deadlines are calculated using the complete vehicle history.

The dashboard and PDF reports reuse shared financial rounding logic
to ensure consistency.

```mermaid
flowchart TD
    A["MaintenanceScreen / Export Dialog"] --> B["MaintenanceViewModel"]
    C["Vehicle, Maintenance and Interval Data"] --> B
    B --> D["FilterMaintenancesUseCase"]
    B --> E["CalculateMaintenanceScheduleUseCase"]
    D --> F["BuildMaintenanceReportUseCase"]
    E --> F
    F --> G["MaintenanceReport"]
    G --> H["MaintenancePdfExporter"]
    H --> I["MaintenancePdfGenerator / PdfDocument"]
    I --> J["Temporary PDF in App Cache"]
    J --> K["Success State / Result Dialog"]
    K --> L["PdfUtils / AndroidX FileProvider"]
    L --> M["External PDF Viewer or Share Sheet"]

    style B fill:#1565C0,color:#fff
    style D fill:#2E7D32,color:#fff
    style E fill:#2E7D32,color:#fff
    style F fill:#2E7D32,color:#fff
    style G fill:#6A1B9A,color:#fff
    style H fill:#1565C0,color:#fff
    style I fill:#1565C0,color:#fff
    style L fill:#00838F,color:#fff
```

#### PDF Export Responsibilities

| Component | Responsibility |
|---|---|
| MaintenanceReport | Business model containing report data |
| MaintenanceExportScope | Complete or filtered export selection |
| BuildMaintenanceReportUseCase | Report construction and financial calculations |
| MaintenanceStatisticsUtils | Shared financial calculation and rounding utilities |
| MaintenancePdfGenerator | Native PDF rendering, layout, tables, and pagination |
| MaintenancePdfExporter | Background PDF generation and temporary file management |
| MaintenancePdfFileProvider | Secure access to generated PDF documents |
| MaintenancePdfExportState | Export state management |
| PdfColors | Centralized PDF color palette |
| PdfUtils | PDF opening, sharing, and related utilities |
| MaintenancePdfExportAction | Export workflow integration with Compose |
| MaintenancePdfExportDialog | Export scope selection |
| MaintenancePdfResultDialog | Generated document actions |

#### PDF Document Structure

The generated maintenance report contains:

1. Report header and generation information.
2. Vehicle identification and specifications.
3. Financial summary.
4. Detailed maintenance history.
5. Garage information and maintenance notes.
6. Maintenance schedules and status indicators.
7. Numbered page footers.

The PDF generator supports dynamic content, multiline notes,
automatic pagination, and repeated headers on continuation pages.

#### PDF Export State Management

The export workflow uses dedicated states:

```mermaid
flowchart LR
    A["Idle"] --> B["Loading"]
    B --> C["Success"]
    B --> D["Error"]
    C --> A
    D --> A

    style A fill:#546E7A,color:#fff
    style B fill:#1565C0,color:#fff
    style C fill:#2E7D32,color:#fff
    style D fill:#C62828,color:#fff
```

Generated documents are stored temporarily in the application cache
and shared using content URIs with temporary read permissions.

Permanent saving to a user-selected location is planned for a future release.

## 🧪 Testing and Quality Assurance

CarCare-AI combines automated testing, continuous integration,
and manual functional validation.

### Automated Testing

#### Maintenance Statistics

- Validation of maintenance expense calculations.
- Validation of monthly expense aggregation.
- Validation of maintenance category aggregation.
- Validation of maintenance records without associated costs.

#### Maintenance History Filtering and Sorting

18 unit tests for `FilterMaintenancesUseCase`, covering:

- Maintenance type filtering.
- Date range filtering.
- Cost range filtering.
- Combined filters.
- Inclusive filtering boundaries.
- Missing and zero-cost records.
- Case-insensitive search.
- Date, cost, and mileage sorting.
- Empty results.
- Preservation of the original maintenance list.

#### Maintenance PDF Report

10 unit tests for `BuildMaintenanceReportUseCase`, covering:

- Report construction.
- Total maintenance expense calculations.
- Average maintenance cost calculations.
- Selected maintenance records.
- Empty maintenance histories.
- Maintenance records without costs.
- Zero-cost maintenance records.
- Preservation of maintenance order.
- Vehicle ownership validation.
- Monetary overflow detection.

### Functional Validation

- Vehicle management workflows.
- Maintenance management workflows.
- Maintenance statistics dashboard.
- Maintenance reminders center.
- Reactive reminder updates after mileage modifications.
- Reminder updates after maintenance operations.
- Reminder removal after vehicle deletion.
- Navigation and empty-state handling.
- Maintenance history search, filtering, sorting, and reset workflows.
- Maintenance detail navigation, editing, and deletion.
- Reactive history updates and maintenance schedule recalculation.
- Native PDF generation on a physical Android device.
- PDF document opening using external applications.
- Multi-page report layout validation.
- Maintenance table and financial summary rendering.
- Color-coded maintenance status rendering.
- Repeated page headers and numbered footers.
- Personalized PDF filename and mileage formatting.
- PDF sharing through Bluetooth and Google Drive.

### Follow-up Validation

- Autonomous periodic notification execution in the background.
- Invalid date range handling.
- Additional PDF edge cases involving long notes and empty histories.
- Additional financial rounding regression tests.
- PDF viewer availability and temporary file handling.
- Email attachment sharing with Gmail.

Functional testing is performed on Android emulators
and physical Android devices.

## ⚙️ Continuous Integration

The project uses GitHub Actions to automatically validate
code changes.

The Android CI pipeline includes:

- Repository checkout.
- Java 17 environment configuration.
- Android build environment setup.
- Android application compilation.
- Unit test execution.
- Pull request validation.

Continuous integration helps maintain application stability
and detect regressions before changes are merged.

## 🚀 Project Roadmap

CarCare-AI is an actively developed Android application.

The current development phase focuses on reliable vehicle maintenance
management, financial analysis, native PDF reporting, and a robust
business layer before introducing AI-powered capabilities.

### ✅ Implemented Features

- Vehicle management (create, read, update, delete).
- Maintenance history and tracking.
- Maintenance expense and garage information tracking.
- Maintenance scheduling based on mileage and dates.
- Custom maintenance intervals.
- Local persistence using Room Database.
- Database migrations.
- Modular Clean Architecture.
- Reactive state management with ViewModel.
- Background maintenance reminders using WorkManager.
- Vehicle maintenance statistics dashboard.
- Monthly maintenance expense analysis.
- Expense breakdown by maintenance category.
- Reactive statistics updates using Kotlin Flow.
- Unit tests for maintenance statistics business logic.
- Centralized maintenance reminders center.
- Dynamic maintenance reminder badge.
- Overdue and upcoming maintenance counters.
- Reactive cross-vehicle maintenance monitoring.
- Automatic reminder updates based on maintenance data changes.
- Advanced maintenance history search, filtering, and sorting.
- Reactive filter state and dynamic result counters.
- Reusable maintenance filter components.
- Unit tests for maintenance history filtering and sorting.
- Native multi-page PDF maintenance reports.
- Complete and filtered PDF export.
- Secure PDF document opening and sharing.
- Personalized PDF filenames.
- Shared financial calculation and rounding logic.
- Maintenance report unit tests.
- Continuous integration using GitHub Actions.

### 🔄 Current Development Priorities

- Improving business rules and maintenance calculations.
- Strengthening application stability and error handling.
- Improving notification reliability.
- Strengthening PDF export and sharing reliability.
- Improving code reusability and maintainability.
- Expanding automated test coverage where relevant.
- Preparing the application for future AI integration.

### 📅 Planned Features

#### Vehicle and Maintenance Management

- Data backup and restore.
- Permanent PDF saving at a user-selected location.
- Maintenance photos, invoices, and supporting attachments.
- Vehicle information import using license plates.
- Improved maintenance reminder experience.

#### Financial Management

- Fuel expense tracking.
- Advanced vehicle maintenance statistics.
- Interactive expense charts.
- Maintenance cost trends.
- Year-over-year financial comparisons.
- Vehicle maintenance budget tracking.

#### Artificial Intelligence

- AI-powered vehicle maintenance recommendations.
- Intelligent maintenance predictions.
- AI-assisted vehicle maintenance insights.
- Personalized maintenance suggestions based on vehicle history.

#### Technical Improvements

- Dependency injection migration to Hilt or Dagger.
- Internationalization with French, English, and Arabic support.
- Right-to-left layout support.
- Additional languages in future releases.
- Centralization of application string resources.
- Technical refactoring and shared business logic improvements.
- Expanded automated test coverage.

#### UI/UX Improvements

- Complete UI/UX redesign using Jetpack Compose.
- Modern and reusable Material Design 3 components.
- Custom illustrations and icons.
- Improved navigation and visual consistency.
- Improved accessibility and user experience.

### 🎨 UI/UX Development Strategy

The current user interface is a functional first version.

Development currently prioritizes business logic,
application architecture, and feature reliability.

A complete UI/UX redesign is planned once the core
business functionalities reach sufficient maturity.

The objective is to deliver an application that combines
robust engineering with a modern, accessible,
and intuitive user experience.

## 📱 Screenshots

Application screenshots and PDF report previews will be added
in an upcoming documentation update.

## 🚀 Getting Started

### Prerequisites

- Android Studio
- Android SDK
- JDK 17 or a compatible JDK supported by the project's Gradle configuration

### Installation

Clone the repository:

```bash
git clone https://github.com/Firas2094/CarCare-AI.git
```

Open the project in Android Studio, synchronize Gradle,
and run the `app` configuration on an emulator or
compatible Android device.

### Build the Application

Linux / macOS:

```bash
./gradlew assembleDebug
```

Windows:

```powershell
.\gradlew.bat assembleDebug
```

### Run Unit Tests

Linux / macOS:

```bash
./gradlew testDebugUnitTest :domain:test
```

Windows:

```powershell
.\gradlew.bat testDebugUnitTest :domain:test
```

## 🧠 Roadmap Checklist

### Completed Features

- [x] Vehicle management
- [x] Maintenance management
- [x] Local Room persistence
- [x] Modular Clean Architecture
- [x] Maintenance schedule calculations
- [x] Custom maintenance intervals
- [x] Background reminder implementation
- [x] Maintenance expense tracking
- [x] Maintenance statistics dashboard
- [x] Monthly maintenance expense analysis
- [x] Maintenance category expense breakdown
- [x] Maintenance statistics unit tests
- [x] Centralized maintenance reminders center
- [x] Dynamic maintenance reminder badge
- [x] Reactive maintenance reminder updates
- [x] Advanced maintenance history filtering
- [x] Maintenance history sorting
- [x] Search by garage and notes
- [x] Reactive filter state and result counters
- [x] Maintenance filtering and sorting unit tests
- [x] Native PDF report generation
- [x] Complete and filtered maintenance PDF export
- [x] Multiline notes and automatic pagination
- [x] Secure PDF opening and sharing
- [x] Personalized PDF filenames
- [x] Maintenance report unit tests
- [x] Shared financial rounding logic
- [x] GitHub Actions continuous integration

### Upcoming Features

- [ ] Permanent PDF saving at a user-selected location
- [ ] Data backup and restore
- [ ] Maintenance photos and invoice attachments
- [ ] Fuel expense tracking
- [ ] Advanced financial analytics
- [ ] Interactive expense charts
- [ ] Maintenance cost trends
- [ ] Year-over-year expense comparisons
- [ ] Vehicle maintenance budget tracking
- [ ] Vehicle information import using license plates
- [ ] AI-assisted maintenance recommendations
- [ ] Intelligent maintenance predictions
- [ ] Intelligent vehicle maintenance insights
- [ ] Improved notification experience
- [ ] Expanded automated test coverage

### Final Development and Refactoring Phase

- [ ] Internationalization (FR / EN / AR)
- [ ] Right-to-left layout support
- [ ] Additional language support
- [ ] Dependency injection migration (Hilt or Dagger)
- [ ] Technical refactoring and code optimization
- [ ] Complete UI/UX redesign
- [ ] Modern reusable Compose components
- [ ] Custom illustrations and icons
- [ ] Accessibility improvements
- [ ] Application screenshots and PDF report previews

## 🎯 Project Goals

CarCare-AI is a personal engineering project focused on:

- Applying modern Android development practices.
- Building maintainable and scalable application architecture.
- Exploring advanced Kotlin and Jetpack Compose capabilities.
- Implementing reactive and offline-first mobile applications.
- Developing reliable maintenance management business logic.
- Implementing native document generation and secure file sharing.
- Applying automated testing and continuous integration.
- Integrating AI into practical mobile applications.
- Continuously improving code quality and software design.

## 👨‍💻 Author

Firas Hamouda Boughzou

Senior Android Developer | Kotlin | Jetpack Compose | Clean Architecture

GitHub: [Firas2094](https://github.com/Firas2094)

---

CarCare-AI — Built with Kotlin and Jetpack Compose.
