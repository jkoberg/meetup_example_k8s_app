# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

This is a Scala application named "meetup_example_k8s_app" built with SBT (Scala Build Tool). The project appears to be designed as an example Kubernetes application, likely for demonstration or educational purposes.

## Technology Stack

- **Language**: Scala 3.3.6
- **Build Tool**: SBT 1.11.3
- **Project Structure**: Standard SBT layout with `src/main/scala` and `src/test/scala`

## Common Commands

### Build and Compilation
```bash
sbt compile          # Compile the project
sbt clean compile    # Clean and compile
sbt assembly         # Create fat JAR (if assembly plugin is configured)
```

### Testing
```bash
sbt test            # Run all tests
sbt testOnly <TestClassName>  # Run specific test class
```

### Running the Application
```bash
sbt run             # Run the main application
```

### Development
```bash
sbt ~compile        # Continuous compilation (watches for file changes)
sbt ~test           # Continuous testing
sbt console         # Start Scala REPL with project classpath
```

### Docker/Kubernetes Context
Since this appears to be a Kubernetes example application, you may also need:
- Check for Dockerfile for containerization
- Look for Kubernetes manifests (yaml files) for deployment
- Consider if there are scripts for building and deploying to K8s

## Project Structure

```
meetup_example_k8s_app/
├── build.sbt                 # Main build configuration
├── project/
│   ├── build.properties     # SBT version specification
│   └── target/              # SBT build artifacts
├── src/
│   ├── main/scala/          # Main application source code
│   └── test/scala/          # Test source code
└── target/                  # Compiled artifacts and build output
```

## Development Notes

- This is a fresh/minimal Scala project with basic SBT configuration
- No source files are currently present in the scala directories
- The project uses Scala 3.x syntax and features
- Standard SBT project layout is followed