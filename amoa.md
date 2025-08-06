# Project Documentation

## Overview

پلاگین ماین کرافت برای Paper 1.20.1 که هنگام شکستن Reinforced Deepslate، افکت Mining Fatigue سطح 200 برای 10 دقیقه به بازیکن اعمال می‌کند. این پلاگین کاملاً عملکردی و آماده استفاده است.

## User Preferences

- Preferred communication style: Simple, everyday language (Persian/Farsi)
- Prefers concise explanations without technical jargon
- Wants immediate, working solutions

## System Architecture

### Plugin Architecture
- **Framework**: Paper API 1.20.1-R0.1-SNAPSHOT
- **Java Version**: 21
- **Build Tool**: Maven 3.x
- **Package Structure**: ir.minecraft.reinforceddeepslate

### Core Components
- **Main Plugin Class**: ReinforcedDeepslatePlugin.java
  - Manages plugin lifecycle (onEnable/onDisable)
  - Registers event listeners
  - Handles logging and error management

- **Event Listeners**: BlockBreakListener.java
  - Detects Reinforced Deepslate block breaks
  - Applies Mining Fatigue effect (level 200, 10 minutes)
  - Sends notification messages to players
  - Schedules effect expiration notifications

### Configuration
- **plugin.yml**: Standard Bukkit plugin metadata
- **API Version**: 1.20
- **Folia Support**: Enabled
- **Load Order**: POSTWORLD

## External Dependencies

### Core Dependencies
- **Paper API**: io.papermc.paper:paper-api:1.20.1-R0.1-SNAPSHOT (provided scope)
- **Java Runtime**: OpenJDK 21

### Build Dependencies
- **Maven Compiler Plugin**: 3.11.0 (Java 21 compatibility)
- **Maven Shade Plugin**: 3.5.0 (JAR packaging)

### Repositories
- **PaperMC Repository**: https://repo.papermc.io/repository/maven-public/
- **Sonatype Repository**: https://oss.sonatype.org/content/groups/public/

## Build Process

### Compilation Status
- **Last Build**: August 5, 2025 - 09:10 UTC
- **Build Status**: SUCCESS
- **Build Time**: 35.6 seconds
- **Output JAR**: target/reinforced-deepslate-plugin-1.0.0.jar (8.8 KB)

### Build Commands
- **Clean & Compile**: `mvn clean compile package`
- **Quick Build**: `mvn package`

## Features Implemented

### Reinforced Deepslate Plugin
✓ Detects Reinforced Deepslate block breaking events
✓ Applies Mining Fatigue effect (level 200) for 10 minutes
✓ Repeatable effect on each block break
✓ Player notification messages in Persian
✓ Effect expiration notifications
✓ Comprehensive error handling and logging

### DigiKirKon Ban System
✓ Custom ban/unban system with `/DigiKirKon` commands
✓ JSON-based persistent storage of banned players
✓ Client mod detection through Brand checking
✓ Forge client detection and verification
✓ Anti-cheat protection (blocks unauthorized mods)
✓ Real-time admin notifications
✓ Multi-language support (Persian)

### DigiKirKon Mod (Client-side)
✓ Standalone Java mod (no external dependencies)  
✓ Security flag system for server identification
✓ Anti-tampering protection
✓ Lightweight implementation (5.8KB JAR)
✓ Authentication handshake with server

### Technical Features
✓ High-priority event handling (prevents conflicts)  
✓ Null safety checks for players and events
✓ Asynchronous task scheduling for notifications
✓ Proper resource cleanup on plugin disable
✓ Detailed logging for debugging and monitoring
✓ Maven build system for both plugin and mod

### Build Status
- **Reinforced Deepslate Plugin**: ✓ Compiled Successfully (8.8 KB)
- **DigiKirKon Plugin**: ✓ Compiled Successfully (Latest build)
- **DigiKirKon Mod**: ✓ Compiled Successfully (5.8 KB)

---

*Last Updated: August 5, 2025 - All three components successfully compiled and ready for deployment*