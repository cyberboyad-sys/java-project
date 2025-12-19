## Production Management System (Java Swing)

This is a simple educational project implementing a **factory production management system** in Java (Swing GUI).

### Main Features

- **Manager Interface**
  - View all production lines.
  - Change line status: **Active, Stopped, Maintenance**.
  - Add new production line.
  - View simple performance statistics for each production line.

- **Production Supervisor Interface**
  - Manage **raw material inventory**: add, edit, delete, search, and filter.
  - View **finished products inventory**.
  - Manage **tasks**: add/cancel task, change task status (In Progress, Completed, Canceled).
  - Each task is linked to a production line and a product.
  - When a task is **In Progress**, raw materials are consumed.
  - When a task is **Completed**, finished products are added to inventory.

- **Persistent Inventory**
  - On startup, the app **reads inventory state** from `inventory.txt` in the working directory.
  - On every change to inventory, it **writes the updated state** back to `inventory.txt`.

### Running

Requirements:

- Java 17 or later
- Maven 3.x

Build and run:

```bash
mvn clean package
java -jar target/production-management-1.0-SNAPSHOT.jar
```

The main window allows you to choose between the **Manager** and **Production Supervisor** interfaces.


