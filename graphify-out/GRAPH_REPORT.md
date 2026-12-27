# Graph Report - CC-Patch  (2026-12-27)

## Corpus Check
- 9 files · ~2,770 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 10 file(s) not represented in the graph (top: .xml 4, (none) 2, .properties 2)

## Summary
- 82 nodes · 109 edges · 11 communities (4 shown, 7 thin omitted)
- Extraction: 94% EXTRACTED · 6% INFERRED · 0% AMBIGUOUS · INFERRED: 7 edges (avg confidence: 0.86)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `db922b7c`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- steps
- ColorPatch
- Hooks.kt
- ci.yml
- README.md
- .beforeHookedMethod

## God Nodes (most connected - your core abstractions)
1. `ColorPatch` - 13 edges
2. `steps` - 8 edges
3. `with` - 7 edges
4. `QSMethodHook` - 5 edges
5. `DrawableTintHook` - 4 edges
6. `IconResourceHook` - 4 edges
7. `ImageTintHook` - 4 edges
8. `PluginClassLoaderHook` - 4 edges
9. `VolumeDialogTintHook` - 4 edges
10. `on` - 3 edges

## Surprising Connections (you probably didn't know these)
- `Project layout` --references--> `ColorPatch`  [INFERRED]
  README.md → app/src/main/java/local/wificell/ColorPatch.kt

## Import Cycles
- None detected.

## Communities (11 total, 7 thin omitted)

### Community 0 - "steps"
Cohesion: 0.13
Nodes (15): steps, GITHUB_TOKEN, env, id, if, name, run, uses (+7 more)

### Community 2 - "Hooks.kt"
Cohesion: 0.33
Nodes (6): DrawableTintHook, IconResourceHook, ImageTintHook, PluginClassLoaderHook, QSMethodHook, VolumeDialogTintHook

### Community 3 - "ci.yml"
Cohesion: 0.20
Nodes (9): runs-on, jobs, build, name, on, pull_request, push, branches (+1 more)

### Community 5 - "README.md"
Cohesion: 0.22
Nodes (8): Build (Gradle), Changelog, Hooks, Install, Production signing, Project layout, Verify, What it patches

## Knowledge Gaps
- **7 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `ColorPatch` connect `ColorPatch` to `Hooks.kt`, `MethodHookParam`, `README.md`, `.beforeHookedMethod`?**
  _High betweenness centrality (0.217) - this node is a cross-community bridge._
- **Should `steps` be split into smaller, more focused modules?**
  _Cohesion score 0.13333333333333333 - nodes in this community are weakly interconnected._
- **Why does `Project layout` connect `README.md` to `ColorPatch`?**
  _High betweenness centrality (0.101) - this node is a cross-community bridge._
- **Why does `steps` connect `steps` to `ci.yml`?**
  _High betweenness centrality (0.082) - this node is a cross-community bridge._