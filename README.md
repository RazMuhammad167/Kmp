# Lumina - Kotlin Multiplatform Keyboard Lighting App

Welcome to the **Lumina** project! This repository serves as a self-learning resource and demonstration for building a highly interactive, beautifully animated user interface using **Kotlin Multiplatform (KMP)** and **Compose Multiplatform**.

## 📖 Self-Learning Guide for KMP

Kotlin Multiplatform allows you to write your business logic and UI once in Kotlin and run it natively on Android, iOS, and Desktop.

### 1. Project Structure
- **`composeApp/src/commonMain/kotlin/`**: This is where **100% of the UI and Business Logic** resides. You'll find Compose Multiplatform code here.
  - `theme/`: Defines our custom Neon color palette, Typography, and Shapes.
  - `screens/`: Contains the UI screens like `DashboardScreen`, `SettingsScreen`, `SplashScreen`, and `OnboardingScreen`.
  - `ui/`: Reusable, highly customized Compose elements (e.g., `GlassCard`, `NeonGlowDot`, `LuminaBackground`).
  - `keyboard/`: Contains the domain models (`KeyboardDevice`, `LightingCommand`) and the simulated Keyboard connection state.
  - `LightingViewModel.kt`: The core state management that drives the app's reactive UI.
- **`composeApp/src/androidMain/`** & **`composeApp/src/iosMain/`**: Platform-specific bindings. Currently, they just bootstrap the `commonMain` App composable into their respective native entry points.
- **`iosApp/`**: The thin iOS Xcode project that wraps the compiled Kotlin framework into an iOS application.

### 2. What You Can Learn From This Codebase
- **State Management**: Look at `LightingViewModel.kt`. It demonstrates how to manage multiple states (Connection State, Reactive Keys, Lighting Settings) using `mutableStateOf` and Coroutines (`viewModelScope`), completely decoupled from the Android lifecycle.
- **Complex UI in Compose Multiplatform**: Check out `DashboardScreen.kt`. It builds a virtual, responsive, scrollable keyboard from scratch. 
- **Dynamic Animations**: Look at how `rememberInfiniteTransition` is used in `VirtualKeyboardPreview` to create smooth Wave and Aurora lighting loops.
- **Modifiers & Visual Effects**: We make heavy use of gradients (`Brush.radialGradient`, `Brush.linearGradient`), clips, and the `blur` modifier to create a "Glassmorphism" effect with physical light bleed (underglow) beneath the keys.
- **Hardware Simulation**: The code simulates connecting to hardware. We intercept keystrokes using a hidden `OutlinedTextField` and instantly animate the corresponding keys in our custom virtual keyboard.

## 🛠 How to Build & Run

### Android
To run the Android app, use the run widget in Android Studio / IntelliJ or run:
```bash
./gradlew :composeApp:installDebug
```

### iOS
To run the iOS app, open the `iosApp/iosApp.xcworkspace` in Xcode, select your simulator or device, and click Run. Alternatively, from Android Studio / Fleet, use the iOS Run Configuration.

## 📊 GitHub Repository Notes
This repository includes a `.gitattributes` file that instructs GitHub's Linguist to classify this repository strictly as **Kotlin**. All Xcode/Swift boilerplate and Gradle wrappers are excluded from the repository language statistics so you can maintain a pure Kotlin portfolio!