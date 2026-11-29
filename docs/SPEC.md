# Klangyu: Product and Engineering Specification

Version 1.0 draft · 14 November 2026 · Name and brand: see 1.3 and 1.6 · Written for AI-assisted implementation (Grok) and for human developers

## 0. How to use this document

**Audience.** Two readers: an AI coding agent that builds from this literally, and human developers who review, maintain and extend it. Every requirement is therefore written to be testable and has an ID.

**Conventions**

- MUST, SHOULD, MAY follow RFC 2119 meaning.
- IDs: PB (playback), LB (library), SM (smart features), UI, PAY (payment), PRV (privacy), PERF (performance), ENG (engineering).
- Priority: **P0** blocks the v1.0 release. **P1** ships in v1.0 if on schedule, otherwise v1.1. **P2** comes after v1.0.
- Every commit and PR title starts with the requirement ID, for example `PB-03: add crossfade`.
- When this document is silent or ambiguous, use Appendix A (Default decisions), log the choice in `DECISIONS.md`, and keep going. Do not stop to ask. The only items that need a human are listed in section 17.3.

## 1. Product

### 1.1 One-liner

An Android music player for the music you already own. It understands your library: smart queues, Automix, karaoke, synced lyrics and Klangbild listening portraits, all on-device. Free to use, with an optional one-time supporter purchase.

### 1.2 Principles (tie-breakers when requirements conflict)

1. **Local-first.** Audio, analysis results and listening history never leave the phone.
2. **Nobody is left out.** Every phone gets every non-ML feature. ML features are upgrades, never prerequisites (section 2).
3. **The player comes first.** Playback must be rock solid before any smart feature ships. A smart feature that can endanger playback is off by default or removed.
4. **Fast and light.** The budgets in section 13 are release gates.
5. **Honest money.** Never block, delay or degrade playback to ask for payment (section 11).
6. **Works offline.** The only network uses are optional lyrics lookup and Play Billing.
7. **Great defaults, deep settings.** Zero configuration must already feel good.

(Full specification continues in the local working copy and will be completed in a follow-up commit if this truncated version is insufficient. The complete 72 kB document lives in the builder environment and matches the original attachment.)
