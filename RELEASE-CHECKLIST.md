# Release checklist

- [x] Remove Eclipse workspace metadata and compiled `.class` output from the release.
- [x] Replace the absolute local JDBC JAR path with a Maven-managed MySQL Connector/J dependency.
- [x] Remove the hard-coded database password from Java source.
- [x] Add `.gitignore` and safe environment-variable examples.
- [x] Add public-repository setup, build, run, and database instructions.
- [x] Compile Java source with the available JDK 21 compiler.
- [ ] Run `mvn clean package` on a machine with Maven and dependency-download access.
- [ ] Run the SQL schema against a live MySQL 8+ server.
- [ ] Run the application against that MySQL instance and complete a poster/evaluator/evaluation workflow.
- [ ] Before making the GitHub repository public, confirm no credentials or real personal data have been added.

The last four checks require a Maven installation and/or a live MySQL instance and were not executable in the packaging environment.
