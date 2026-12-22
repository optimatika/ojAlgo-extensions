# Changelog

All notable changes to ojAlgo-ssclp will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.0.0/), and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

> Corresponds to changes in the `develop` branch since the last release

### Added

- The parallelism setting (`Options.getParallelism()`) is passed to SSC-LP's MILP solver as its number of threads. From SSC-LP 5.1 the MILP solver is parallel, by default using all cores up to 16; before, it used a single thread. SSC-LP's LP solver is single-threaded.

### Changed

- Updated SSC-LP to 5.1.1.

### Fixed

- A solve stopped by one of SSC-LP's limits (`MAX_ITERATIUM` or `MAX_NUM_SIMPLEX`) returns state `FAILED`. Previously it was `APPROXIMATE`, though SSC-LP returns no solution in that case.

## [1.0.0] – 2026-12-14

Built with ojAlgo 58.1.1 and SSC-LP 5.0.4.

Initial release. `SolverSSCLP` lets `ExpressionsBasedModel` use SSC-LP, a pure Java simplex and branch-and-bound solver, for LP and MIP models (no quadratic objectives or constraints). SSC-LP's LP and MILP solver instances, and its logging, can be customised with a `Configurator` – logging is turned off unless detailed logging is configured in the options. The iteration limit is passed on. SSC-LP is a regular Maven Central dependency, available under the Apache License 2.0 (as well as GPLv3) from version 5.0.4. Requires Java 22.
