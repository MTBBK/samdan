# Samdan
## Library Management System
## With Terminal User Interface (TUI) of course.

![Homepage](/assets/images/anaSayfa.jpg "Homepage Image")


### For Developers
1- `sudo apt install maven`

2- `git clone https://github.com/MTBBK/samdan.git`

3- `mvn clean compile`

4- `mvn exec:java`

Codebase is at `/src/main/java/com/sabotefm/samdan`.


You can build .jar package with:

`mvn clean package`

and run with

`java -jar target/samdan-1.0-SNAPSHOT.jar`

or run existing .jar file with your MySQL configurations:

`DATABASE_URL="jdbc:mysql://localhost:3306/samdan_db" DATABASE_USER="root" PASSWORD="your_password" java -jar target/samdan-1.0-SNAPSHOT.jar`
