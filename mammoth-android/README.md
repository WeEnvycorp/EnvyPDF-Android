# mammoth-android

Local Android-compatible build of **Mammoth 1.12.2** (`org.zwobble.mammoth:mammoth`),
used to convert DOCX files into HTML.

- Upstream: https://github.com/mwilliamson/java-mammoth
- License: BSD 2-Clause (see `LICENSE`)
- Source origin: `mammoth-1.12.2-sources.jar` from Maven Central

## Local patch

Only `org/zwobble/mammoth/internal/xml/parsing/SimpleSax.java` differs from upstream:

- SAX hardening features are now enabled only when the parser supports them.
  Desktop JDK parsers (Xerces) support all of them, while Android's built-in
  Expat parser throws `SAXNotRecognizedException` for Xerces-only feature names.
- Added an always-empty `EntityResolver` so external entities are never loaded,
  even when a hardening feature is unavailable.
