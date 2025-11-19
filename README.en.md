# Sky Project README

## Project Overview

Sky is an open-source Java-based project designed to provide a flexible, plugin-based task processing framework. It supports extending functionality through plugins, making it suitable for applications requiring a modular architecture and dynamic task loading.

### Core Modules

- **sky-base**: Provides foundational classes and utilities, including annotations, column information, table data structures, and task information.
- **sky-job**: The main application module, containing the plugin loader and task execution logic.
- **plugin-demo**: A plugin example module demonstrating how to define plugin tasks and data models.

## Features

- Supports a plugin-based architecture for easy feature extension.
- Provides generic data structures (e.g., `TableData` and `Column`) for displaying and processing tabular data.
- Uses annotations (e.g., `@ColumnInfo`) to simplify mapping between data models and table columns.
- Supports separation of task interface definition and implementation, facilitating plugin development.

## Installation and Configuration

### System Requirements

- Java 11 or higher
- Gradle build tool

### Building the Project

1. Clone the project locally:
   ```bash
   git clone https://gitee.com/lm12306/sky.git
   ```
2. Navigate to the project directory and build:
   ```bash
   cd sky
   ./gradlew build
   ```

### Running the Main Application

Use the following command to run the main application:
```bash
cd module/sky-job
../gradlew bootRun
```

## Usage Instructions

### Developing a Plugin

1. Define a task class in the `plugin-demo` module that implements the `TaskService` interface.
2. Configure plugin information in the `plugin-info.json` file, including the plugin name, version, task class, etc.

### Loading Plugins

The main application automatically loads JAR files in the plugins directory and initializes plugin tasks upon startup.

## Sample Code

### Defining a Data Model

```java
public class Cat {
    @ColumnInfo("name")
    private String name;

    @ColumnInfo("age")
    private int age;

    @ColumnInfo("color")
    private String color;

    // Getter and Setter methods
}
```

### Implementing the Task Interface

```java
@Service
public class TaskServiceImpl implements TaskService<Cat, Integer> {
    private ServiceImpl service;

    public TaskServiceImpl(ServiceImpl service) {
        this.service = service;
    }

    @Override
    public void run(LogMessage logMessage) {
        // Implement task logic
    }

    // Other method implementations
}
```

## Contribution Guidelines

Contributions to code and documentation are welcome. Please follow these steps:

1. Fork the project repository.
2. Create a new branch and commit your changes.
3. Submit a Pull Request with a description of your modifications.

## License

This project is licensed under the MIT License. See the LICENSE file for details.