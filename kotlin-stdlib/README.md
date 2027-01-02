# Kotlin standard library 2.2.0

Run `python3 tests/coverage/kotlin-stdlib/refresh.py` with JDK 21 to download and verify the two Maven artifacts. The denominator is the union of public Kotlin metadata signatures in JVM class files and common `.kotlin_builtins` fragments of kotlin-stdlib. It includes experimental and deprecated public declarations. Each type, constructor, enum entry, alias, property and function counts once by Kotlin owner, receiver and parameter types. Type parameters use metadata indices. Property accessors are part of their property. Return types and generic bounds do not split otherwise identical signatures. JVM-only bytecode without Kotlin metadata, inherited fake overrides and other platform libraries are outside this measure.

`node tests/coverage/kotlin-stdlib/report.ts --baseline` explicitly resets all results to untested. Grammar evidence never earns library credit. See `../kotlin/README.md` for the independent grammar suite.
