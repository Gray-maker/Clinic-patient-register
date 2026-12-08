# Clinic Patient Register — C026-01-0750/2024

Android Java prototype for the Afya Bora Health Centre lab task.

## Included
- Patient model with public no-argument constructor and getters/setters.
- Firestore `patients` collection, document ID equal to `patientId`.
- Create with duplicate-ID check, read by ID, update, confirmed delete.
- Live RecyclerView listener using `addSnapshotListener`.
- Input validation for all required fields.

## Required setup before it can connect to Firestore
1. Open this folder (`ClinicPatientRegister`) in Android Studio.
2. Create a Firebase project named `clinic-c026-01-0750-2024` (the task asks for `clinic-[your reg. no.]`; this uses a lowercase, hyphenated Firebase-safe version).
3. Add an Android app with package name `ke.ac.dkut.clinicregister`.
4. Download `google-services.json` and place it in `app/` (beside `app/build.gradle`). This file is intentionally not included because it is unique to your Firebase project.
5. In Firebase Console, create Cloud Firestore in test mode for the lab demonstration.
6. Sync Gradle, run on an emulator/device with internet, and test using fictitious data only.

## Important
- Test mode is temporary and insecure. Do not use real patient information. Restrict access with suitable Firestore rules before any real deployment.
- The app requires Firebase configuration and a successful Gradle sync before running.
- Screenshots in the report must be captured from your own running app and Firebase Console. Do not present illustrative material as proof of a real cloud operation.

## Suggested test patients (fictional)
P0001 — Amina Njeri — Female — 22 — 0712345678 — Outpatient — Not admitted
P0002 — Brian Otieno — Male — 31 — 0112345678 — Surgical — Admitted
