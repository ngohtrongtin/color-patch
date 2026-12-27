# Graph Report - CC-Patch  (2026-12-27)

## Corpus Check
- 10 files · ~4,266 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 12 file(s) not represented in the graph (top: .xml 4, (none) 3, .properties 2)

## Summary
- 117 nodes · 199 edges · 11 communities (5 shown, 6 thin omitted)
- Extraction: 92% EXTRACTED · 8% INFERRED · 0% AMBIGUOUS · INFERRED: 16 edges (avg confidence: 0.86)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `e65b889d`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- steps
- ColorPatch
- XC_MethodHook
- ci.yml
- PatchConfig
- README.md
- .tintIconResource

## God Nodes (most connected - your core abstractions)
1. `PatchConfig` - 20 edges
2. `ColorPatch` - 14 edges
3. `XC_MethodHook` - 12 edges
4. `runSafe()` - 11 edges
5. `steps` - 8 edges
6. `with` - 7 edges
7. `Config` - 6 edges
8. `QSMethodHook` - 5 edges
9. `safeHook()` - 5 edges
10. `Rule` - 4 edges

## Surprising Connections (you probably didn't know these)
- `Project layout` --references--> `ColorPatch`  [INFERRED]
  README.md → app/src/main/java/local/wificell/ColorPatch.kt
- `DrawableTintHook` --inherits--> `XC_MethodHook`  [EXTRACTED]
  app/src/main/java/local/wificell/Hooks.kt → app/src/main/java/local/wificell/ColorPatch.kt
- `IconResourceHook` --inherits--> `XC_MethodHook`  [EXTRACTED]
  app/src/main/java/local/wificell/Hooks.kt → app/src/main/java/local/wificell/ColorPatch.kt
- `ImageTintHook` --inherits--> `XC_MethodHook`  [EXTRACTED]
  app/src/main/java/local/wificell/Hooks.kt → app/src/main/java/local/wificell/ColorPatch.kt
- `PluginClassLoaderHook` --inherits--> `XC_MethodHook`  [EXTRACTED]
  app/src/main/java/local/wificell/Hooks.kt → app/src/main/java/local/wificell/ColorPatch.kt

## Import Cycles
- None detected.

## Communities (11 total, 6 thin omitted)

### Community 0 - "steps"
Cohesion: 0.13
Nodes (15): steps, GITHUB_TOKEN, env, id, if, name, run, uses (+7 more)

### Community 2 - "XC_MethodHook"
Cohesion: 0.19
Nodes (9): XC_MethodHook, DrawableTintHook, IconResourceHook, ImageTintHook, PluginClassLoaderHook, QSMethodHook, runSafe(), safeHook() (+1 more)

### Community 3 - "ci.yml"
Cohesion: 0.16
Nodes (9): runs-on, jobs, build, name, on, pull_request, push, branches (+1 more)

### Community 4 - "PatchConfig"
Cohesion: 0.23
Nodes (3): PatchConfig, Config, Rule

### Community 5 - "README.md"
Cohesion: 0.20
Nodes (9): Build (Gradle), Changelog, Hooks, Install, Production signing, Project layout, Theme config (hot-reload, no SystemUI restart), Verify (+1 more)

## Knowledge Gaps
- **6 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `ColorPatch` connect `ColorPatch` to `XC_MethodHook`, `README.md`, `.tintIconResource`?**
  _High betweenness centrality (0.193) - this node is a cross-community bridge._
- **Are the 6 inferred relationships involving `runSafe()` (e.g. with `.afterHookedMethod()` and `.registerQs()`) actually correct?**
  _`runSafe()` has 6 INFERRED edges - model-reasoned connections that need verification._
- **Should `steps` be split into smaller, more focused modules?**
  _Cohesion score 0.13333333333333333 - nodes in this community are weakly interconnected._
- **Why does `PatchConfig` connect `PatchConfig` to `.tintIconResource`, `PatchConfig.kt`?**
  _High betweenness centrality (0.121) - this node is a cross-community bridge._
- **Should `ColorPatch` be split into smaller, more focused modules?**
  _Cohesion score 0.13071895424836602 - nodes in this community are weakly interconnected._
- **Why does `Project layout` connect `README.md` to `ColorPatch`?**
  _High betweenness centrality (0.101) - this node is a cross-community bridge._