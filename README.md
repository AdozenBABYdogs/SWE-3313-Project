JAPA POHNS PIZZA - TEAM 9 - SETUP INSTRUCTIONS

-- MANUAL INSTALLATION INSTRUCTIONS FOR HOSTING BACKEND -- 

Ensure you have dependency `mysql-server` installed on your debian based system

Run `debian_setupDatabase.sh` as a root user
  This will configure the mysql on the device

Once this is running, execute the command `java -jar target/japa-pohns-api-0.0.1-SNAPSHOT.jar` to initialize the backend for the web ui

Open port 8080 for the API to connect to the backend

Host the react.js front end and target the backend api ip at port 8080

-- TESTING SETUP -- 

The application is currently hosted on 2 seperate machines.  You can connect to `https://japa-pohns-ui.vercel.app/` to test the app yourself

Current passwords setup for manager and employee:
Employee
  U: employee P: pizza123
Manager
  U: manager P: manager123
