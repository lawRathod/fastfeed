# fastfeed — Project Overview

## Purpose

fastfeed makes social feed consumption intentional. Instead of opening Instagram, Reddit, X, or Deepstash directly and getting pulled into endless scrolling, the user opens fastfeed, defines a session of apps and time budgets, and follows a guided, timed flow.

## Core value proposition

- One place to configure feed time.
- Calm, non-punitive accountability.
- Real-world usage tracking without blocking or shaming.

## Target user

Someone who wants to stay informed but feels their feed time is uncontrolled. They are willing to set boundaries but want flexibility, not rigid blocking.

## Current phase

MVP implementation complete on `feat/fastfeed-mvp` (15 commits, 40 Kotlin files). All unit tests pass and debug APK builds successfully.

## Key artifacts

- `README.md` — public project overview.
- `AGENTS.md` — agent navigation guide.
- `docs/superpowers/specs/2026-06-29-fastfeed-design.md` — approved design.
- `docs/superpowers/plans/2026-06-29-fastfeed.md` — implementation plan.

## Non-functional requirements

- Works offline.
- No cloud accounts.
- Fast cold start.
- Battery-conscious foreground service.
