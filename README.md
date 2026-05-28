# Academic Research Management System 🎓

A comprehensive, research-oriented university management system developed for the Object-Oriented Programming & Design course at KBTU. This project simulates a real-world academic environment, focusing on administrative tasks, student registration, and advanced research tracking.

## Overview
This system is designed to handle complex university workflows, including:
- **User Management:** Multiple roles (Admin, Student, Teacher, Manager, Researcher).
- **Academic Core:** Course registration, grading (1st/2nd attestation, Final), and transcripts.
- **Research Hub:** Management of research papers, projects, and h-index calculations.
- **Communication:** Internal messaging, news feed, and automated notifications for journal subscribers.

## Tech Stack
- **Language:** Java SE
- **Paradigm:** Object-Oriented Programming (OOP)
- **Data Storage:** Java Serialization (Persistent data storage)
- **Design Patterns:** 4+ patterns implemented (Observer, Strategy, Singleton, Factory/Decorator).

## Key Features & Functionality

### 1. Advanced Research Tracking
- Automated **h-index calculation** for Researchers.
- **ResearchPaper Citation:** Support for "Plain Text" and "Bibtex" formats.
- **Sorting:** Advanced sorting of research papers by date, citations, or length using `Comparable` and `Comparator`.

### 2. Multi-Role System
- **Admin:** Manages users and monitors system log files.
- **Teacher:** Manages courses, grading, and can send complaints with urgency levels (Low, Medium, High).
- **Manager:** Approves registrations and generates academic performance reports.
- **Student:** Course registration (max 21 credits limit) and teacher rating.

### 3. Core System Logic
- **Localization:** Support for KZ, RU, and EN languages.
- **Persistence:** All data is reliably stored and retrieved using Java Serialization.
- **Error Handling:** Robust system with custom exceptions (e.g., `InvalidSupervisorException`, `CreditLimitExceededException`).

## Architecture and Design Patterns
This project strictly follows **High Cohesion and Low Coupling** principles.
- **Observer Pattern:** Implemented for the Journal subscription system to notify users when new papers are published.
- **Strategy Pattern:** Used for flexible sorting algorithms of research papers.
- **Singleton Pattern:** Used for central database/admin management.
- **Factory/Decorator:** Employed for dynamic role assignment (e.g., Student-Researcher).

## Class Hierarchy
- **User (Base Class)**
    - **Employee** (Teacher, Manager, Admin, TechSupport)
    - **Student** (Bachelor, GraduateStudent)
- **Researcher (Interface/Abstract Decorator)** - Integrated with ResearchPaper and Project entities.
