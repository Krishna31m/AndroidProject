🌊 VarunaApp – Village Water & Health Monitoring System

VarunaApp is an Android-based monitoring system designed to improve village water safety and public health tracking.

It enables Health Officers and Asha Workers to upload water test data, report water-related diseases, and monitor active and cured patient cases in real-time.

📱 Project Overview

VarunaApp provides:

Village-wise water quality monitoring

Water test data entry (manual & CSV upload)

Health report submission for water-related diseases

Role-based access control

Real-time Firebase data storage

Patient tracking (Active vs Cured cases)

Awareness & safety notifications

🎯 Problem Statement

Many villages face:

Contaminated drinking water

Delayed disease reporting

Lack of centralized monitoring

Poor tracking of outbreak trends

VarunaApp solves this by creating a digital monitoring system accessible to field health workers.

🏗 System Architecture

Android App (Kotlin)
⬇
Firebase Authentication
⬇
Cloud Firestore Database

👥 User Roles
1️⃣ HealthReport (Admin)

Add villages

Upload water test tables

Upload CSV water data

Add health reports

View & manage patient data

Delete records

2️⃣ AshaWorker

Add water test data

Add health reports

View village data

3️⃣ GeneralUser

View village data

View water reports

View health statistics

🏘 Village Management

Authorized users can add new villages.

Villages are displayed alphabetically (A → Z).

Users select a village before uploading data.

Each village stores:

Water Test Tables

Health Reports

💧 Water Monitoring Features

Manual water parameter entry

Multiple parameter rows

CSV file upload support

Village-wise water table storage

Real-time updates via Firestore

🏥 Health Reporting Features

Each health report includes:

Patient Name

Age

Gender

Symptoms (water-related)

Symptom Start Date

Severity (Mild / Moderate / Severe)

Water Source

Additional Notes

Status (Cured / Not Cured)

Reports are saved under:

villages/{villageName}/health_reports/{reportId}

📊 Tracking & Analytics

Active patient count

Cured patient count

Village-specific disease trends

Real-time report viewing

🔐 Security

Firebase Authentication

Firestore Role-Based Security Rules

Only authorized roles can write data

General users have read-only access

🛠 Tech Stack

Kotlin

Android SDK

Firebase Authentication

Firebase Cloud Firestore

Material UI Components

RecyclerView

Role-based Security Rules

📂 Database Structure
users/{userId}
    - role
    - name
    - email

villages/{villageName}
    - name
    - createdAt
    - createdBy

villages/{villageName}/water_tables/{tableId}
    - createdAt
    - parameters[]

villages/{villageName}/health_reports/{reportId}
    - patientName
    - age
    - gender
    - symptoms[]
    - severity
    - status
    - createdAt

