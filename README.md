# Task Management System

A professional Java-based application designed for hierarchical task distribution and employee management. This project implements advanced OOP concepts, including the **Composite Pattern** for tasks and **Serialization** for persistent data storage.

## 📊 System Architecture

The project is organized into a clean, four-layer architecture to ensure separation of concerns:

* **`graphical_user_interface`**: Managed via `WorkManagement.java`, providing an interactive dashboard for users.
* **`business_logic`**: Core processing engine including `TaskManagement` and `Utility` classes.
* **`data_model`**: Definitions for system entities like `Employee`, `SimpleTask`, and `ComplexTask`.
* **`data_access`**: Handles file I/O using Java Serialization to maintain state in `Data.txt`.

## 🚀 Key Features

* **Hierarchical Tasking**: Create `SimpleTask` (fixed duration) or `ComplexTask` (aggregates multiple sub-tasks).
* **Employee Workload Tracking**: Assign tasks to employees and automatically calculate total work duration.
* **Data Persistence**: Save and load the entire system state seamlessly using `SerializationOperations`.
* **Advanced Analytics**: Sort employees by performance and generate task progress summaries.

## 🛠️ Technical Stack

* **Language**: Java (JDK 25)
* **Build System**: Maven
* **Design Tool**: Draw.io (UML & Use Case Diagrams included)

## 🚦 Getting Started

### Prerequisites
* **JDK 25** or higher.
* **Maven** installed for dependency management.

### Installation & Run
1. Clone the repository:
   ```bash
   git clone [https://github.com/denis09890/Task-Management-System.git](https://github.com/denis09890/Task-Management-System.git)
