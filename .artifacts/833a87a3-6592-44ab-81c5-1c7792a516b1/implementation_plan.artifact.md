# Implementation Plan - Make MainActivity Functional with BottomNavigationView and Fragments

## Goal Description

The project has an XML-based layout structure (`activity_main.xml`) with a toolbar, a fragment container (`FrameLayout`), and a `BottomNavigationView` (`bottom_navigation`) connected to a 5-item menu (`bottom_nav.xml`). Furthermore, fragment XML layouts already exist (`fragment_ajustes.xml`, `fragment_estadisticas.xml`, `fragment_heroe.xml`, `fragment_misiones.xml`, `fragment_tienda.xml`).

Currently, `MainActivity.kt` uses Jetpack Compose with a placeholder greeting. This plan outlines migrating `MainActivity` to an `AppCompatActivity` that manages fragment switching using `BottomNavigationView`, and creating the 5 corresponding `Fragment` subclasses.

## User Review Required

> [!IMPORTANT]
> This transition moves `MainActivity` from Jetpack Compose (`ComponentActivity`) to a traditional Android View & Fragment architecture (`AppCompatActivity` + XML layouts + FragmentManager). Please confirm this aligns with your project architecture.

## Proposed Changes

### MainActivity & Navigation

#### [MODIFY] [MainActivity.kt](file:///C:/Users/zorua/AndroidStudioProjects/AgentaFoco/app/src/main/java/org/sorasakistans/agentafoco/MainActivity.kt)
- Change base class from `ComponentActivity` to `AppCompatActivity`.
- Inflate `activity_main.xml` in `onCreate`.
- Set up item selection listener for `BottomNavigationView` to swap between the five fragments.
- Handle initial selection (default to Misiones or Héroe).

### Fragments

#### [NEW] [HeroeFragment.kt](file:///C:/Users/zorua/AndroidStudioProjects/AgentaFoco/app/src/main/java/org/sorasakistans/agentafoco/ui/HeroeFragment.kt)
- Fragment inflating `R.layout.fragment_heroe`.

#### [NEW] [MisionesFragment.kt](file:///C:/Users/zorua/AndroidStudioProjects/AgentaFoco/app/src/main/java/org/sorasakistans/agentafoco/ui/MisionesFragment.kt)
- Fragment inflating `R.layout.fragment_misiones`.

#### [NEW] [TiendaFragment.kt](file:///C:/Users/zorua/AndroidStudioProjects/AgentaFoco/app/src/main/java/org/sorasakistans/agentafoco/ui/TiendaFragment.kt)
- Fragment inflating `R.layout.fragment_tienda`.

#### [NEW] [EstadisticasFragment.kt](file:///C:/Users/zorua/AndroidStudioProjects/AgentaFoco/app/src/main/java/org/sorasakistans/agentafoco/ui/EstadisticasFragment.kt)
- Fragment inflating `R.layout.fragment_estadisticas`.

#### [NEW] [AjustesFragment.kt](file:///C:/Users/zorua/AndroidStudioProjects/AgentaFoco/app/src/main/java/org/sorasakistans/agentafoco/ui/AjustesFragment.kt)
- Fragment inflating `R.layout.fragment_ajustes`.

## Verification Plan

### Automated Tests
- Run Gradle build (`app:assembleDebug`) to verify compilation and resource linking.

### Manual Verification
- Launch the app on an emulator/device and verify:
  1. `MainActivity` loads `activity_main.xml` successfully.
  2. Tapping each item in the bottom navigation bar switches correctly to the corresponding fragment view.
