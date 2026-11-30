SCHOOL BUS STOP CHANGE APPROVAL DESK - UPDATED VERSION

IMPORT INTO ECLIPSE
1. Extract this ZIP file.
2. Eclipse > File > Import > Maven > Existing Maven Projects.
3. Select this extracted project folder (the folder containing pom.xml).
4. Select the project and click Finish.
5. Right-click project > Maven > Update Project if dependencies are not downloaded.

DATABASE SETUP
1. Start MySQL Server and open MySQL Workbench.
2. Run src/main/resources/schema.sql. This creates school_bus_db.
3. Open DBConnection.java and enter your own MySQL username/password.
4. Save and run SchoolBusApp.java as Java Application.
5. On first run, the Java program creates the tables and adds sample routes, stops and buses.

SAMPLE DATA
Bus 201 / BUS-201 / Route A / Capacity 40
Stops: Sector 15, Sector 22, Sector 17, City Centre
Bus 202 / BUS-202 / Route B / Capacity 35
Stops: Sector 23, Sector 34, Railway Station

REQUEST FLOW
SUBMITTED -> UNDER_REVIEW -> APPROVED or REJECTED
The student's pickup stop changes only after approval.

NOTES
- This version fixes the Date import ambiguity in SchoolBusApp.java.
- The application code has been shortened and uses a normal switch statement.
- Stream API is not used. An ArrayList is used for the route-wise passenger list.
- Temporary request end dates are saved, but automatic restoration of the old stop is not included yet.
- Capacity is checked when registering a new student. A stop-change request does not add another passenger to the bus.
