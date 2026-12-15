# Security Review — Apex Client 0.3.2-alpha

This release removes the client-side loopback/localhost address restriction. As a result, gameplay modules can be toggled on any connected server. Use only on servers you own or where the server owner has explicitly authorized the test.

Static source review found no custom sockets, HTTP clients, external endpoints, process launchers, browser/credential access, string obfuscation, or hidden payloads in the client source. The mod uses Minecraft's existing server connection only.

This is not a malware certification. Review and scan the compiled JAR before use. No stealth or anti-cheat evasion features are implemented.
