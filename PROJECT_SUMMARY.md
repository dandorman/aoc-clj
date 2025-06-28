# Advent of Code Clojure Solutions - Project Summary

## Overview

This is a Clojure codebase containing solutions for [Advent of Code](https://adventofcode.com/) puzzles from 2019-2024. The project follows a consistent structure with dedicated namespaces for each year and day, comprehensive test coverage, and utility functions for common puzzle patterns. It includes scaffolding tools for quickly setting up new puzzle solutions.

## Project Structure

### Key Directories
- `src/aoc/` - Main source code organized by year (`y2019/`, `y2020/`, etc.)
- `test/aoc/` - Test files mirroring the source structure
- `resources/` - Input files and templates for puzzle data
- `bb/` - Babashka tasks for project automation
- `bin/` - Executable scripts

### Important Files

#### Configuration Files
- `deps.edn` - Main project dependencies and aliases
- `bb.edn` - Babashka configuration with scaffold task
- `README.md` - Basic project description

#### Core Utilities
- `src/aoc/util.clj` - Common utility functions for puzzle solving
- `bb/aoc/tasks.clj` - Scaffolding automation for new puzzles
- `resources/src.clj.comb` - Template for new solution files
- `resources/test.clj.comb` - Template for new test files

#### Specialized Implementations
- `src/aoc/y2019/intcode.clj` - Complete Intcode computer implementation for 2019 puzzles

## Dependencies

### Core Dependencies (deps.edn)
- `org.clojure/clojure "1.12.0"` - Core Clojure language
- `org.clojure/core.async "1.6.681"` - Async programming
- `org.clojure/core.match "1.0.0"` - Pattern matching
- `org.clojure/math.combinatorics "0.1.6"` - Combinatorial functions
- `org.clojure/math.numeric-tower "0.0.5"` - Numeric utilities
- `net.cgrand/xforms "0.19.4"` - Transducer utilities
- `dom-top/dom-top "1.0.8"` - Additional utilities (provides `loopr` macro)

### Web/Visualization Dependencies
- `compojure/compojure "1.6.2"` - Web routing
- `ring/ring "1.9.4"` - Web server
- `hiccup/hiccup "1.0.5"` - HTML generation

### Development Dependencies
- `hashp/hashp "0.2.1"` - Debug printing (dev alias)
- `com.clojure-goes-fast/clj-async-profiler "1.0.3"` - Performance profiling (dev alias)
- `dorothy/dorothy "0.0.7"` - Graphviz integration (dev alias)
- `io.github.nextjournal/clerk "0.2.214"` - Notebook-style documentation (clerk alias)
- `nrepl/nrepl "1.3.1"` - REPL server (nrepl alias)
- `lambdaisland/kaocha "1.60.945"` - Test runner (test alias)

### Babashka Dependencies
- `comb/comb "0.1.1"` - Template processing for scaffolding

## Available Tools and APIs

### Scaffolding System
```bash
# Generate files for a specific day (auto-detects current year)
bb scaffold 1

# Generate files for a specific year and day
bb scaffold 2023 15
```

This creates:
- Source file: `src/aoc/y{year}/d{day:02d}.clj`
- Test file: `test/aoc/y{year}/d{day:02d}_test.clj`
- Input files: `resources/{year}/{day:02d}/example` and `input`

### Utility Functions (aoc.util)

#### Input Handling
```clojure
(u/input 2023 1)           ; Load main input
(u/input 2023 1 "example") ; Load example input
(u/contiguous-lines input) ; Split on blank lines
```

#### Grid Operations
```clojure
(u/str->grid input)       ; Convert string to 2D grid
(u/on-grid? grid [r c])   ; Check if position is valid
(u/map-grid f grid)       ; Transform grid elements
(u/pos-of pred grid)      ; Find first matching position
(u/print-grid grid)       ; Debug print grid
```

#### Mathematical Utilities
```clojure
(u/gcd a b)              ; Greatest common divisor
(u/digits n)             ; Vector of digits from number
(u/char->long c)         ; Convert digit char to number
(u/transpose matrix)     ; Transpose 2D structure
```

#### Search Utilities
```clojure
(u/index-of pred seq)     ; Find first index matching predicate
(u/last-index-of pred seq) ; Find last index matching predicate
```

### Testing Framework
Uses Kaocha with `are` macro for parameterized testing:
```clojure
(deftest part-1-test
  (are [input output] (= output (part-1 input))
       example-input expected-example
       input expected-actual))
```

### REPL Development
```clojure
(require 'hashp.core)        ; Enable #p debug printing
(require '[aoc.util :as u])  ; Load utilities
```

## Architecture and Patterns

### File Organization
- **Year-based namespaces**: `aoc.y{year}.d{day:02d}`
- **Parallel test structure**: `aoc.y{year}.d{day:02d}-test`
- **Resource organization**: `resources/{year}/{day:02d}/`

### Solution Structure
Each solution follows this pattern:
1. `parse-input` - Transform raw input into workable data
2. `part-1` - Solve first part of puzzle
3. `part-2` - Solve second part of puzzle
4. `comment` block with REPL development code

### Specialized Modules
- **Intcode Computer**: Complete implementation for 2019 puzzles with multimethods for opcodes
- **Grid Utilities**: Comprehensive 2D grid manipulation functions
- **Input Processing**: Standardized input loading and parsing

### Testing Patterns
- Example input testing before actual input
- Parameterized tests using `are` macro
- Commented out tests for incomplete solutions (`#_#_`)

## Development Workflow

### Setting Up a New Puzzle
1. `bb scaffold {day}` or `bb scaffold {year} {day}`
2. Add example and actual input to generated resource files
3. Implement `parse-input`, `part-1`, and `part-2` functions
4. Use comment block for REPL-driven development
5. Update tests with expected outputs

### Running Tests
```bash
# Run all tests
clj -M:test

# Run specific test file
clj -M:test --focus aoc.y2023.d01-test
```

### REPL Development
```bash
# Start NREPL server
clj -M:nrepl

# Or use development dependencies
clj -M:dev
```

### Performance Analysis
The `:dev` alias includes `clj-async-profiler` for performance analysis of complex solutions.

## Extension Points

### Adding New Utilities
Add common patterns to `src/aoc/util.clj`:
- Grid manipulation functions
- Mathematical algorithms
- Input parsing helpers
- Search and pathfinding utilities

### Custom Solution Patterns
- Multi-part solutions can use subdirectories (see `src/aoc/y2020/d12/`, `d14/`, `d17/`)
- Alternative implementations can use suffixes (see `d11_alt.clj`)
- Web visualizations can be added (see `d23_web.clj`)

### Specialized Modules
For recurring themes (like Intcode), create dedicated modules:
- Abstract the common functionality
- Use multimethods for extensible dispatch
- Provide high-level API functions

### Testing Extensions
- Add visual test output using `print-grid`
- Performance benchmarking for optimization challenges
- Property-based testing for mathematical solutions

## IDE Integration

### Clojure LSP
The project includes `.clj-kondo/` configuration for linting and IDE support.

### IntelliJ IDEA
`.idea/` directory contains project configuration.

### Version Control
Uses `jj` (Jujutsu) as indicated by `.jj/` directory, with Git integration via `.git/`.

## Environment Setup

The project uses `.direnv/` for environment management, suggesting use of direnv for automatic environment loading.
