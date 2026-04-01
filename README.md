# Medicine Reminder Application

## Problem Definition
In today's fast-paced world, individuals frequently forget to take their medications on time, which can lead to adverse health effects, delayed recovery, or chronic complications. The objective of this project is to build a reliable, intuitive, and desktop-based **Medicine Reminder Application** that helps users track their prescriptions, schedules, and daily intake. The system aims to replace manual tracking by providing a modern Graphical User Interface (GUI) where users can seamlessly add medications, view upcoming doses in a structured dashboard, and monitor their adherence to prescribed treatments.

## Theory
The Medicine Reminder App is designed as a standalone Java desktop application adhering to to the MVC (Model-View-Controller) design pattern and utilizing modern libraries for UI and data persistence:
- **Frontend (View)**: Developed using Java Swing, enhanced with the **FlatLaf** Look and Feel library to provide a sleek, native, dark-mode styling that deviates from the traditional, outdated Java aesthetics.
- **Backend (Controller & Logic)**: Contains handlers for user authentication, dashboard navigation, and CRUD (Create, Read, Update, Delete) operations for medicines and schedules.
- **Data Persistence (Model)**: Built upon the **Hibernate ORM** (Object-Relational Mapping). Instead of writing raw SQL, the application uses Java persistence annotations (e.g., `@Entity`, `@Table`) to map Java classes to database tables. The application is configured to support both embedded H2 database (for out-of-the-box prototyping without setup) and MySQL (for robust, scalable storage). Password security is enforced using BCrypt hashing.

## Algorithm
1. **User Authentication**:
   - Collect username and password from the login screen.
   - Query the database via Hibernate mapping to find the user.
   - Verify the hashed password using BCrypt.
   - On success, grant access to the main portal; otherwise, display an error message.
2. **Dashboard Data Retrieval (Reminders & Medicines)**:
   - Establish a Hibernate session through `HibernateUtil`.
   - Retrieve all medicine entities associated with the logged-in user.
   - Sort the output based on the next scheduled dose (time) or frequency.
   - Map the objects into a `TableModel` array to populate the Java Swing `JTable` in the dashboard.
3. **Adding a New Medicine**:
   - User inputs medicine details: Name, Dosage, Frequency (e.g., Daily, Weekly), and Start/End Dates.
   - Input validation is performed.
   - A new `Medicine` Java Object is instantiated and properties are populated.
   - Hand off the object to `GenericDao` or `MedicineDao` which persists the state of the object using Hibernate `session.save()`.
   - The UI table model dynamically refreshes to display the newly added medicine.

## Procedure and Execution

### Prerequisites
- **Java Development Kit (JDK) 17** or higher.
- **Apache Maven**.
- (Optional) **MySQL Database System** if you choose to transition from the embedded H2 database.

### Setup and Running the Application

1. **Clone the Repository**
   ```bash
   git clone https://github.com/Ketan-spec/Medicine_Remainder.git
   cd Medicine_Remainder
   ```

2. **Database Configuration (Optional)**
   By default, the application is configured to use an embedded H2 database for seamless testing. To use MySQL, edit `src/main/resources/hibernate.cfg.xml`:
   - Change `hibernate.connection.url` to your MySQL URL.
   - Update `hibernate.connection.username` and `hibernate.connection.password`.
   - Change the dialect to `org.hibernate.dialect.MySQL8Dialect`.

3. **Build the Project**
   Compile and package the application using Maven:
   ```bash
   mvn clean install
   ```
   Or, to compile the classes:
   ```bash
   mvn clean compile
   ```

4. **Execute the Application**
   Run the application through your IDE or directly via Maven. Make sure to point to `Main.java` or the Class containing your `public static void main` method.
   ```bash
   mvn exec:java -Dexec.mainClass="com.medreminder.Main"
   ```

### Application Flow
1. **Startup**: The application initializes the FlatLaf theme and boots up Hibernate (`HibernateUtil`).
2. **Login/Register**: You will be presented with an authentication screen. Register a new account if you do not have one.
3. **Dashboard**: Navigate to the central dashboard. Here you can view existing reminders.
4. **Manage Medicines**: Click on the 'Add Medicine' or 'Manage' module to configure your prescription schedule.
