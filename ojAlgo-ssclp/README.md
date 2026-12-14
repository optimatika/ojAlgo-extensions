# ojAlgo-ssclp

[![Maven Central](https://img.shields.io/badge/dynamic/xml?label=Maven%20Central&url=https%3A%2F%2Frepo1.maven.org%2Fmaven2%2Forg%2Fojalgo%2Fojalgo-ssclp%2Fmaven-metadata.xml&query=%2Fmetadata%2Fversioning%2Frelease&color=blue&cacheSeconds=86400)](https://central.sonatype.com/artifact/org.ojalgo/ojalgo-ssclp/versions)

```xml
<dependency>
    <groupId>org.ojalgo</groupId>
    <artifactId>ojalgo-ssclp</artifactId>
    <version>X.Y.Z</version>
</dependency>
```

ojAlgo integration with [SSC-LP](https://www.ssclab.org/), a pure Java simplex and branch-and-bound solver. Use SSC-LP as a solver from `ExpressionsBasedModel`, for LP and MIP models (no quadratic objectives or constraints).

SSC-LP is a regular Maven Central dependency (`org.ssclab:SSC-LP`), pulled in transitively – no separate installation is needed. From version 5.0.4 it is available under the Apache License 2.0, as well as the GNU General Public License, Version 3. Earlier versions are GPLv3 only.

## Usage

```java
Optimisation.Environment environment = Optimisation.newEnvironment();
environment.addIntegration(SolverSSCLP.INTEGRATION);
ExpressionsBasedModel model = environment.newModel();
```

or

```java
model.minimise(SolverSSCLP.INTEGRATION);
```
