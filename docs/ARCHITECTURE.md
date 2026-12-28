# Architecture

The first release uses a deliberately small single-activity Compose structure.

- **UI:** Jetpack Compose screens and Material 3 components.
- **Media:** Android MediaStore for local photos and videos.
- **Files:** Storage Access Framework so users select folders and documents explicitly.
- **Privacy:** no network permission and no upload pipeline in the MVP.

As the app grows, move queries and operations into repositories and ViewModels, add Room only when persistent app-owned metadata is required, and keep UI state separate from Android storage APIs.
