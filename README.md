# Property Management App

![Project Demo](docs/images/demo_view.png)

## Overview

A comprehensive Android application designed for landlords to manage their rental properties, tenants, and utility bills. This app streamlines property management tasks with an intuitive interface and robust features.

## Tech Stack

* Kotlin
* Room Database
* Jetpack Compose

## Key Features

* Create and manage multiple rental properties
* Track tenant information and assignments
* Monitor and manage the utilities for each properties
* Visualize and organize properties using Material Design 3
* Scheduling of reminders for important events

## How to Run

1. Ensure Android SDK 33+ and Gradle are installed.

2. Build the application: `./gradlew build`

3. Run the application: `./gradlew installDebug`

## Optional Setup: Interactive Map for Property Location Selection

To enable interactive map functionality for selecting property locations, you'll need to configure Mapbox:

1. Create a Mapbox account at https://www.mapbox.com/ (university emails work without bank details)
2. Copy your access token from the Mapbox dashboard
3. Add the following to your `local.properties` file in the repository root:

```properties
MAPBOX_ACCESS_TOKEN=YOUR_TOKEN_HERE
```

This optional setup allows for interactive location selection when adding or editing property details on the map.