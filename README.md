Markdown

\# URGuide



A lightweight, production-ready Android application designed as an interactive campus guide for the University of Rochester community. It supports seamless switching between local sample data and live API feeds, featuring a modern UI and robust performance.



\## Features



\* \*\*Modern Architecture:\*\* Built with \*\*Jetpack Compose\*\* and \*\*MVVM\*\*, utilizing state hoisting and unidirectional data flow (`ViewModel` + `StateFlow`).

\* \*\*Asynchronous Performance:\*\* Fully powered by \*\*Kotlin Coroutines\*\* to shift heavy workloads (network, file I/O, search algorithms) off the main thread, ensuring an ANR-free experience.

\* \*\*Smart Data Fusion:\*\* Integrates \*\*Retrofit + Gson\*\* for Google Places API interactions and features a custom merging logic to persist user reviews locally across different data sources.

\* \*\*Typo-Tolerant Search:\*\* Implements real-time fuzzy string matching via the \*\*FuzzyWuzzy\*\* algorithm to filter locations accurately even with typos.

\* \*\*Adaptive UI \& Localization:\*\* Dynamic Dark Mode implementation following Material Design 3 guidelines and seamless in-app \*\*English/Simplified Chinese\*\* language switching (backward compatible down to API 27).



\## Tech Stack



\* \*\*Language:\*\* Kotlin

\* \*\*UI Framework:\*\* Jetpack Compose (Material 3)

\* \*\*Asynchronous Flow:\*\* Coroutines \& StateFlow

\* \*\*Networking \& Images:\*\* Retrofit, Gson, Coil

\* \*\*Maps \& Logic:\*\* Google Maps Compose, FuzzyWuzzy

\* \*\*Version Control:\*\* Git (Feature branch workflow)



